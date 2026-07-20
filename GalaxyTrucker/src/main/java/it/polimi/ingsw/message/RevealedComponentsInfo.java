package it.polimi.ingsw.message;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.model.ComponentSet;
import it.polimi.ingsw.network.client.Client;
import it.polimi.ingsw.network.server.LobbyHandler;
import it.polimi.ingsw.network.server.Server;
import it.polimi.ingsw.view.UI;

import java.io.Serial;
import java.rmi.RemoteException;

public class RevealedComponentsInfo implements Message {

    @Serial
    private static final long serialVersionUID = 1L;
    ComponentSet componentSet;

    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

    public ComponentSet getComponentSet() {
        return componentSet;
    }

    public void setComponentSet(ComponentSet componentSet) {
        this.componentSet = componentSet;
    }
}
