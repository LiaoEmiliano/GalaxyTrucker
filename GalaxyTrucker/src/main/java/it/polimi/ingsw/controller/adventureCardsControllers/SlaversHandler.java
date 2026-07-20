package it.polimi.ingsw.controller.adventureCardsControllers;

import it.polimi.ingsw.message.*;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.model.adventurecards.Slavers;
import it.polimi.ingsw.enums.Orientation;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

/**
 * SlaversHandler handle input and output for the card Slavers
 */
public class SlaversHandler extends CardHandler {
    @Serial
    private static final long serialVersionUID = 1L;
    private final Slavers slavers;
    private Client currentClient;
    private Player currentPlayer;
    private int playerIndex = 0;
    private int remainingToLose;
    private boolean defeated = false;
    private int countPLayer = 0;

    /**
     * Constructor of SlaversHandler
     */
    public SlaversHandler(Slavers slavers) {
        this.slavers = slavers;
    }

    @Override
    public void handleCard(ArrayList<Client> clients, ArrayList<Player> players) {
        this.remainingToLose = slavers.getLostMembers();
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
        countPLayer++;
        int numDoubleCannons = currentPlayer.getShipboard().getTotalNumDoubleCannon();
        int numRemainingBatteries = currentPlayer.getShipboard().getRemainingBatteryAmount();
        if (numDoubleCannons > 0) {
            if (numRemainingBatteries > 0) {
                String inputRequest = "The enemy has [" + slavers.getAttackValue() + "] cannon power\n"
                        + "Your base power: " + currentPlayer.getShipboard().getTotalBasePower() + "\n"
                        + "You have:\n ["
                        + "[Double cannons] --> [" + currentPlayer.getShipboard().getTotalNumDoubleCannon() + "]\n"
                        + "[Batteries] --> [" + currentPlayer.getShipboard().getRemainingBatteryAmount() + "]\n"
                        + "Each of the first [" + currentPlayer.getShipboard().getNumDoubleCannonsByOrientation(Orientation.North)
                        + "] double cannons each grants [1] power, each additional cannon grants [0.5] power."
                        + "How many double cannon do you want to activate?";
                this.slavers.setInputRequest(inputRequest);
                this.slavers.setCardResult("");
                try {
                    String msgForGui = "How many double cannon do you want to activate?";
                    currentClient.update(new PlayerFirstRequest(this.slavers, msgForGui, numDoubleCannons, true));
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
            } else {
                this.slavers.setCardResult("You have no remaining batteries, your [Power] is: ["
                        + currentPlayer.getShipboard().getTotalBasePower() + "]");
                currentClient.update(new CardProcessInfo(slavers.getCardResult()));
                waitAndManegePlayerAnswer();
            }
        } else {
            this.slavers.setCardResult("You have no double cannons, your [Power] is:\n"
                    + currentPlayer.getShipboard().getTotalBasePower());
            currentClient.update(new CardProcessInfo(slavers.getCardResult()));
            waitAndManegePlayerAnswer();
        }
    }

    private void waitAndManegePlayerAnswer() throws RemoteException {
        try {
            TimeUnit.MILLISECONDS.sleep(100);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        managePlayerAnswer(currentPlayer, 0);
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

    private void askNextPlayer() throws RemoteException {
        remainingToLose = slavers.getLostMembers();
        playerIndex++;
        if(playerIndex < players.size()){
            currentPlayer = players.get(playerIndex);
            currentClient = clientList.get(playerIndex);
            askForInput();
        }else{
            slavers.setCardResult("Ended process");
        }
    }

    @Override
    public void managePlayerAnswer(Player player, int answer) throws RemoteException {
        boolean enoughBatteries = false;

        if(checkEnoughCannons(answer)){
            if(checkEnoughBatteries(answer)){
                enoughBatteries = true;
            }else{
                this.slavers.setCardResult("Your batteries are not enough!\nChoose another number!");
            }
        }else{
            this.slavers.setCardResult("Your double cannons are not enough!\nChoose another number!");
        }

        if(enoughBatteries){
            if(currentPlayer.getShipboard().getActivatedPower(answer) < slavers.getAttackValue()){
                for(Client c : clientList){
                    c.update(new MsgForOthers("The player [" + currentPlayer.getNickname() +"]"
                            + " is choosing members to lose, please wait!", currentPlayer.getNickname()));
                }
                currentClient.update(new ManageCabins(remainingToLose, currentPlayer));
                askNextPlayer();
            }else{
                defeated = true;
                String choiceString = "You have defeated the slavers!\n"
                        + "You can earn [" + slavers.getCosmicCredits() + "] cosmic credits by losing ["
                        + (-slavers.getFlyDays()) +  "] fly days!"
                        + "[0] --> Nah, I don't wanna waste the time"
                        + "[1] --> Yeah, why not?";
                String msgForGui = "You have defeated the slavers!\n"
                        + "You can earn [" + slavers.getCosmicCredits() + "] cosmic credits by losing ["
                        + (-slavers.getFlyDays()) +  "] fly days!";
                currentClient.update(new PlayerOptionRequest(choiceString, msgForGui, 1, false));
            }
        }else{
            currentClient.update(new CardProcessInfo(slavers.getCardResult()));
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
                currentPlayer.setCosmicCredits(currentPlayer.getCosmicCredits() + slavers.getCosmicCredits());
                controller.movePlayer(currentPlayer, slavers.getFlyDays());
                updatePositions(currentPlayer, slavers.getFlyDays());
                for(Client client : clientList) {
                    client.update(new UpdateCurrentPlayer(currentPlayer.getNickname()));
                }
                String msgForOthers = "The player [" + currentPlayer.getNickname() +"] has lost ["+ (-slavers.getFlyDays()) + "] flydays!";
                sendMsgToOthers(msgForOthers, currentPlayer);

                slavers.setCardResult("You've got " + slavers.getCosmicCredits() + " cosmic credits!");
                currentClient.update(new CardProcessInfo(slavers.getCardResult()));
                for(Client c: clientList){
                    c.update(new MsgForOthers("The player ["
                            + player.getNickname() +"] has got ["
                            + slavers.getCosmicCredits() + "] cosmic credits!"
                            , player.getNickname()));
                }
                slavers.setCardResult("Ended process");
                this.setEndProcess(true);
                return;
            }
            slavers.setCardResult("Ended process");
            this.setEndProcess(true);
        }
    }

    /**
     *  The process ends when all defeated players complete ManageCabin and the winner has chose
     *  the effect
     * */
    @Override
    public void setEndProcess(boolean endProcess){
        countPLayer --;
        if(countPLayer == 0){
            super.setEndProcess(true);
        }
    }
}
