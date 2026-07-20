package it.polimi.ingsw.message;

import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.enums.RequestState;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.Map;

public class ManageCabins implements Message {

    @Serial
    private static final long serialVersionUID = 1L;
    Player player;
    RequestState requestState;
    int remainingToLose;
    String nickname;
    Map<Integer, Integer> choiceMap;

    public ManageCabins(int remainingToLose, Player player) {
        this.requestState = RequestState.REQUESTED;
        this.player = player;
        this.remainingToLose = remainingToLose;
    }

    public ManageCabins(String nickname, Map<Integer, Integer> choiceMap) {
        this.nickname = nickname;
        this.requestState = RequestState.SELECTED;
        this.choiceMap = choiceMap;
    }

    @Override
    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

    public RequestState getRequestState() {
        return this.requestState;
    }

    public int getRemainingToLose() {
        return this.remainingToLose;
    }

    public Player getPlayer() {
        return this.player;
    }

    public Map<Integer, Integer> getChoiceMap() {
        return this.choiceMap;
    }

    public String getNickname() {
        return this.nickname;
    }
}
