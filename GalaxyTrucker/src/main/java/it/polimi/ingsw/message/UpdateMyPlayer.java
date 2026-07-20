package it.polimi.ingsw.message;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.enums.Action;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.network.client.Client;
import it.polimi.ingsw.network.server.LobbyHandler;
import it.polimi.ingsw.network.server.Server;
import it.polimi.ingsw.view.UI;

import java.io.Serial;
import java.rmi.RemoteException;



public class UpdateMyPlayer implements Message {

    @Serial
    private static final long serialVersionUID = 1L;
    private Player player;
    private Action action;
    private String result = "";
    private int row;
    private int col;

    public UpdateMyPlayer(Player player, Action action, int row, int col) {
        this.player = player;
        this.action = action;
        this.row = row;
        this.col = col;
    }

    public UpdateMyPlayer(Player player, Action action) {
        this.player = player;
        this.action = action;
    }

    public UpdateMyPlayer(Player player) {
        this.player = player;
        this.action = Action.Default;
    }

    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public Action getAction() {
        return action;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getResult() {
        return result;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }
}
