package it.polimi.ingsw.network.server;

import it.polimi.ingsw.message.Message;
import it.polimi.ingsw.network.client.Client;

import java.io.Serializable;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface Server extends Remote, Serializable{
    /**
     * Receives a message from given client.
     * @param client client that send the message
     * @throws RemoteException if something goes wrong with the network
     */
    void manageMessage(Client client, Message message) throws RemoteException;
    void receive(Client client) throws RemoteException;
}
