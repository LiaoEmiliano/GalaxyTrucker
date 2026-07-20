package it.polimi.ingsw.message;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.model.components.Component;
import it.polimi.ingsw.network.client.Client;
import it.polimi.ingsw.network.server.LobbyHandler;
import it.polimi.ingsw.network.server.Server;
import it.polimi.ingsw.view.UI;

import java.io.Serial;
import java.rmi.RemoteException;

public class DrawComponent implements Message{

    @Serial
    private static final long serialVersionUID = 1L;
    private Component componentDrawn;
    private String myNickname;
    private Player player;
    private String myMsg = "[Component Drawn]";

    public DrawComponent(String myName){
        this.myNickname = myName;
    }

    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

    public Component getComponentDrawn() {
        return componentDrawn;
    }

    public void setComponentDrawn(Component componentDrawn) {
        this.componentDrawn = componentDrawn;
    }

    public String getMyNickname() {
        return myNickname;
    }

    public void setMyNickname(String myNickname) {
        this.myNickname = myNickname;
    }

    public String getMyMsg() {
        return myMsg;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public Player getPlayer() {
        return player;
    }
}
