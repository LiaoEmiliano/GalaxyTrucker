package it.polimi.ingsw.message;

import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.enums.AlienType;
import it.polimi.ingsw.enums.RequestState;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class PrepareToTravel implements Message{

    @Serial
    private static final long serialVersionUID = 1L;
    private Map<AlienType, ArrayList<int[]>> coordinates;
    private final String myNickname;
    private final RequestState requestState;
    private Map<AlienType, int[]> selectedCabins;
    private Player updatedPlayer;


    public PrepareToTravel(String myNickname, RequestState requestState) {
        this.myNickname = myNickname;
        this.requestState = requestState;
        coordinates = new HashMap<>();
        coordinates.put(AlienType.Power, new ArrayList<>());
        coordinates.put(AlienType.Speed, new ArrayList<>());
    }

    public PrepareToTravel(String myNickname, Map<AlienType, int[]> selectedCabins) {
        this.myNickname = myNickname;
        this.selectedCabins = selectedCabins;
        this.requestState = RequestState.SELECTED;
        coordinates = new HashMap<>();
        coordinates.put(AlienType.Power, new ArrayList<>());
        coordinates.put(AlienType.Speed, new ArrayList<>());
    }

    @Override
    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

    public Map<AlienType, ArrayList<int[]>> getCoordinates() {
        return this.coordinates;
    }

    public void addCoordinates(AlienType type, int[] coordinates) {
        this.coordinates.get(type).add(coordinates);
    }

    public String getMyNickname() {
        return myNickname;
    }

    public RequestState getRequestState() {
        return requestState;
    }

    public Map<AlienType, int[]> getSelectedCabins() {
        return selectedCabins;
    }

    public Player getUpdatedPlayer() {
        return updatedPlayer;
    }

    public void setUpdatedPlayer(Player updatedPlayer) {
        this.updatedPlayer = updatedPlayer;
    }
}
