package it.polimi.ingsw.network.server;

import it.polimi.ingsw.message.*;
import it.polimi.ingsw.network.client.Client;
import it.polimi.ingsw.network.client.ClientMessageVisitor;

import java.io.*;
import java.net.Socket;
import java.rmi.RemoteException;

public class ClientHandler implements Client {

    @Serial
    private static final long serialVersionUID = 1L;
    private Server server;
    private transient final ObjectOutputStream oos;
    private transient final ObjectInputStream ois;
    private transient final Socket clientSocket;
    /**
     * Sets up new ClientHandler, which stays on the server and manages the connection to a client.
     * @param server            server on which the ClientHandler is created (ServerImplementation or MainServer)
     * @param socket            client socket
     * @throws RemoteException  if something goes wrong with the network
     */
    public ClientHandler(Server server, Socket socket) throws RemoteException{
        this.server = server;
        this.clientSocket = socket;
        try {
            this.oos = new ObjectOutputStream(socket.getOutputStream());
            this.oos.flush();
            this.ois = new ObjectInputStream(socket.getInputStream());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Writes given message m on the socket oos in order to update the client
     * @param m                 message to send
     * @throws RemoteException if something goes wrong with the network
     */
    public void update(Message m) throws RemoteException {
        synchronized (oos) {
            try {
//              System.out.println("Sending a message to Client " + clientSocket.getRemoteSocketAddress() + ": received " + m);
                oos.writeObject(m);
                oos.flush();
                oos.reset();
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("Exception:   " + e);
                throw new RemoteException("Cannot send message", e);
            }
        }
    }


    /**
     * Setter for the server
     * @param server Server to set
     */
    public void setServer(Server server){
        this.server = server;
    }

    /**
     * Checks if there are messages to receive on the ois and calls the manageMessage function of the current server.
     * @throws RemoteException if something goes wrong with the network
     */
    public void receive() throws RemoteException {
        synchronized (ois) {
            Message message;
            try {
                message = (Message) ois.readObject();
                server.manageMessage(this, message);
            } catch (IOException e) {
                e.printStackTrace();
                throw new RemoteException("Cannot receive choice from client", e);
            } catch (ClassNotFoundException e) {
                e.printStackTrace();
                throw new RemoteException("Cannot deserialize choice from client", e);
            }
        }
    }

    /**
     * Close socket connection server -> client
     */
    public void closeConnection(){
        try {
            if (oos != null) {
                oos.close();
            }
            if (ois != null) {
                ois.close();
            }
            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close();
            }
            System.out.println("Client connection closed successfully");
        } catch (IOException e) {
            System.err.println("Error closing client connection: " + e.getMessage());
        }
    }

    public ClientMessageVisitor getClientMessageVisitor() {
        return null;
    }

}
