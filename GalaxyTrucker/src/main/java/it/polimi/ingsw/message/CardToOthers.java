package it.polimi.ingsw.message;

import it.polimi.ingsw.model.adventurecards.AdventureCard;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;

public class CardToOthers implements Message {

    @Serial
    private static final long serialVersionUID = 1L;
    private AdventureCard card;
    private String nickname;

    public CardToOthers(AdventureCard card, String nickname) {
        this.card = card;
        this.nickname = nickname;
    }

    public AdventureCard getCard() {
        return card;
    }
    public String getNickname() {
        return nickname;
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
