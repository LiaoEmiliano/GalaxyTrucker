package it.polimi.ingsw.model;

import it.polimi.ingsw.model.components.Component;
import it.polimi.ingsw.model.components.Empty;
import it.polimi.ingsw.model.components.Storage;
import it.polimi.ingsw.enums.GoodColour;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Player contains information of a single player.
 * Player is identified by nickname, unique in a single game.
 */
public class Player implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    private final String nickname;
    private Shipboard shipboard;
    private String title;
    private int cosmicCredits;
    private int score;
    private String color;
    private Component componentInHand = new Empty();

    private int laps;
    private int position;

    private boolean inTravel = true;
    private boolean flightCompleted = true;

    /**
     * Constructor of Player
     */
    public Player(String nickname, int level, Component cabin) {
        this.nickname = nickname;
        this.shipboard = new Shipboard(level, cabin);
        this.cosmicCredits = 0;
        this.color = shipboard.getComponent(2, 3).getFrontPath();
        laps = 0;
        this.score = 0;
        this.title = "";
    }

    /**
     * Launch the given component on the given shipBoard coordinate
     *
     * @param component component to launch
     * @param row       shipBoard row
     * @param col       shipBoard col
     */
    public boolean launchComponent(Component component, int row, int col) {
        return this.shipboard.launchComponent(component, row, col);
    }

    /**
     * Reserve the component that can be launched later
     *
     * @param component component to reserve
     */
    public boolean reserveComponent(Component component) {
        return this.shipboard.reserveComponent(component);
    }

    /**
     * Returns the component that player has drawn and not launched yet
     */
    public Component getComponentInHand() {
        return this.componentInHand;
    }

    /**
     * Set component in player's hand
     */
    public void setComponentInHand(Component component) {
        this.componentInHand = component;
    }

    /**
     * Returns if the first component is launched
     */
    public boolean isFirstComponentLaunched() {
        return this.shipboard.isFirstComponentLaunched();
    }

    public List<List<int[]>> getConnectedGroups() {
        return shipboard.getConnectedGroups();
    }

    /**
     * Returns player's nickname
     */
    public String getNickname() {
        return nickname;
    }

    /**
     * Returns player's shipBoard
     */
    public Shipboard getShipboard() {
        return shipboard;
    }

    /**
     * Return player's score
     */
    public int getScore() {
        return score;
    }

    /**
     * Returns player's cosmicCredits
     */
    public int getCosmicCredits() {
        return cosmicCredits;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Add new cosmicCredits
     */
    public void addCosmicCredits(int credits) {
        this.cosmicCredits += credits;
    }

    /**
     * Check if the player equals to given object
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Player player = (Player) o;
        return Objects.equals(nickname, player.nickname);
    }

    /**
     * Returns player's hash
     */
    @Override
    public int hashCode() {
        return Objects.hash(nickname);
    }

    @Override
    public String toString() {
        return "Player{" +
                "nickname='" + nickname + '\'' +
                ", score=" + score +
                ", title='" + title + '\'' +
                '}';
    }

    /**
     * Setter for shipBoard
     *
     * @param shipboard new shipBoard
     */
    public void setShipboard(Shipboard shipboard) {
        this.shipboard = shipboard;
    }

    /**
     * End construction and check shipBoard connections
     */
    public void prepareToTravel() {
        this.shipboard.prepareToTravel();
    }


    public Component getPreviousComponent() {
        return shipboard.getPreviousComponent();
    }

    public void emptyPreviousComponent() {
        shipboard.emptyPreviousComponent();
    }

    public void setCosmicCredits(int cosmicCredits) {
        this.cosmicCredits = cosmicCredits;
    }



    public void setInTravel(boolean inTravel) {
        this.inTravel = inTravel;
    }


    public boolean isInTravel() {
        return inTravel;
    }


    /**
     * Sell all goods on player's shipBoard.
     * If the player doesn't complete the flight, get only half of the price
     */
    public void sellGoods() {
        ArrayList<Good> goods = shipboard.getAllGoodsOnBoard();
        int tot = 0;
        for (Good good : goods) {
            tot += good.getValue();
        }
        if (!flightCompleted) {
            this.cosmicCredits += tot / 2;
            return;
        }
        this.cosmicCredits += tot;
    }

    /**
     * Return laps completed
     */
    public int getLaps() {
        return laps;
    }

    /**
     * Setter for laps
     *
     * @param laps new laps
     */
    public void setLaps(int laps) {
        this.laps = laps;
    }

    /**
     * Returns player position in flight
     */
    public int getPosition() {
        return position;
    }

    public Component getReservedComponent(int pos) {
        return shipboard.getReservedComponentByPos(pos);
    }

    public void emptyReservedComponent(int pos) {
        Component[] reservedComponents = shipboard.getReservedComponents();
        reservedComponents[pos] = new Empty();
    }

    /**
     * Setter for position
     *
     * @param position new position
     */
    public void setPosition(int position) {
        this.position = position;
    }

    /**
     * Setter for flightCompleted
     *
     * @param completed new state
     */
    public void setFlightCompleted(Boolean completed) {
        this.flightCompleted = completed;
    }

    /**
     * Returns color
     */
    public String getColor() {
        return this.color;
    }

    public void emptyComponentInHand() {
        this.componentInHand = new Empty();
    }

    public boolean isFlightCompleted(){
        return flightCompleted;
    }
}
