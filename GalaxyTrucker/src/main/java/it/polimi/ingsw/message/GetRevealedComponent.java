package it.polimi.ingsw.message;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.model.ComponentSet;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.model.components.Component;
import it.polimi.ingsw.model.components.Empty;
import it.polimi.ingsw.network.client.Client;
import it.polimi.ingsw.network.server.LobbyHandler;
import it.polimi.ingsw.network.server.Server;
import it.polimi.ingsw.view.UI;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;

public class GetRevealedComponent implements Message{

    @Serial
    private static final long serialVersionUID = 1L;
    private int uidToGet;
    private String myNickname;
    private Player myPlayer;
    private String message = "";

    public GetRevealedComponent(int uidToGet, String myNickname) {
        this.uidToGet = uidToGet;
        this.myNickname = myNickname;
    }

    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

    public int getUidToGet() {
        return uidToGet;
    }

    public void setUidToGet(int uidToGet) {
        this.uidToGet = uidToGet;
    }

    public String getMyNickname() {
        return myNickname;
    }

    public void setMyNickname(String myNickname) {
        this.myNickname = myNickname;
    }

    public Player getMyPlayer() {
        return myPlayer;
    }

    public void setMyPlayer(Player myPlayer) {
        this.myPlayer = myPlayer;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
