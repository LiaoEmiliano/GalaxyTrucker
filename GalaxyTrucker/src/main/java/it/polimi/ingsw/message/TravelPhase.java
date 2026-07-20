package it.polimi.ingsw.message;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.network.client.Client;
import it.polimi.ingsw.network.server.LobbyHandler;
import it.polimi.ingsw.network.server.Server;
import it.polimi.ingsw.view.UI;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;

public class TravelPhase implements Message{

    @Serial
    private static final long serialVersionUID = 1L;
    private final String message = "The travel phase has been started!";
    private int nextGamePhase;
    private ArrayList<Player> players;

    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

    public String getMessage() {
        return message;
    }

    public void setPlayers(ArrayList<Player> players) {
        this.players = players;
    }

    public ArrayList<Player> getPlayers() {
        return players;
    }
}
