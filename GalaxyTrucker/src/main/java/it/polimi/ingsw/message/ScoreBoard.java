package it.polimi.ingsw.message;

import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;

public class ScoreBoard implements Message {

    @Serial
    private static final long serialVersionUID = 1L;
    private String message;

    public ScoreBoard(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this,client);
    }
}
