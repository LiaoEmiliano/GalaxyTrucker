package it.polimi.ingsw.message;

import it.polimi.ingsw.model.adventurecards.AdventureCard;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;

public class PlayerFirstRequest implements Message {

    @Serial
    private static final long serialVersionUID = 1L;
    private String msgForGui;
    private AdventureCard card;
    private int maxIndex;
    private boolean numIndex;

    public PlayerFirstRequest(AdventureCard card, String msgForGui, int maxIndex, boolean numIndex) {
        this.card = card;
        this.maxIndex = maxIndex;
        this.msgForGui = msgForGui;
        this.numIndex = numIndex;
    }

    public String getMsgForGui() {
        return msgForGui;
    }

    public AdventureCard getCard() {
        return card;
    }

    public int getMaxIndex() {
        return maxIndex;
    }

    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

    public boolean isNumIndex() {
        return numIndex;
    }
}
