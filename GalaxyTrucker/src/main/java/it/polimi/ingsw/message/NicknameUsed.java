package it.polimi.ingsw.message;

import it.polimi.ingsw.network.client.Client;
import it.polimi.ingsw.network.server.Server;
import it.polimi.ingsw.view.UI;

import java.io.Serial;
import java.rmi.RemoteException;

public class NicknameUsed implements Message {

    @Serial
    private static final long serialVersionUID = 1L;
    private final String message = "This nickname has already been used, please choose a different one!";

    /**
     * Getter for message
     * @return String a message that specify what type of error it is ex. nickname already used in the lobby or nickname not in the previous lobby
     */
    public String getMessage() {
        return message;
    }

    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }
}
