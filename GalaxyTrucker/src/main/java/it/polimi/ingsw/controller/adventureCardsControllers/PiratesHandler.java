package it.polimi.ingsw.controller.adventureCardsControllers;

import it.polimi.ingsw.message.*;
import it.polimi.ingsw.model.CannonFire;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.model.adventurecards.Pirates;
import it.polimi.ingsw.enums.Orientation;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

/**
 * PiratesHandler handle input and output for the card Pirates
 */
public class PiratesHandler extends CardHandler {
    @Serial
    private static final long serialVersionUID = 1L;
    private final Pirates pirates;
    private Client currentClient;
    private Player currentPlayer;
    private final ArrayList<CannonFire> attacks = new ArrayList<>();
    private CannonFire currentAttack;
    private int playerIndex = 0;
    private boolean defeated = false;

    /**
     * Constructor of PiratesHandler
     */
    public PiratesHandler(Pirates pirates) {
        this.pirates = pirates;
        this.attacks.addAll(this.pirates.getCannonFires());
    }

    @Override
    public void handleCard(ArrayList<Client> clients, ArrayList<Player> players) {
        setClients(clients);
        setPlayers(players);
        currentClient = clients.getFirst();
        currentPlayer = players.getFirst();
        try {
            askForInput();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Check if current attack missed the shipBoard
     */
    private boolean checkMissed() {
        boolean missed = false;
        int row = currentAttack.getRow();
        int col = currentAttack.getCol();
        if (pirates.getLevel() == 0) {
            if (row != -1 && (row < 5 || row > 9)) {
                missed = true;
            } else if (col != -1 && (col < 5 || col > 9)) {
                missed = true;
            }
        } else {
            if (row != -1 && (row < 5 || row > 9)) {
                missed = true;
            } else if (col != -1 && (col < 4 || col > 10)) {
                missed = true;
            }
        }
        return missed;
    }

    /**
     * Ask the player how many doubleCannon want to activate.
     */
    private void askForInput() throws RemoteException {
        int numDoubleCannons = currentPlayer.getShipboard().getTotalNumDoubleCannon();
        int numRemainingBatteries = currentPlayer.getShipboard().getRemainingBatteryAmount();
        if (numDoubleCannons > 0) {
            if (numRemainingBatteries > 0) {
                String inputRequest = "The enemy has [" + pirates.getAttackValue() + "] cannon power\n"
                        + "Your base power: " + currentPlayer.getShipboard().getTotalBasePower() + "\n"
                        + "You have:\n ["
                        + "[Double cannons] --> [" + currentPlayer.getShipboard().getTotalNumDoubleCannon() + "\n"
                        + "[Batteries] --> [" + currentPlayer.getShipboard().getRemainingBatteryAmount() + "]\n"
                        + "Each of the first [" + currentPlayer.getShipboard().getNumDoubleCannonsByOrientation(Orientation.North)
                        + "] double cannons each grants [1] power, each additional cannon grants [0.5] power." + "\n"
                        + "How many double cannon do you want to activate?";
                this.pirates.setInputRequest(inputRequest);
                this.pirates.setCardResult("");
                try {
                    if(numDoubleCannons > numRemainingBatteries){
                        numDoubleCannons = numRemainingBatteries;
                    }
                    String msgForGui = "[Enemy Power]:" + pirates.getAttackValue() + "\n"
                            + "[Your base power]:" + currentPlayer.getShipboard().getTotalBasePower() + "\n"
                            + "[Double cannons]:]" + currentPlayer.getShipboard().getTotalNumDoubleCannon() + "\n"
                            + "[Energies]:" + currentPlayer.getShipboard().getRemainingBatteryAmount() + "\n";
                    currentClient.update(new PlayerFirstRequest(this.pirates, msgForGui, numDoubleCannons, true));
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
            } else {
                this.pirates.setCardResult("You have no remaining batteries, your [Power] is: ["
                        + currentPlayer.getShipboard().getTotalBasePower() + "]");
                currentClient.update(new CardProcessInfo(pirates.getCardResult()));
                waitAndManagePlayerAnswer();
            }
        } else {
            this.pirates.setCardResult("You have no double cannons, your [Power] is: ["
                    + currentPlayer.getShipboard().getTotalBasePower() + "]");
            waitAndManagePlayerAnswer();
        }
    }

    private void askNextPlayer() throws RemoteException {
        playerIndex++;
        if (playerIndex < players.size()) {
            currentPlayer = players.get(playerIndex);
            currentClient = clientList.get(playerIndex);
            askForInput();
        } else {
            setEndProcess(true);
        }
    }

    /**
     * Checks if the player has enough doubleCannons
     */
    private boolean checkEnoughCannons(int toActivate) {
        return currentPlayer.getShipboard().enoughDoubleCannons(toActivate);
    }

    /**
     * Checks if the player has enough batteries
     */

    private boolean checkEnoughBatteries(int toActivate) {
        return currentPlayer.getShipboard().enoughBatteries(toActivate);
    }

    private void waitAndManagePlayerAnswer() throws RemoteException {
        try {
            TimeUnit.MILLISECONDS.sleep(100);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        managePlayerAnswer(currentPlayer, 0);
    }

    /**
     * Handle player's answer.
     * Check the answer and communicate the result
     */
    @Override
    public void managePlayerAnswer(Player player, int answer) throws RemoteException {
        boolean enoughBatteries = false;

        if(checkEnoughCannons(answer)){
            if(checkEnoughBatteries(answer)){
                enoughBatteries = true;
            }else{
                this.pirates.setCardResult("Your batteries are not enough!\nChoose another number!");
            }
        }else{
            this.pirates.setCardResult("Your double cannons are not enough!\nChoose another number!");
        }

        if(enoughBatteries){
            if(currentPlayer.getShipboard().getActivatedPower(answer) < pirates.getAttackValue()){
                resolveCannonAttacks();
            }else{
                String choiceString = "You have defeated the pirates!\n"
                        + "You can earn [" + pirates.getCosmicCredits() + "] cosmic credits by losing ["
                        + (-pirates.getFlyDays()) +  "] fly days!\n"
                        + "[0] --> Nah, I don't wanna waste the time\n"
                        + "[1] --> Yeah, why not?";
                String msgForGui = "Do you want to earn [" + pirates.getCosmicCredits() + "] cosmic credits"
                        + "by losing [" + pirates.getFlyDays() +  "] fly days?";
                defeated = true;
                currentClient.update(new PlayerOptionRequest(choiceString, msgForGui, 1, false));
            }
        }else{
            currentClient.update(new CardProcessInfo(pirates.getCardResult()));
            askForInput();
        }
    }

    /**
     * Handle player's choice
     */
    @Override
    public void managePlayerChoice(Player player, int answer) throws RemoteException {
        if(defeated){
            if(answer == 1){
                currentPlayer.setCosmicCredits(currentPlayer.getCosmicCredits() + pirates.getCosmicCredits());
                controller.movePlayer(currentPlayer, pirates.getFlyDays());
                updatePositions(currentPlayer, pirates.getFlyDays());
                for(Client client : clientList) {
                    client.update(new UpdateCurrentPlayer(currentPlayer.getNickname()));
                }
                String msg = "The player [" + currentPlayer.getNickname() + "] has lost [" + (-pirates.getFlyDays()) + "] flydays!";
                sendMsgToOthers(msg, currentPlayer);

                pirates.setCardResult("You've got " + pirates.getCosmicCredits() + " cosmic credits!");
                currentClient.update(new CardProcessInfo(pirates.getCardResult()));
                pirates.setCardResult("Ended process");
                for(Client c: clientList){
                    c.update(new MsgForOthers("The player ["
                            + player.getNickname() +"] has got ["
                            + pirates.getCosmicCredits() + "] cosmic credits!"
                            , player.getNickname()));
                }
                setEndProcess(true);
            }
        }else{
            currentAttack.resolve(currentPlayer, answer);
            currentClient.update(new CardProcessInfo(pirates.getCardResult()));
            resolveCannonAttacks();
        }
    }

    private void resolveCannonAttacks() throws RemoteException {
        if(attacks.isEmpty()){
            attacks.addAll(this.pirates.getCannonFires());
            askNextPlayer();
            return;
        }

        currentAttack = attacks.removeFirst();

        String toShow = buildOutputMessage();
        currentClient.update(new CardProcessInfo(toShow));

        boolean missed = currentAttack.isMissed();
        if(missed){
            this.pirates.setCardResult("The enemy has missed the attack!");
            currentClient.update(new CardProcessInfo(pirates.getCardResult()));
            resolveCannonAttacks();
        } else {
            if (!currentAttack.isHeavy()) {
                if (currentPlayer.getShipboard().isShieldPresent(currentAttack.getFromWhere()) && currentPlayer.getShipboard().enoughBatteries(1)) {
                    askForShield();
                } else {
                    currentAttack.resolve(currentPlayer);
                    currentClient.update(new CardProcessInfo(currentAttack.getResult()));
                    resolveCannonAttacks();
                }
            } else {
                currentAttack.resolve(currentPlayer);
                currentClient.update(new CardProcessInfo(currentAttack.getResult()));
                resolveCannonAttacks();
            }
        }
    }

    /**
     * Ask if the player want to activate a shield
     */
    private void askForShield() throws RemoteException {
        String s = """
                Do you want to activate a shield?
                [0] --> Do nothing
                [1] --> Defend yourself""";
        String msgForGui = "Do you want to activate a shield?";
        currentClient.update(new PlayerOptionRequest(s, msgForGui, 1, false));
    }

    /**
     * Build output message based on currentAttack's orientation
     */
    private String buildOutputMessage(){
        String toShow = "A cannon fire is incoming from "+ currentAttack.getFromWhere().toString();
        switch(currentAttack.getFromWhere()){
            case North,South -> toShow += " in colum " + (currentAttack.getCol());
            case East,West -> toShow += " in row" + (currentAttack.getRow());
        }
        return toShow;
    }
}
