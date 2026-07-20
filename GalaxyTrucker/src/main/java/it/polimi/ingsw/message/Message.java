package it.polimi.ingsw.message;

import it.polimi.ingsw.network.client.Client;
import it.polimi.ingsw.network.server.Server;
import it.polimi.ingsw.view.UI;

import java.io.Serializable;
import java.rmi.RemoteException;

public interface Message extends Serializable {

    void accept(MessageVisitor messageVisitor, Client client) throws RemoteException;
}
