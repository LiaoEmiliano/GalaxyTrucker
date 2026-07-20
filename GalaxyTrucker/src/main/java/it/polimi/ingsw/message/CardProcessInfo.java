package it.polimi.ingsw.message;

import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;

public class CardProcessInfo implements Message{

    @Serial
    private static final long serialVersionUID = 1L;
    String message;

    public CardProcessInfo(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    /**
     * @param messageVisitor
     * @param client
     * @throws RemoteException
     */
    @Override
    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this,client);
    }
}
