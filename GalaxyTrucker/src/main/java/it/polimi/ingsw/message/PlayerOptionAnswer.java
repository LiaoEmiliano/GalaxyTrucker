package it.polimi.ingsw.message;

import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;

public class PlayerOptionAnswer implements Message{

    @Serial
    private static final long serialVersionUID = 1L;
    private int choice;
    private Player player;

    public PlayerOptionAnswer(Player player, int choice) {
        this.player = player;
        this.choice = choice;
    }

    public Player getPlayer() {
        return player;
    }

    public int getChoice() {
        return choice;
    }

    @Override
    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this,client);
    }
}
