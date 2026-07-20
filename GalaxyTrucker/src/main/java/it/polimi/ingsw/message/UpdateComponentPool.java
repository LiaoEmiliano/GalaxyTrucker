package it.polimi.ingsw.message;

import it.polimi.ingsw.model.ComponentSet;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;

public class UpdateComponentPool implements Message{

    @Serial
    private static final long serialVersionUID = 1L;
    ComponentSet componentSet;

    public UpdateComponentPool(ComponentSet componentSet) {
        this.componentSet = componentSet;
    }

    @Override
    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

    public ComponentSet getComponentSet() {
        return componentSet;
    }
}
