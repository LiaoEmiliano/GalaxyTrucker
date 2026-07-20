package it.polimi.ingsw.message;

import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.model.components.Component;
import it.polimi.ingsw.enums.Orientation;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;

public class ReturnComponent implements Message {

    @Serial
    private static final long serialVersionUID = 1L;
    private Component componentReturned = null;
    private String successMessage = "Component returned successfully";
    private String errorMessage = "Component not returned successfully";
    private String broadcastMessage = "";
    private Player player;
    private boolean returned = false;

    public ReturnComponent(Player player) {
        this.player = player;
    }

    private StringBuilder buildComponentInfo(Component component) {
        StringBuilder result = new StringBuilder();
        System.out.println("[Component Drawn]");
        result.append("+-----------+\n");
        result.append("|     ").append(component.getConnectionType(Orientation.North).value).append("     |\n");
        String name = component.getName();

        if (name.length() > 7) {
            name = name.substring(0, 7);
        }
        int padding = (7 - name.length()) / 2;
        String leftPad = " ".repeat(padding);
        String rightPad = " ".repeat(7 - name.length() - padding);

        result.append("|").append(component.getConnectionType(Orientation.West).value).append(" ")
                .append(leftPad).append(name).append(rightPad)
                .append(" ").append(component.getConnectionType(Orientation.East).value).append("|\n");

        result.append("|     ").append(component.getConnectionType(Orientation.South).value).append("     |\n");
        result.append("+-----------+");
        return result;
    }

    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

    public Component getComponentReturned() {
        return componentReturned;
    }

    public void setComponentReturned(Component componentReturned) {
        this.componentReturned = componentReturned;
    }

    public String getSuccessMessage() {
        return successMessage;
    }

    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getBroadcastMessage() {
        return broadcastMessage;
    }

    public void setBroadcastMessage(String broadcastMessage) {
        this.broadcastMessage = broadcastMessage;
    }


    public boolean isReturned() {
        return returned;
    }

    public void setReturned(boolean returned) {
        this.returned = returned;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public Player getPlayer() {
        return player;
    }
}
