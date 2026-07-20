package it.polimi.ingsw.controller.adventureCardsControllers;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.message.MsgForOthers;
import it.polimi.ingsw.message.UpdatePosition;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.io.Serializable;
import java.rmi.RemoteException;
import java.util.ArrayList;

/**
 * Abstract class CardHandler
 * Defines common properties and behavior of CardHandler
 * */
public abstract class CardHandler implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    protected ArrayList<Player> players;
    protected ArrayList<Client> clientList;
    protected GameController controller;
    protected boolean endProcess = false;

    /**
     * returns the list of players
     * */
    public ArrayList<Player> getPlayers() {
        return players;
    }

    /**
     * setter for clientList
     * */
    public void setClients(ArrayList<Client> clients) {
        this.clientList = clients;
    }

    /**
     * setter for players
     * */
    public void setPlayers(ArrayList<Player> players) {
        this.players = players;
    }


    public void sendMsgToOthers(String msg, Player currentPlayer){
        for(Client client : clientList){
            try {
                client.update(new MsgForOthers(msg, currentPlayer.getNickname()));
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * setter for endProcess
     * */
    public void setEndProcess(boolean endProcess) {
        this.endProcess = endProcess;
    }

    /**
     * returns endProcess
     * */
    public boolean isEndProcess() {
        return endProcess;
    }

    public abstract void handleCard(ArrayList<Client> clients , ArrayList<Player> players) throws RemoteException;
    public abstract void managePlayerAnswer(Player player, int answer) throws RemoteException;
    public abstract void managePlayerChoice(Player player, int answer) throws RemoteException;

    /**
     * Handle completion of cabin management by a specific player.
     * Default implementation does nothing, subclasses can override if needed.
     */
    public void handleCabinManagementCompleted(String playerNickname) throws RemoteException {
        // Default implementation - does nothing
    }

    /**
     * Find the currentPlayer, returns the index of the player p in players with the same nickname
     * of the given player
     * */
    public int findCurrentPlayerIndex(ArrayList<Player> players, Player player) {
        for(Player p: players) {
            if(p.getNickname().equals(player.getNickname())) {
                return players.indexOf(p);
            }
        }
        return 0;
    }

    public GameController getController() {
        return controller;
    }

    public void setController(GameController controller) {
        this.controller = controller;
    }


    /**
     * Check the number of human astronauts on the player's ship.
     * If is 0 then the player has to leave the flight
     * */
    public void checkMembers(Player player) {
        if (player.getShipboard().getNumHuman() == 0) {
            player.setInTravel(false);
            player.setFlightCompleted(false);
        }
    }

    public void updatePositions(Player currentPlayer, int stepsToTake) throws RemoteException {
        for(Client client : clientList){
            client.update(new UpdatePosition(currentPlayer.getNickname(), stepsToTake));
        }
    }

}
