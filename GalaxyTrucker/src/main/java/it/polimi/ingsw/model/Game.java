package it.polimi.ingsw.model;

import it.polimi.ingsw.model.adventurecards.AdventureCard;
import it.polimi.ingsw.model.components.Component;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Optional;

/**
 * Game contains all information about a single game
 */
public class Game implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private ArrayList<Player> players;
    private ComponentSet components;
    private Deck finalDeck;
    private int level;
    private ArrayList<Deck> visibleDecks;
    private Deck invisibleDeck;
    private int gamePhase;
    private Player currentPlayer;
    private Player[] occupiedPosition;
    public static int BOARD_SIZE;
    private ArrayList<Player> notInFlightPlayers;

    /**
     * Constructor of Game
     */
    public Game(ArrayList<String> nicknames, int level) {
        this.players = new ArrayList<>();
        for (int i = 0; i < nicknames.size(); i++) {
            players.add(new Player(nicknames.get(i), level, ComponentSet.getStartingCabins().get(i)));
        }
        this.components = new ComponentSet();
        this.finalDeck = new Deck();
        this.level = level;

        if (this.level == 0) {
            BOARD_SIZE = 18;
            occupiedPosition = new Player[BOARD_SIZE];
        } else {
            BOARD_SIZE = 24;
            occupiedPosition = new Player[BOARD_SIZE];
        }

        visibleDecks = new ArrayList<>();
        invisibleDeck = new Deck();
        this.notInFlightPlayers = new ArrayList<>();
        gamePhase = 0;
    }

    /**
     * Adds the given deck to visibleDecks
     */
    public void addVisibleDeck(Deck deck) {
        visibleDecks.add(deck);
    }

    public void setInvisibleDeck(Deck deck) {
        invisibleDeck = deck;
    }

    /**
     * Method used for test, adds a new player to the game
     *
     * @param player the new player to add to the game
     */
    public void addPlayer(Player player) {
        this.players.add(player);
    }

    /**
     * Get a component from components
     *
     * @return the component got from components
     */
    public synchronized Component drawComponent() {
        return components.drawComponent();
    }

    public void setComponents(ComponentSet components) {
        this.components = components;
    }

    /**
     * Returns the list of players
     */
    public ArrayList<Player> getPlayers() {
        return players;
    }

    /**
     * Returns componentSet
     */
    public ComponentSet getComponentSet() {
        return components;
    }

    /**
     * Returns the finalDeck
     */
    public Deck getFinalDeck() {
        return finalDeck;
    }

    /**
     * Returns level
     */
    public int getLevel() {
        return level;
    }

    public ArrayList<Deck> getVisibleDecks() {
        return visibleDecks;
    }

    /**
     * Returns  invisibleDeck
     */
    public Deck getInvisibleDeck() {
        return invisibleDeck;
    }

    /**
     * Returns gamePhase
     */
    public int getGamePhase() {
        return gamePhase;
    }

    /**
     * Setter for gamePhase
     *
     * @param gamePhase new gamePhase
     */
    public void setGamePhase(int gamePhase) {
        this.gamePhase = gamePhase;
    }


    /**
     * Update the sequence of action for the players
     */
    public void updateActionSequence() {
        players.sort((p1, p2) -> {
            if (p1.getLaps() != p2.getLaps()) {
                return Integer.compare(p2.getLaps(), p1.getLaps());
            }
            return Integer.compare(p2.getPosition(), p1.getPosition());
        });

        for (int i = 1; i < players.size(); i++) {
            if (players.get(i).getLaps() < players.getFirst().getLaps()) {
                if (players.get(i).getPosition() < players.getFirst().getPosition()) {
                    players.get(i).setInTravel(false);
                }
            }
        }
    }

    /**
     * Updates player in players
     */
    public void updatePlayer(int index, Player player) {
        players.set(index, player);
    }

    /**
     * Setter of currentPlayer
     *
     * @param player new currentPlayer
     */
    public synchronized void setCurrentPlayer(Player player) {
        this.currentPlayer = player;
    }

    /**
     * Setter for finalDeck
     *
     * @param cards new list of cards
     */
    public void setFinalDeck(ArrayList<AdventureCard> cards) {
        this.finalDeck.setCards(cards);
    }

    /**
     * Returns currentPlayer
     */
    public synchronized Player getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Setter for players
     *
     * @param players new list of players
     */
    public void setPlayers(ArrayList<Player> players) {
        this.players = players;
    }

    /**
     * Move player the to the new given position
     */

    public void movePlayer(Player player, int newPosition, int lapsCompleted) {
        player.setPosition(newPosition);
        player.setLaps(player.getLaps() + lapsCompleted);
        occupiedPosition[newPosition] = player;
    }

    /**
     * Returns the position occupied by players
     */
    public Player[] getOccupiedPosition() {
        return occupiedPosition;
    }

    /**
     * Returns list of players not in flight
     */
    public ArrayList<Player> getNotInFlightPlayers() {
        return notInFlightPlayers;
    }

    /**
     * Add the given player in notInFlightPlayers
     */
    public void addNotInFlightPlayer(Player player) {
        notInFlightPlayers.add(player);
    }

    public void adddPositionScore() {
        int score = (level == 0)?4:8;
        int offset = (level == 0)?1:2;
        for (Player player : notInFlightPlayers) {
            if (player.isFlightCompleted()) {
                player.addCosmicCredits(score);
                score -= offset;
            }
        }
    }

    public void addShipScore() {
        int score = (level == 0)?2:4;
        ArrayList<Integer> exposedConn = new ArrayList<>();
        for (Player notInFlightPlayer : notInFlightPlayers) {
            exposedConn.add(notInFlightPlayer.getShipboard().getExposedConnectionsQuantity());
        }
        Optional<Integer> min = exposedConn.stream().min(Integer::compareTo);
        if (min.isPresent()) {
            Player player = notInFlightPlayers.get(exposedConn.indexOf(min.get()));
            player.addCosmicCredits(score);
        }
    }
}
