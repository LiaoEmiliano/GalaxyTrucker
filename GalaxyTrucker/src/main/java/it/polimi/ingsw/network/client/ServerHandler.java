package it.polimi.ingsw.network.client;

import it.polimi.ingsw.message.Message;
import it.polimi.ingsw.message.ServerInfo;
import it.polimi.ingsw.network.server.Server;

import java.io.*;
import java.net.Socket;
import java.rmi.RemoteException;

public class ServerHandler implements Server, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    private transient final ObjectOutputStream oos;
    private transient final ObjectInputStream ois;
    private transient final Socket socket;

    /**
     * Sets up new ServerHandler, which stays on the client and manages the connection to the lobbies manager server.
     * @param socket            server socket
     * @throws RemoteException  if something goes wrong with the network
     */
    public ServerHandler(Socket socket) throws RemoteException {
        this.socket = socket;

        try {
            this.oos = new ObjectOutputStream(socket.getOutputStream());
        } catch (IOException e) {
            e.printStackTrace();
            throw new RemoteException("Cannot create output stream2 ", e);
        }
        try {
            this.ois = new ObjectInputStream(socket.getInputStream());
        } catch (IOException e) {
            e.printStackTrace();
            throw new RemoteException("Cannot create input stream2 ", e);
        }
    }

    /**
     * Writes the message to the oos in order to let the ServerImplementation manage effectively manage it.
     * @param client           client that sent the message
     * @param m                 message
     * @throws RemoteException if something goes wrong with the network
     */
    public void manageMessage(Client client, Message m) throws RemoteException {
        synchronized (oos){
            try {
                oos.flush();
                oos.writeObject(m);
                oos.flush();
            } catch (IOException e) {
                e.printStackTrace();
                throw new RemoteException("Cannot send message", e);
            }
        }
    }

    /**
     * Checks if there are messages from server to receive. If there are it updates the client passing the message.
     * @param client           client that sent the message
     * @throws RemoteException if something goes wrong with the server
     */
    public void receive(Client client) throws RemoteException{
        synchronized (ois){
            Message m;
            try {
                m = (Message) ois.readObject();
            } catch (java.net.SocketException e) {
                throw new RemoteException("Connection reset", e);
            } catch (java.io.EOFException e) {
                throw new RemoteException("Server closed connection", e);
            } catch (IOException e) {
                throw new RemoteException("Network error", e);
            } catch (ClassNotFoundException e) {
                throw new RemoteException("Message format error", e);
            }
            client.update(m);
        }
    }
    /**
     * close socket connection client -> server
     */
    public void closeSocket(){
        try {
            if (oos != null) {
                oos.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing output stream: " + e.getMessage());
        }
        
        try {
            if (ois != null) {
                ois.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing input stream: " + e.getMessage());
        }
        
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing socket: " + e.getMessage());
        }
        
        System.out.println("ServerHandler connection closed successfully");
    }
}
