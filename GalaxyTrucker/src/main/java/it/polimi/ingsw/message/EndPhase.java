package it.polimi.ingsw.message;

import it.polimi.ingsw.enums.GamePhaseEnded;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;

public class EndPhase implements Message{

    @Serial
    private static final long serialVersionUID = 1L;
    private String nickname;
    private String msgForOthers;
    private String msgForMe = "Please wait other players to finish their construction!";
    private GamePhaseEnded gamePhaseEnded;

    public EndPhase(String nickname){
        this.nickname = nickname;
        this.msgForOthers = "The player [" + nickname + "] has ended construction!";
        this.gamePhaseEnded = GamePhaseEnded.ConstructionPhaseEnded;
    }

    public EndPhase(String nickname, GamePhaseEnded gamePhaseEnded, String msgForOthers){
        this.nickname = nickname;
        this.msgForMe = "";
        this.gamePhaseEnded = gamePhaseEnded;
        this.msgForOthers = msgForOthers;
    }

    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getMsgForOthers() {
        return msgForOthers;
    }

    public void setMsgForOthers(String msgForOthers) {
        this.msgForOthers = msgForOthers;
    }

    public String getMsgForMe() {
        return msgForMe;
    }

    public void setMsgForMe(String msgForMe) {
        this.msgForMe = msgForMe;
    }

    public GamePhaseEnded getGamePhaseEnded() {
        return gamePhaseEnded;
    }
}
