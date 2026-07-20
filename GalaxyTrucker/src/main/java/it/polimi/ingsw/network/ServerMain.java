package it.polimi.ingsw.network;

import it.polimi.ingsw.network.server.ServerImplementation;

import java.rmi.RemoteException;

public class ServerMain {

    public static void main(String[] args) throws RemoteException {
        ServerImplementation s = new ServerImplementation();
        s.serverStart(args);
    }
}
