package it.polimi.ingsw.message;

import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;

public class UpdatePosition implements Message{

    @Serial
    private static final long serialVersionUID = 1L;
    private String playerToMove;
    private int stepToTake;

    public UpdatePosition(String playerToMove, int stepToTake) {
        this.playerToMove = playerToMove;
        this.stepToTake = stepToTake;
    }

    public String getPlayerToMove() {return playerToMove;}

    public int getStepToTake() {return stepToTake;}


    @Override
    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }
}
