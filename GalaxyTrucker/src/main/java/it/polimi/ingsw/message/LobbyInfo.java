package it.polimi.ingsw.message;

import it.polimi.ingsw.network.client.Client;
import it.polimi.ingsw.network.server.Server;
import it.polimi.ingsw.view.UI;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;

public class LobbyInfo implements Message {

    @Serial
    private static final long serialVersionUID = 1L;
    private final ArrayList<String> nicknames;
    private final int maxPlayers;
    private final int count;

    /**
     * Class constructor
     * @param nicknames list with nicknames of players already in lobby
     * @param maxPlayers max players for this lobby
     * @param count number of players in lobby
     */
    public LobbyInfo(ArrayList<String> nicknames, int maxPlayers, int count){
        this.nicknames = nicknames;
        this.maxPlayers = maxPlayers;
        this.count= count;
    }

    /**
     * Getter for nicknames
     * @return list with nicknames of players already in lobby
     */
    public ArrayList<String> getNicknames() {
        return nicknames;
    }


    /**
     * Getter for max number of players
     * @return max number of players for this lobby
     */
    public int getMaxPlayers(){
        return maxPlayers;
    }

    /**
     * Getter for count of number of players in lobby
     * @return number of players in lobby
     */
    public int getCount(){
        return count;
    }

    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

}
