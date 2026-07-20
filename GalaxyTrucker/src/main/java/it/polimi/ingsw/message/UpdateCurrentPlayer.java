package it.polimi.ingsw.message;

import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;

public class UpdateCurrentPlayer implements Message {

    @Serial
    private static final long serialVersionUID = 1L;
    private String currentPlayerName;

    public UpdateCurrentPlayer(String currentPlayerName) {
        this.currentPlayerName = currentPlayerName;
    }

    public String getCurrentPlayerName() {return this.currentPlayerName;}

    @Override
    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }
}
