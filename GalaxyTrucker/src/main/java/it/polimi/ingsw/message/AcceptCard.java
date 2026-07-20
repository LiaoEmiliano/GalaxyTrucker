package it.polimi.ingsw.message;

import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;

public class AcceptCard implements Message{

    @Serial
    private static final long serialVersionUID = 1L;
    private final String myNickname;
    private final String choice;

    public AcceptCard(String myNickname, String choice) {
        this.myNickname = myNickname;
        this.choice = choice;
    }

    @Override
    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

    public String getMyNickname() {
        return myNickname;
    }

    public String getChoice() {
        return choice;
    }
}
