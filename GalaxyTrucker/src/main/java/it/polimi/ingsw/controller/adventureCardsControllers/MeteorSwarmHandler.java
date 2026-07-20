package it.polimi.ingsw.controller.adventureCardsControllers;

import it.polimi.ingsw.message.*;
import it.polimi.ingsw.model.Meteor;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.model.adventurecards.MeteorSwarm;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;

/**
 * MeteorSwarmHandler handle input and output for the card MeteorSwarm
 * */
public class MeteorSwarmHandler extends CardHandler {
    @Serial
    private static final long serialVersionUID = 1L;
    private final MeteorSwarm meteorSwarm;
    private final ArrayList<Meteor> meteors;
    private Player currentPlayer;
    private Client currentClient;
    private Meteor currentMeteor;
    private int playerIndex;

    /**
     * Constructor of MeteorSwarmHandler
     **/
    public MeteorSwarmHandler(MeteorSwarm meteorSwarm) {
        this.meteorSwarm = meteorSwarm;
        this.meteors = new ArrayList<>();
        this.meteors.addAll(meteorSwarm.getMeteors());
        this.playerIndex = 0;
    }

    @Override
    public void handleCard(ArrayList<Client> clients, ArrayList<Player> players) {
        setClients(clients);
        setPlayers(players);
        currentClient = clients.getFirst();
        currentPlayer = players.getFirst();
        try {
            nextMeteor();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    private void askNextPlayer() throws RemoteException {
        playerIndex++;

        if(playerIndex < players.size()){
            currentPlayer = players.get(playerIndex);
            currentClient = clientList.get(playerIndex);

            String msg = "It's the player [" + currentPlayer.getNickname() + "]'s turn!";
            sendMsgToOthers(msg, currentPlayer);
            currentClient.update(new MsgForOthers(msg, ""));

            nextMeteor();
        }else{
            meteorSwarm.setCardResult("Ended process");
            setEndProcess(true);
        }
    }

    private void nextMeteor() throws RemoteException {
        if (meteors.isEmpty()) {
            this.meteors.addAll(meteorSwarm.getMeteors());
            askNextPlayer();
        }else{
            this.currentMeteor = meteors.removeFirst();
            manageCurrentMeteor();
        }
    }

    private void manageCurrentMeteor() throws RemoteException {
        String toShow = buildOutputMessage();
        String msgToOthers = "";
        currentClient.update(new CardProcessInfo(toShow));

        boolean missed = currentMeteor.isMissed();

        if (missed) {
            meteorSwarm.setCardResult("The meteor missed your ship!");
            currentClient.update(new CardProcessInfo(meteorSwarm.getCardResult()));
            msgToOthers = "The meteor missed the ship of [" + currentPlayer.getNickname() + "]!";
            sendMsgToOthers(msgToOthers, currentPlayer);

            nextMeteor();
            return;
        }

        int realRow = currentMeteor.getRow() - Meteor.ROW_OFFSET;
        int realCol = currentMeteor.getCol() - Meteor.COL_OFFSET;
        if (currentMeteor.isBig()) {
            boolean cannonPresent = false;
            boolean doubleCannonPresent = false;
            switch (currentMeteor.getFromWhere()) {
                case North, South -> {
                    cannonPresent = currentPlayer.getShipboard().cannonPresenceByCol(realCol, currentMeteor.getFromWhere());
                    if (!cannonPresent) {
                        doubleCannonPresent = currentPlayer.getShipboard().doubleCannonPresenceByCol(realCol, currentMeteor.getFromWhere());
                    }
                }
                case East, West -> {
                    cannonPresent = currentPlayer.getShipboard().cannonPresenceByRow(realRow, currentMeteor.getFromWhere());
                    if (!cannonPresent) {
                        doubleCannonPresent = currentPlayer.getShipboard().doubleCannonPresenceByRow(realRow, currentMeteor.getFromWhere());
                    }
                }
            }
            if (cannonPresent) {
                currentMeteor.resolve(currentPlayer);
                msgToOthers = "The player [" + currentPlayer.getNickname() + "] has been protected by his cannon!";
                sendMsgToOthers(msgToOthers, currentPlayer);
                currentClient.update(new CardProcessInfo(currentMeteor.getResult()));
                currentMeteor.resetResult();
                nextMeteor();
            } else if (doubleCannonPresent) {
                askForCannon();
            } else {
                currentMeteor.resolve(currentPlayer, -1);
                msgToOthers = "The player [" + currentPlayer.getNickname() + "]'s shipboard has been taken!";
                sendMsgToOthers(msgToOthers, currentPlayer);
                currentClient.update(new CardProcessInfo(currentMeteor.getResult()));
                currentMeteor.resetResult();
                nextMeteor();
            }
        } else {
            if (currentPlayer.getShipboard().isShieldPresent(currentMeteor.getFromWhere())) {
                askForShield();
            } else {
                currentMeteor.resolve(currentPlayer, -1);
                currentClient.update(new CardProcessInfo(currentMeteor.getResult()));
                currentMeteor.resetResult();
                nextMeteor();
            }
        }
    }

    /**
     * Build output message
     * */
    private String buildOutputMessage() {
        String toShow;
        if (currentMeteor.isBig()) {
            toShow = "A big meteor is coming from " + currentMeteor.getFromWhere();
        } else {
            toShow = "A small meteor is coming from " + currentMeteor.getFromWhere();
        }
        switch (currentMeteor.getFromWhere()) {
            case North, South -> toShow += " in colum " + (currentMeteor.getCol());
            case East, West -> toShow += " in row " + (currentMeteor.getRow());
        }
        return toShow;
    }


    /**
     * Ask if the player want to activate a shield
     * */
    private void askForShield() {
        String inputRequest = """
                Do you want to activate a shield?
                [0] --> Nah, I don't need it
                [1] --> Yeah, I really need it'
                """;

        String msgToOthers = "The player [" + currentPlayer.getNickname() + "] is choosing to activate a shield!";
        sendMsgToOthers(msgToOthers, currentPlayer);

        meteorSwarm.setInputRequest(inputRequest);
        String msgForGui = "Do you want to activate a shield?";
        try {
            currentClient.update(new PlayerFirstRequest(meteorSwarm, msgForGui, 1, false));
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Ask if the player want to activate a doubleCannon
     * */
    private void askForCannon() {
        String inputRequest = """
                Do you want to activate a double cannon
                [0] --> Nah, I don't need it
                [1] --> Yeah, I really need it'
                """;
        String msgToOthers = "The player [" + currentPlayer.getNickname() + "] is choosing to activate a double cannon!";
        sendMsgToOthers(msgToOthers, currentPlayer);

        meteorSwarm.setInputRequest(inputRequest);
        String msgForGui = "Do you want to activate a double cannon?";
        try {
            currentClient.update(new PlayerFirstRequest(meteorSwarm, msgForGui, 1, false));
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Handle player's answer
     * */
    @Override
    public void managePlayerAnswer(Player player, int answer) throws RemoteException {
        currentMeteor.resolve(currentPlayer, answer);
        currentClient.update(new CardProcessInfo(currentMeteor.getResult()));
        nextMeteor();
    }

    @Override
    public void managePlayerChoice(Player player, int answer) throws RemoteException {

    }
}
