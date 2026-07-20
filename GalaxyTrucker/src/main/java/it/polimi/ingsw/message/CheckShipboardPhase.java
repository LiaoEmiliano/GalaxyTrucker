package it.polimi.ingsw.message;

import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.enums.RequestState;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

public class CheckShipboardPhase implements Message{

    @Serial
    private static final long serialVersionUID = 1L;
    private String message = "Let's check our shipboards!";
    private RequestState selected;
    private List<int[]> groupSelected;
    private List<List<int[]>> groups;
    private String nickname;
    private Player updatedPlayer;

    public CheckShipboardPhase(RequestState selected, String nickname){
        this.selected = selected;
        this.nickname = nickname;
        this.groupSelected = new ArrayList<int[]>();
        this.groups = new ArrayList<>();
    }

    public CheckShipboardPhase(RequestState selected, String nickname, List<int[]> groupSelected){
        this.selected = selected;
        this.nickname = nickname;
        this.groupSelected = groupSelected;
    }

    @Override
    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public RequestState getSelected() {
        return selected;
    }

    public void setSelected(RequestState selected) {
        this.selected = selected;
    }

    public List<List<int[]>> getGroups() {
        return groups;
    }

    public void setGroups(List<List<int[]>> groups) {
        this.groups = groups;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public List<int[]> getGroupSelected() {
        return groupSelected;
    }

    public void setGroupSelected(List<int[]> groupSelected) {
        this.groupSelected = groupSelected;
    }

    public Player getUpdatedPlayer() {
        return updatedPlayer;
    }

    public void setUpdatedPlayer(Player updatedPlayer) {
        this.updatedPlayer = updatedPlayer;
    }
}
