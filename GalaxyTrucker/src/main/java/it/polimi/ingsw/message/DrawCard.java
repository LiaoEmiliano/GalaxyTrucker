package it.polimi.ingsw.message;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.model.adventurecards.AdventureCard;
import it.polimi.ingsw.network.client.Client;
import it.polimi.ingsw.network.server.LobbyHandler;
import it.polimi.ingsw.network.server.Server;
import it.polimi.ingsw.view.UI;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;

public class DrawCard implements Message {

    @Serial
    private static final long serialVersionUID = 1L;
    private AdventureCard card;
    private String nickname;
    private ArrayList<Player> players;

    public DrawCard(String nickName) {
        this.nickname = nickName;
    }

    public AdventureCard getCard() {
        return card;
    }

    public String getNickname() {
        return nickname;
    }

    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

    public void setPlayers(ArrayList<Player> players) {
        this.players = players;
    }

    public ArrayList<Player> getPlayers() {
        return players;
    }
}
