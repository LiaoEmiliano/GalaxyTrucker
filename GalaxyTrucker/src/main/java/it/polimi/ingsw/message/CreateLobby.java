package it.polimi.ingsw.message;

import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;

public class CreateLobby implements Message {

    @Serial
    private static final long serialVersionUID = 1L;
    private int numPlayers;
    private String nickname;
    private String uiType;
    private Client client;
    private int level;

    /**
     * Class constructor
     *
     * @param numPlayer number of players for new lobby
     * @param nickname  nickname of creator of lobby which is also the first player
     */
    public CreateLobby(int numPlayer, String nickname,int level) {
        this.numPlayers = numPlayer;
        this.nickname = nickname;
        this.client = client;
        this.level = level;
    }

    /**
     * return number of player for the lobby created
     *
     * @return int number of player for the lobby
     */
    public int getNumPlayers() {
        return numPlayers;
    }

    /**
     * return the nickname of the player who created the lobby
     *
     * @return String nickname of the player who created the lobby
     */
    public String getNickname() {
        return nickname;
    }

    /**
     * return the type of game the player who created the lobby is playing UI or GUI
     *
     * @return String the type of game the player who created the lobby is playing UI or GUI
     */
    public String getUiType() {
        return uiType;
    }

    /**
     * set the type of game the player who created the lobby is playing UI or GUI
     *
     * @param uiType the type of game the player who created the lobby is playing UI or GUI
     */
    public void setUiType(String uiType) {
        this.uiType = uiType;
    }

    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public int getLevel() {
        return level;
    }
}
