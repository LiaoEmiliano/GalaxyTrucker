package it.polimi.ingsw.message;

import it.polimi.ingsw.network.client.Client;
import it.polimi.ingsw.network.server.LobbyHandler;
import it.polimi.ingsw.network.server.Server;
import it.polimi.ingsw.network.server.ServerImplementation;
import it.polimi.ingsw.view.UI;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;

public class JoinLobby implements Message {

    @Serial
    private static final long serialVersionUID = 1L;
    private String nickname;
    private int numLobby;
    private boolean validNickname = false;
    private String uiType;
    private boolean validLobby = false;

    /**
     * Class constructor
     *
     * @param numLobby choice taken by player to join or create the new lobby
     */
    public JoinLobby(int numLobby, String nickname) {
        this.numLobby = numLobby;
        this.nickname = nickname;
    }

    /**
     * Getter for choice taken by player
     *
     * @return -1 or number of one of the open lobbies
     */
    public int getNumLobby() {
        return numLobby;
    }

    /**
     * Getter for UI type
     *
     * @return type of ui
     */
    public String getUiType() {
        return uiType;
    }

    public String getNickname() {
        return nickname;
    }

    /**
     * Setter for uiType
     *
     * @param uiType type of UI
     */
    public void setUiType(String uiType) {
        this.uiType = uiType;
    }

    public boolean isValidNickname() {
        return validNickname;
    }

    public void setValidNickname(boolean validNickname) {
        this.validNickname = validNickname;
    }

    public boolean isValidLobby() {
        return validLobby;
    }

    public void setValidLobby(boolean validLobby) {
        this.validLobby = validLobby;
    }

    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }
}
