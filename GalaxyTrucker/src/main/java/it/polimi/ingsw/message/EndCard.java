package it.polimi.ingsw.message;

import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.model.adventurecards.AdventureCard;
import it.polimi.ingsw.network.client.Client;
import it.polimi.ingsw.network.server.Server;
import it.polimi.ingsw.view.UI;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;

public class EndCard implements Message{

    @Serial
    private static final long serialVersionUID = 1L;
    private AdventureCard card;
    private ArrayList<Player> updatedPlayers;

    public EndCard(AdventureCard card, ArrayList<Player> players) {
        this.card = card;
        this.updatedPlayers = players;
    }

    public AdventureCard getCard() {
        return card;
    }

    public ArrayList<Player> getUpdatedPlayers() {
        return updatedPlayers;
    }

    @Override
    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this,client);
    }

}
