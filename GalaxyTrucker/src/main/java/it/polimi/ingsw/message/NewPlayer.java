package it.polimi.ingsw.message;

import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.network.client.Client;
import it.polimi.ingsw.network.server.ClientHandler;
import it.polimi.ingsw.network.server.LobbyHandler;
import it.polimi.ingsw.network.server.Server;
import it.polimi.ingsw.view.UI;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Collections;

public class NewPlayer implements Message {

    private String nickname;

    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }
}
