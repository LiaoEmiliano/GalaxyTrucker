package it.polimi.ingsw.message;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.network.client.Client;
import it.polimi.ingsw.network.server.LobbyHandler;
import it.polimi.ingsw.network.server.Server;
import it.polimi.ingsw.view.UI;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;

public class ShipboardInfo implements Message {

    @Serial
    private static final long serialVersionUID = 1L;
    ArrayList<Player> otherPlayers = new ArrayList<Player>();
    Player currentPlayer;
    String myNickname;
    ArrayList<Player> players;

    public ShipboardInfo(String myNickname) {
        this.myNickname = myNickname;
    }

    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

    public ArrayList<Player> getOtherPlayers() {
        return otherPlayers;
    }

    public void addOtherPlayers(Player otherPlayers) {
        this.otherPlayers.add(otherPlayers);
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public void setCurrentPlayer(Player currentPlayer) {
        this.currentPlayer = currentPlayer;
    }

    public String getMyNickname() {
        return myNickname;
    }

    public void setMyNickname(String myNickname) {
        this.myNickname = myNickname;
    }

    public void setPlayers(ArrayList<Player> players) {
        this.players = players;
    }

    public ArrayList<Player> getPlayers() {
        return players;
    }
}
