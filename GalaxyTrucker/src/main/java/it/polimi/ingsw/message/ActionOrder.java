package it.polimi.ingsw.message;

import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;

public class ActionOrder implements Message{

    @Serial
    private static final long serialVersionUID = 1L;
    private ArrayList<Player> players;

    public ActionOrder() {
        players = new ArrayList<>();
    }
    @Override
    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

    public void setPlayers(ArrayList<Player> players) {
        this.players = players;
    }

    public ArrayList<Player> getPlayers() {return players;}

}
