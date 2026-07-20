package it.polimi.ingsw.message;

import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;

public class PlayerOptionRequest implements Message{

    @Serial
    private static final long serialVersionUID = 1L;
    private String message;
    private String msgForGui;
    private int maxIndex;
    private boolean numIndex;

    public PlayerOptionRequest(String message, String msgForGui, int maxIndex, boolean numIndex) {
        this.message = message;
        this.msgForGui = msgForGui;
        this.maxIndex = maxIndex;
        this.numIndex = numIndex;
    }

    public String getMessage(){
        return message;
    }

    public String getMsgForGui() {
        return msgForGui;
    }

    public int getMaxIndex() {
        return maxIndex;
    }

    public boolean isNumIndex() {
        return numIndex;
    }

    @Override
    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this,client);
    }
}
