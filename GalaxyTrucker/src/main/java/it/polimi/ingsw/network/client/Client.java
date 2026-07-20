package it.polimi.ingsw.network.client;

import it.polimi.ingsw.message.*;

import java.io.Serializable;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface Client extends Remote, Serializable {
    void receive() throws RemoteException;
    /**
     * Makes the client update its state based on the type of message sent.
     * @param message  Message received by the server
     * @throws RemoteException if something goes wrong with the network
     */
    void update(Message message) throws RemoteException;
}
