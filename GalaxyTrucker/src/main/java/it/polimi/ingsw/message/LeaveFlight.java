package it.polimi.ingsw.message;

import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;

public class LeaveFlight implements Message{

    @Serial
    private static final long serialVersionUID = 1L;
    String nickname;

    public LeaveFlight(String nickname) {
        this.nickname = nickname;
    }


    public String getNickname() {
        return nickname;
    }

    @Override
    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }
}
