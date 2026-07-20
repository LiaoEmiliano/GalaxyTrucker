package it.polimi.ingsw.message;

import it.polimi.ingsw.model.adventurecards.AdventureCard;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;

public class CardResult implements Message {

    @Serial
    private static final long serialVersionUID = 1L;
    private AdventureCard card;

    public CardResult(AdventureCard card) {
        this.card = card;
    }

    @Override
    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

    public AdventureCard getCard() {
        return card;
    }
}
