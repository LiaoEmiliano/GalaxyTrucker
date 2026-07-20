package it.polimi.ingsw.controller.adventureCardsControllers;

import it.polimi.ingsw.message.*;
import it.polimi.ingsw.model.Good;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.model.adventurecards.Planets;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * PlanetsHandler handle input and output for the card Planets
 */
public class PlanetsHandler extends CardHandler {
    @Serial
    private static final long serialVersionUID = 1L;
    private final Planets planets;
    private Client currentClient;
    private Player currentPlayer;
    private final ArrayList<Player> leaveSequence;
    private final Map<Player, Integer> playerChoice;
    private final ArrayList<Good>[] availablePlanets;
    private int playerIndex;
    private final ArrayList<Boolean> resolved;

    /**
     * Constructor of PlanetsHandler
     */
    public PlanetsHandler(Planets planets) {
        this.planets = planets;
        this.playerIndex = 0;
        this.playerChoice = new HashMap<>();
        this.leaveSequence = new ArrayList<>();
        this.availablePlanets = this.planets.getGoods();
        this.resolved = new ArrayList<>();
    }

    @Override
    public void handleCard(ArrayList<Client> clients, ArrayList<Player> players) {
        setClients(clients);
        setPlayers(players);
        currentClient = clients.getFirst();
        currentPlayer = players.getFirst();
        askForPlanet();
    }

    private void askNextPlayer(){
        playerIndex++;
        if(playerIndex < players.size()){
            currentPlayer = players.get(playerIndex);
            currentClient = clientList.get(playerIndex);
            askForPlanet();
        }else if(resolved.size() >= players.size()){
            planets.setCardResult("Ended process");
            super.setEndProcess(true);
        }
    }

    /**
     * Ask if the currentPlayer want to land on an available planet
     */
    private void askForPlanet() {
        String toShow = buildPlanetChoice();
        try {
            toShow += "Which one do you want to launch?";
            currentClient.update(new PlayerOptionRequest(toShow, toShow, planets.getGoods().length-1, true));
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Handle player's answer
     */
    @Override
    public void managePlayerAnswer(Player player, int answer) throws RemoteException {

    }

    /**
     * Handle player's choice
     */
    @Override
    public void managePlayerChoice(Player player, int answer) throws RemoteException {
        if (answer == -1) {
            this.planets.setCardResult("Refused by player");
            currentClient.update(new CardResult(this.planets));
            resolved.add(true);
            setEndProcess(true);
            askNextPlayer();
        } else if (answer < -1 || answer >= availablePlanets.length) {
            currentClient.update(new CardProcessInfo("Not a valid index"));
            askForPlanet();
        } else if (playerChoice.containsValue(answer)) {
            currentClient.update(new CardProcessInfo("Planet occupied!"));
            askForPlanet();
        } else {
            for(Client client : clientList){
                String toShow = "The player [" + currentPlayer.getNickname() + "] landed on the planet [" + answer + "]!";
                client.update(new MsgForOthers(toShow, currentPlayer.getNickname()));
            }

            currentClient.update(new CardProcessInfo("Landing on the planet [" + answer + "]!"));

            playerChoice.put(currentPlayer, answer);
            leaveSequence.addFirst(currentPlayer);
            currentClient.update(new ManageGoods(planets.getGoods()[answer]));
            askNextPlayer();
        }
    }

    /**
     * Build output message based on available planets
     */
    public String buildPlanetChoice() {
        StringBuilder toShow = new StringBuilder("Available Planets:\n");
        for (int i = 0; i < availablePlanets.length; i++) {
            if (!playerChoice.containsValue(i)) {
                toShow.append(i).append(". Contents:\n").append(availablePlanets[i].toString()).append("\n");
            }
        }
        toShow.append("Enter the index of a planet to land on or [-1] to skip!\n");
        return toShow.toString();
    }

    @Override
    public synchronized void setEndProcess(boolean endProcess) {
        if(resolved.size() >= players.size()) {
            String msgToOthers;
            for (Player p : leaveSequence) {
                controller.movePlayer(p, planets.getFlyDays());
                msgToOthers = "The player [" + p.getNickname() + "] has lost [" + (-planets.getFlyDays()) + "] flyDays!";
                sendMsgToOthers(msgToOthers, p);
                try {
                    updatePositions(p, planets.getFlyDays());
                    for(Client client : clientList) {
                        client.update(new UpdateCurrentPlayer(currentPlayer.getNickname()));
                    }
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
            }
            planets.setCardResult("Ended process");
            super.setEndProcess(true);
        }
    }
}
