package it.polimi.ingsw.message;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.model.Deck;
import it.polimi.ingsw.network.client.Client;
import it.polimi.ingsw.network.server.LobbyHandler;
import it.polimi.ingsw.network.server.Server;
import it.polimi.ingsw.view.UI;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;

public class DeckInfo implements Message {

    @Serial
    private static final long serialVersionUID = 1L;
    private int deckId;

    private ArrayList<Deck> visibleDecks;

    public DeckInfo(int deckId) {
        this.deckId = deckId;
    }


    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

    public ArrayList<Deck> getVisibleDecks() {
        return visibleDecks;
    }

    public void setVisibleDecks(ArrayList<Deck> visibleDecks) {
        this.visibleDecks = visibleDecks;
    }

    public int getDeckId() {
        return deckId;
    }

    public void setDeckId(int deckId) {
        this.deckId = deckId;
    }
}
