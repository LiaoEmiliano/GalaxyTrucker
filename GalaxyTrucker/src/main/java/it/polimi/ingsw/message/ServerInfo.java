package it.polimi.ingsw.message;

import it.polimi.ingsw.network.client.Client;
import it.polimi.ingsw.network.server.LobbyHandler;
import it.polimi.ingsw.network.server.Server;
import it.polimi.ingsw.network.server.ServerImplementation;
import it.polimi.ingsw.view.UI;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;

public class ServerInfo implements Message {

    @Serial
    private static final long serialVersionUID = 1L;
    private String message;
    private String nickname;

    ArrayList<String> listLobbies = new ArrayList<>();
    private int level;

    private Server server = null;
    private int port;

    /**
     * Class constructor
     */
    public ServerInfo() {
        this.message = "List of lobbies";
    }

    /**
     * Getter for message
     *
     * @return String
     */
    public String getMessage() {
        return message;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    /**
     * Setter for message
     *
     * @param message : message to send at the client
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Setter for server
     *
     * @param server the server
     */
    public void setServer(Server server) {
        this.server = server;
    }

    /**
     * Getter for server
     *
     * @return server
     */
    public Server getServer() {
        return server;
    }

    /**
     * Setter for lobbies
     *
     * @param lobbies: list of lobbies information as string
     */
    public void setListLobbies(ArrayList<String> lobbies) {
        this.listLobbies = lobbies;
    }

    /**
     * Getter for lobbies
     *
     * @return ArrayList<String>: list of lobbies information as String
     */
    public ArrayList<String> getListLobbies() {
        return listLobbies;
    }

    /**
     * Setter for port number
     *
     * @param port port number
     */
    public void setPort(int port) {
        this.port = port;
    }

    /**
     * Getter for port
     *
     * @return port number
     */
    public int getPort() {
        return this.port;
    }

    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }
}
