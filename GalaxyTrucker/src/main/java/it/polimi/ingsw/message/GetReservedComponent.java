package it.polimi.ingsw.message;

import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;

public class GetReservedComponent implements Message{

    @Serial
    private static final long serialVersionUID = 1L;
    private String nickname;
    private int index;
    private Player player;

    public GetReservedComponent(String myNickname, int index){
        this.index = index;
        this.nickname = myNickname;
    }

    @Override
    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

    public String getNickname() {
        return nickname;
    }

    public int getIndex() {
        return index;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public Player getPlayer() {
        return player;
    }
}
