package it.polimi.ingsw.controller.adventureCardsControllers;

import it.polimi.ingsw.message.*;
import it.polimi.ingsw.model.Good;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.model.adventurecards.AbandonedStation;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;

/**
 * AbandonedStationHandler, handle input and output for the card AbandonedStation
 * */
public class AbandonedStationHandler extends CardHandler {
    @Serial
    private static final long serialVersionUID = 1L;
    private Client currentClient;
    private Player currentPlayer;
    private final AbandonedStation abandonedStation;
    private final ArrayList<Good> availableGoods;
    private int playerIndex;

    /**
     * Constructor of AbandonedStationHandler
     * */
    public AbandonedStationHandler(AbandonedStation card) {
        this.abandonedStation = card;
        availableGoods = this.abandonedStation.getGoods();
    }

    @Override
    public void handleCard(ArrayList<Client> clients, ArrayList<Player> players) {
        playerIndex = 0;
        setClients(clients);
        setPlayers(players);
        currentClient = this.clientList.getFirst();
        currentPlayer = this.players.getFirst();
        try {
            askForInput();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    private void askNextPlayer() throws RemoteException {
        playerIndex++;
        if(playerIndex < players.size()){
            currentPlayer = players.get(playerIndex);
            currentClient = clientList.get(playerIndex);
            askForInput();
        }else{
            abandonedStation.setCardResult("Ended process");
            setEndProcess(true);
        }
    }
    /**
     * ask if the player want to accept this card
     * */
    public void askForInput() throws RemoteException {
        int numAstronauts = currentPlayer.getShipboard().getTotalAstronauts();
        if (numAstronauts > this.abandonedStation.getLostMembers()) {
            StringBuilder inputRequest = new StringBuilder("You found an abandoned station!"
                    + "You can lose [" + (-abandonedStation.getFlyDays()) + "] fly Days"
                    + "in exchange of the following goods:\n");
            for (Good good : availableGoods) {
                inputRequest.append("< ").append(good.getColour()).append(" ").append(" >\n");
            }
            inputRequest.append("Would you like to take this chance?\n")
                    .append("[0] --> Nah, I'd rather keep my members\n")
                    .append("[1] --> Yeah, why not?");
            this.abandonedStation.setInputRequest(inputRequest.toString());
            this.abandonedStation.setCardResult("");
            String msgForGui = "Would you like to take this chance?";
            try {
                currentClient.update(new PlayerFirstRequest(this.abandonedStation, msgForGui , 1, false));
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        } else {
            this.abandonedStation.setCardResult("You have not enough members, you lost this chance!");
            currentClient.update(new CardProcessInfo(this.abandonedStation.getCardResult()));
            askNextPlayer();
        }
    }
    /**
     * Handle the player answer.
     * If the card has not been accepted yet, the method will ask each player.
     * If the card is accepted from a player, the answer is redirected to resolveGoods
     * */
    @Override
    public void managePlayerAnswer(Player player, int answer) throws RemoteException {
        if(answer == 1){
            String msg = "The player [" + currentPlayer.getNickname() + "] is loading the goods, please wait!";
            for(Client client : clientList){
                client.update(new MsgForOthers(msg, currentPlayer.getNickname()));
            }

            msg = "The player [" + currentPlayer.getNickname() + "] has lost [" + (-abandonedStation.getFlyDays()) +"] flydays!";
            sendMsgToOthers(msg, currentPlayer);

            controller.movePlayer(currentPlayer, abandonedStation.getFlyDays());
            updatePositions(currentPlayer, abandonedStation.getFlyDays());

            for(Client client : clientList) {
                client.update(new UpdateCurrentPlayer(currentPlayer.getNickname()));
            }

            currentClient.update(new ManageGoods(availableGoods));
        }else{
            askNextPlayer();
        }
    }

    /**
     * Handle the player choice
     * */
    @Override
    public void managePlayerChoice(Player player, int answer) throws RemoteException {

    }

}
