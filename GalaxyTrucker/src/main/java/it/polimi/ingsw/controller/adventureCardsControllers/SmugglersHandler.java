package it.polimi.ingsw.controller.adventureCardsControllers;

import it.polimi.ingsw.message.*;
import it.polimi.ingsw.model.Good;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.model.adventurecards.Smugglers;
import it.polimi.ingsw.enums.Orientation;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;
/**
 * SmugglersHandler handle input and output for the card Smugglers
 * */
public class SmugglersHandler extends CardHandler {
    @Serial
    private static final long serialVersionUID = 1L;
    private final Smugglers smugglers;
    private Player currentPlayer;
    private Client currentClient;
    private int playerIndex;
    private boolean defeated = false;
    /**
     * Constructor of SmugglersHandler
     * */
    public SmugglersHandler(Smugglers smugglers) {
        this.smugglers = smugglers;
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
     * Ask the player how many doubleCannon want to activate.
     */
    private void askForInput() throws RemoteException {
        int numDoubleCannons = currentPlayer.getShipboard().getTotalNumDoubleCannon();
        int numRemainingBatteries = currentPlayer.getShipboard().getRemainingBatteryAmount();
        if (numDoubleCannons > 0) {
            if(numRemainingBatteries > 0){
                String inputRequest = "The enemy has [" + smugglers.getAttackValue() + "] cannon power\n"
                        + "You have:\n "
                        + "[Double cannons] --> [" + currentPlayer.getShipboard().getTotalNumDoubleCannon() + "]\n"
                        + "[Batteries] --> [" + currentPlayer.getShipboard().getRemainingBatteryAmount() + "]\n"
                        + "Each of the first [" + currentPlayer.getShipboard().getNumDoubleCannonsByOrientation(Orientation.North)
                        + "] double cannons each grants [1] power, each additional cannon grants [0.5] power."
                        + "[Base power] --> [" + currentPlayer.getShipboard().getTotalBasePower() + "]\n"
                        + "[Max power] --> [" + currentPlayer.getShipboard().getTotalMaxPower() + "]/n"
                        + "How many double cannon do you want to activate?";
                this.smugglers.setInputRequest(inputRequest);
                this.smugglers.setCardResult("");
                try {
                    String msgForGui = "How many double cannon do you want to activate?";
                    currentClient.update(new PlayerFirstRequest(this.smugglers, msgForGui, numDoubleCannons, true));
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
            }else{
                this.smugglers.setCardResult("You have no remaining batteries, your [Power] is: ["
                        + currentPlayer.getShipboard().getTotalBasePower() + "]");
                currentClient.update(new CardProcessInfo(smugglers.getCardResult()));
                waitAndManagePlayerAnswer();
            }
        } else{
            this.smugglers.setCardResult("You have no double cannons, your [Power] is: ["
                    + currentPlayer.getShipboard().getTotalBasePower() + "]");
            currentClient.update(new CardProcessInfo(smugglers.getCardResult()));

            waitAndManagePlayerAnswer();
        }
    }

    private void waitAndManagePlayerAnswer() throws RemoteException {
        try {
            TimeUnit.MILLISECONDS.sleep(100);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        managePlayerAnswer(currentPlayer, 0);
    }

    private void askNextPlayer() throws RemoteException {
        playerIndex++;
        if(playerIndex < players.size()){
            currentPlayer = players.get(playerIndex);
            currentClient = clientList.get(playerIndex);
            askForInput();
        }else{
            smugglers.setCardResult("Ended process");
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

    /**
     * Handle player's answer
     */
    @Override
    public void managePlayerAnswer(Player player, int answer) throws RemoteException {
        boolean enoughBatteries = false;

        if(checkEnoughCannons(answer)){
            if(checkEnoughBatteries(answer)){
                enoughBatteries = true;
                currentPlayer.getShipboard().consumeBattery(answer);
            }else{
                this.smugglers.setCardResult("Your batteries are not enough!\nChoose another number!");
            }
        }else{
            this.smugglers.setCardResult("Your double cannons are not enough!\nChoose another number!");
        }

        if(enoughBatteries){
            if(currentPlayer.getShipboard().getActivatedPower(answer) > smugglers.getAttackValue()){
                defeated = true;
                String choiceString = "You have defeated the smugglers!\n"
                        + "You can earn the following goods by losing ["
                        + (-smugglers.getFlyDays()) +  "] fly days:"
                        + buildGoodsInfo()
                        + "[0] --> Nah, I don't wanna waste the time"
                        + "[1] --> Yeah, why not?";
                String msgForGui = "You have defeated the smugglers!\n"
                        + "You can earn the following goods by losing ["
                        + (-smugglers.getFlyDays()) +  "] fly days:"
                        + buildGoodsInfo()
                        + "Would you like to take this chance?";
                currentClient.update(new PlayerOptionRequest(choiceString, msgForGui, 1, false));

                for (Client c : clientList) {
                    c.update(new MsgForOthers("The player ["
                            + player.getNickname() + "] has defeated the smugglers, he can load the following goods:"
                            + buildGoodsInfo()
                            , currentPlayer.getNickname()));
                }
            }else if(currentPlayer.getShipboard().getActivatedPower(answer) < smugglers.getAttackValue()){
                smugglers.resolvePenalty(currentPlayer);
                currentClient.update(new CardProcessInfo(smugglers.getCardResult()));
                askNextPlayer();
            }else{
                this.smugglers.setCardResult("Your power is on par with the smugglers’! No penalty for you!");
                currentClient.update(new CardProcessInfo(smugglers.getCardResult()));
                askNextPlayer();
            }
        }else{
            currentClient.update(new CardProcessInfo(smugglers.getCardResult()));
            askForInput();
        }
    }
    /**
     * Handle player's choice
     */
    @Override
    public void managePlayerChoice(Player player, int answer) throws RemoteException {
        int i = this.findCurrentPlayerIndex(players,player);
        currentPlayer = players.get(i);
        if (defeated) {
            if (answer == 1) {
                controller.movePlayer(currentPlayer, smugglers.getFlyDays());
                updatePositions(currentPlayer, smugglers.getFlyDays());
                for(Client client : clientList) {
                    client.update(new UpdateCurrentPlayer(currentPlayer.getNickname()));
                }
                String msgForOthers = "The player [" + currentPlayer.getNickname() +"] has lost ["+ (-smugglers.getFlyDays()) + "] flydays!";
                sendMsgToOthers(msgForOthers, currentPlayer);

                currentClient.update(new ManageGoods(smugglers.getGoods()));
            }
            else{
                this.setEndProcess(true);
            }
        }
    }

    private String buildSingleGoodInfo(Good good) {
        return "< " + good.getColour() + " >\n";
    }

    private String buildGoodsInfo() {
        StringBuilder goodsInfo = new StringBuilder();
        for (Good good : smugglers.getGoods()) {
            goodsInfo.append(buildSingleGoodInfo(good));
        }
        return goodsInfo.toString();
    }
}
