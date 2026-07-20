package it.polimi.ingsw.controller.adventureCardsControllers;

import it.polimi.ingsw.message.*;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.model.adventurecards.OpenSpace;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;

/**
 * OpenSpaceHandler handle input and output for the card OpenSpace
 */
public class OpenSpaceHandler extends CardHandler {
    @Serial
    private static final long serialVersionUID = 1L;
    private final OpenSpace openSpace;
    private Client currentClient;
    private Player currentPlayer;
    private int playerIndex = 0;
    ArrayList<Boolean> resolved;

    /**
     * Constructor of OpenSpaceHandler
     */
    public OpenSpaceHandler(OpenSpace openSpace) {
        this.openSpace = openSpace;
        resolved = new ArrayList<>();
    }

    @Override
    public void handleCard(ArrayList<Client> clients, ArrayList<Player> players) {
        setClients(clients);
        setPlayers(players);
        currentClient = clients.getFirst();
        currentPlayer = players.getFirst();
        askForInput();
    }

    /**
     * Ask each player the number of doubleEngines they want to activate
     */
    private void askForInput() {
        String msgForOthers;
        msgForOthers = "Waiting for the player [" + currentPlayer.getNickname() + "]'s choice!";
        sendMsgToOthers(msgForOthers, currentPlayer);

        int numDoubleEngines = currentPlayer.getShipboard().getNumDoubleEngines();
        int numRemainingBatteries = currentPlayer.getShipboard().getRemainingBatteryAmount();
        if (numDoubleEngines > 0) {
            if (numRemainingBatteries > 0) {
                String inputRequest = "Your base speed is:" + currentPlayer.getShipboard().getBaseSpeed() + "\n";
                inputRequest += "You have:\n"
                        + "[Double engines] --> [" + currentPlayer.getShipboard().getNumDoubleEngines() + "]\n"
                        + "[Batteries] --> [" + currentPlayer.getShipboard().getRemainingBatteryAmount() + "]\n"
                        + "How many double engine do you want to activate?";
                this.openSpace.setInputRequest(inputRequest);
                this.openSpace.setCardResult("");
                try {
                    if(numDoubleEngines > numRemainingBatteries){
                        numDoubleEngines = numRemainingBatteries;
                    }
                    currentClient.update(new PlayerFirstRequest(this.openSpace, inputRequest, numDoubleEngines, true));
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
            } else {
                this.openSpace.setCardResult("You have no remaining batteries, your [Speed] is: ["
                        + currentPlayer.getShipboard().getBaseSpeed() + "]");
                msgForOthers = "The player [" + currentPlayer.getNickname() + "] has no remaining batteries! His [Speed] is: ["
                        + currentPlayer.getShipboard().getBaseSpeed() + "]";
                sendMsgToOthers(msgForOthers, currentPlayer);
                try {
                    currentClient.update(new CardProcessInfo(openSpace.getCardResult()));
                    applyEffect(currentPlayer, 0);
                    askNextPlayer();
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
            }
        }else {
            if(currentPlayer.getShipboard().getBaseSpeed() > 0) {
                this.openSpace.setCardResult("You have no double engines, your [Speed] is: ["
                        + currentPlayer.getShipboard().getBaseSpeed() + "]");

                msgForOthers = "The player [" + currentPlayer.getNickname() + "] has no remaining double engines! His [Speed] is: ["
                        + currentPlayer.getShipboard().getBaseSpeed() + "]";
                sendMsgToOthers(msgForOthers, currentPlayer);
            }
            else {
                this.openSpace.setCardResult("You have no engines, your [Speed] is: [0]");
                msgForOthers = "The player [" + currentPlayer.getNickname() + "] has no engines! His [Speed] is: [0]";
                sendMsgToOthers(msgForOthers, currentPlayer);
            }

            try {
                currentClient.update(new CardProcessInfo(openSpace.getCardResult()));
                applyEffect(currentPlayer, 0);
                askNextPlayer();
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void askNextPlayer() throws RemoteException {
        if(resolved.size()==playerIndex) return;
        playerIndex++;
        if (playerIndex < players.size()) {
            currentPlayer = players.get(playerIndex);
            currentClient = clientList.get(playerIndex);
            for(Client client : clientList){
                client.update(new UpdateCurrentPlayer(currentPlayer.getNickname()));
            }
            askForInput();
        }
    }

    /**
     * Handle player's answer
     */
    @Override
    public void managePlayerAnswer(Player player, int answer) throws RemoteException {
        boolean enoughBatteries = false;
        int i = this.findCurrentPlayerIndex(players,player);
        currentPlayer = players.get(i);
        currentClient = clientList.get(i);
        if(checkEnoughEngines(answer)){
            if(checkEnoughBatteries(answer)){
                enoughBatteries = true;
            }else{
                this.openSpace.setCardResult("Your batteries are not enough!\nChoose another number!");
            }
        } else {
            this.openSpace.setCardResult("Your double engines are not enough!\nChoose another number!");
        }

        if(enoughBatteries){
            this.applyEffect(currentPlayer, answer);
            int index = getPlayers().indexOf(currentPlayer);
            clientList.get(index).update(new CardProcessInfo(openSpace.getCardResult()));
            askNextPlayer();
        } else {
            int index = getPlayers().indexOf(currentPlayer);
            clientList.get(index).update(new CardProcessInfo(openSpace.getCardResult()));
            askForInput();
        }
    }

    public void applyEffect(Player player, int answer) throws RemoteException {
        player.getShipboard().consumeBattery(answer);
        int speed = player.getShipboard().getActivatedSpeed(answer);

        if (speed <= 0) {
            openSpace.setCardResult("You must leave the game!");
            player.setInTravel(false);
            player.setFlightCompleted(false);
        } else {
            controller.movePlayer(player, speed);
            updatePositions(player, speed);
            for(Client client : clientList) {
                client.update(new UpdateCurrentPlayer(currentPlayer.getNickname()));
            }
            openSpace.setCardResult("You've gotten ["+speed+"] flyDays, moved to position " + currentPlayer.getPosition() + " !");
        }
        int index = getPlayers().indexOf(player);
        clientList.get(index).update(new CardProcessInfo(openSpace.getCardResult()));
        resolved.add(true);
        setEndProcess(true);
    }

    /**
     * Check if the player has enough doubleEngines
     */
    private boolean checkEnoughEngines(int toActivate) {
        return currentPlayer.getShipboard().enoughDoubleEngines(toActivate);
    }

    /**
     * Check if the player has enough batteries
     */
    private boolean checkEnoughBatteries(int toActivate) {
        return currentPlayer.getShipboard().enoughBatteries(toActivate);
    }

    @Override
    public void managePlayerChoice(Player player, int answer) throws RemoteException {

    }

    @Override
    public synchronized void setEndProcess(boolean endProcess) {
        if(resolved.size() == players.size()){
            super.setEndProcess(endProcess);
        }
    }
}