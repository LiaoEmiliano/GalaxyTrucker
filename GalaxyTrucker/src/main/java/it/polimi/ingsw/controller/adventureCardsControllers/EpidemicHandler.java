package it.polimi.ingsw.controller.adventureCardsControllers;

import it.polimi.ingsw.message.CardResult;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.model.adventurecards.Epidemic;
import it.polimi.ingsw.model.components.Cabin;
import it.polimi.ingsw.network.client.Client;
import it.polimi.ingsw.enums.AlienType;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;

/**
 * EpidemicHandler handle input and output for the card Epidemic
 * */
public class EpidemicHandler extends CardHandler {
    @Serial
    private static final long serialVersionUID = 1L;
    private final Epidemic epidemic;
    private Client currentClient;
    private Player currentPlayer;
    private int playerIndex = 0;

    /**
     * Constructor of EpidemicHandler
     * */
    public EpidemicHandler(Epidemic epidemic) {
        this.epidemic = epidemic;
    }
    /**
     * The player who draws Epidemic is also the affected player.
     * Apply the effect and communicate the result
     * */
    @Override
    public void handleCard(ArrayList<Client> clients, ArrayList<Player> players) {
        setClients(clients);
        setPlayers(players);
        currentClient = this.clientList.getFirst();
        currentPlayer = this.players.getFirst();
        resolveEffect();
        try {
            currentClient.update(new CardResult(this.epidemic));
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    private void applyEffect(){
        int crew = currentPlayer.getShipboard().getTotalAstronauts();
        ArrayList<Cabin> affectedCabins = currentPlayer.getShipboard().getCabinConnectedTogether();
        int lost = 0;
        int alien = 0;

        String msgForOthers;

        msgForOthers = "The player [" + currentPlayer.getNickname() + "] is receiving the effect!";
        sendMsgToOthers(msgForOthers, currentPlayer);

        if (!affectedCabins.isEmpty()) {
            lost = affectedCabins.size();
            for (Cabin cabin : affectedCabins) {
                if (cabin.isAlienPresent()) {
                    cabin.setAlienPresence(AlienType.None);
                    alien = alien + 1;
                } else {
                    cabin.setAstronauts(cabin.getNumAstronauts() - 1);
                }
            }
        }

       // currentPlayer.getShipboard().updateAlienPresence();
        if (lost > 0) {
            currentPlayer.getShipboard().setTotalAstronauts(crew - affectedCabins.size());
            if(currentPlayer.getShipboard().getNumHuman() == 0){
                epidemic.setCardResult("You lost all humans! You must leave the flight!");
                currentPlayer.setInTravel(false);
                currentPlayer.setFlightCompleted(false);

                msgForOthers = "The player [" + currentPlayer.getNickname() + "] has lost all humans and must leave the flight!";
                sendMsgToOthers(msgForOthers, currentPlayer);
            }
            else{
                epidemic.setCardResult("You lost " + lost + " astronauts and " + alien + " aliens!");

                msgForOthers = "The player [" + currentPlayer.getNickname() + "] has lost " + lost + " astronauts and " + alien + " aliens!";
                sendMsgToOthers(msgForOthers, currentPlayer);
            }
        } else {
            epidemic.setCardResult("You don't have cabins (with livings) connected together! ");
            msgForOthers = "The player [" + currentPlayer.getNickname() + "] has no cabins (with livings) connected!";
            sendMsgToOthers(msgForOthers, currentPlayer);
        }
        epidemic.setCardResolved(true);
    }

    private void resolveEffect() {
        this.applyEffect();
        try {
            currentClient.update(new CardResult(this.epidemic));
            askNextPlayer();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    private void askNextPlayer() throws RemoteException {
        playerIndex++;
        if(playerIndex < players.size()){
            currentPlayer = players.get(playerIndex);
            currentClient = clientList.get(playerIndex);
            resolveEffect();
        }else{
            epidemic.setCardResult("Ended process");
            setEndProcess(true);
        }
    }

    @Override
    public void managePlayerAnswer(Player player, int answer) throws RemoteException {

    }

    @Override
    public void managePlayerChoice(Player player, int answer) throws RemoteException {

    }
}
