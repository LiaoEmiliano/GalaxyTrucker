package it.polimi.ingsw.message;

import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;

public class ConstructionPhaseStarted implements Message{

    @Serial
    private static final long serialVersionUID = 1L;
    private final String message = "The construction phase has been started!";
    private String playerName;
    private Player player;
    private int maxHourglassSteps = 0;

    public ConstructionPhaseStarted(String playerName, int maxHourglassSteps) {
        this.playerName = playerName;
        this.maxHourglassSteps = maxHourglassSteps;
    }

    public int getMaxHourglassSteps() {
        return maxHourglassSteps;
    }

    public String getMessage() {
        return message;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }
}
