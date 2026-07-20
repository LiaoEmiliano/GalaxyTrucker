package it.polimi.ingsw.message;

import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;

public class RevertHourglass implements Message{

    @Serial
    private static final long serialVersionUID = 1L;
    String message;
    String myNickname;
    boolean flipped = false;
    boolean constructionFinished;

    public RevertHourglass(String myNickname, boolean constructionFinished) {
        this.myNickname = myNickname;
        this.constructionFinished = constructionFinished;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public String getMyNickname() {
        return myNickname;
    }

    @Override
    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

    public boolean isConstructionFinished() {
        return constructionFinished;
    }

    public void setFlipped(boolean flipped) {
        this.flipped = flipped;
    }

    public boolean isFlipped() {
        return flipped;
    }
}
