package it.polimi.ingsw.controller.adventureCardsControllers;

import it.polimi.ingsw.message.*;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.model.adventurecards.AbandonedShip;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;

/**
 * AbandonedShipHandler handle input and output for the card AbandonedShip
 * */
public class AbandonedShipHandler extends CardHandler {
    @Serial
    private static final long serialVersionUID = 1L;
    private final AbandonedShip abandonedShip;
    private Client currentClient;
    private Player currentPlayer;
    private int playerIndex = 0;
    private int remainingToLose ;

    /**
     * constructor of AbandonedShipHandler
     * */
    public AbandonedShipHandler(AbandonedShip card) {
        this.abandonedShip = card;
    }

    /**
     * called by server when a AbandonedShip is drawn
     * */
    @Override
    public void handleCard(ArrayList<Client> clients, ArrayList<Player> players) {
        setClients(clients);
        setPlayers(players);
        currentPlayer = players.getFirst();
        currentClient = this.clientList.getFirst();
        this.remainingToLose = this.abandonedShip.getLostMembers();
        try {
            askForInput();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * ask if the player want to accept this card
     * */
    private void askForInput() throws RemoteException {
        String msgForOthers;

        int numAstronauts = currentPlayer.getShipboard().getTotalAstronauts();
        if (numAstronauts > this.abandonedShip.getLostMembers()) {
                String inputRequest = "You found an abandoned ship!"
                        + "You can lose [" + abandonedShip.getLostMembers() + "] members "
                        + "and [" + (-abandonedShip.getFlyDays()) + "] fly Days "
                        + "in exchange of [" + abandonedShip.getCosmicCredits() + "] cosmic credits!\n"
                        + "Would you like to take this chance?\n"
                        + "[0] --> Nah, I'd rather keep my members\n"
                        + "[1] --> Yeah, why not?\n";
                this.abandonedShip.setInputRequest(inputRequest);
                this.abandonedShip.setCardResult("");

                msgForOthers = "The player [" + currentPlayer.getNickname() + "] is choosing!";
                sendMsgToOthers(msgForOthers, currentPlayer);

                String msgForGui = "Would you like to take this chance?";
                try {
                    currentClient.update(new PlayerFirstRequest(this.abandonedShip, msgForGui , 1, false));
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
        } else{
            this.abandonedShip.setCardResult("You have not enough members to lose, you lost this chance!");
            currentClient.update(new CardProcessInfo(this.abandonedShip.getCardResult()));
            askNextPlayer();
        }
    }

    private void askNextPlayer() throws RemoteException {
        playerIndex++;
        if(playerIndex < players.size()){
            currentPlayer = players.get(playerIndex);
            currentClient = clientList.get(playerIndex);
            askForInput();
        }else{
            abandonedShip.setCardResult("Ended process");
            setEndProcess(true);

        }
    }

    /**
     * Handle the player answer.
     * If the card has not been accepted yet, the method will ask each player.
     * If the card is accepted from a player, communicate to other players and
     * resolve card effect
     * */
    @Override
    public void managePlayerAnswer(Player player, int answer) throws RemoteException {
        if(answer == 1){
            String msg = "The player [" + currentPlayer.getNickname() + "] is choosing astronauts to lose, please wait!";
            sendMsgToOthers(msg, currentPlayer);
            controller.movePlayer(currentPlayer, abandonedShip.getFlyDays());
            updatePositions(currentPlayer, abandonedShip.getFlyDays());

            for(Client client : clientList) {
                client.update(new UpdateCurrentPlayer(currentPlayer.getNickname()));
            }
            msg = "The player [" + currentPlayer.getNickname() + "] has lost [" + (-abandonedShip.getFlyDays()) +"] flydays!";
            sendMsgToOthers(msg, currentPlayer);

            currentClient.update(new ManageCabins(remainingToLose, currentPlayer));
        }else if(answer == 0){
            askNextPlayer();
        }else{
            askForInput();
        }
    }

    /**
     * handle player's choice
     * */
    @Override
    public void managePlayerChoice(Player player, int answer) throws RemoteException {

    }
}