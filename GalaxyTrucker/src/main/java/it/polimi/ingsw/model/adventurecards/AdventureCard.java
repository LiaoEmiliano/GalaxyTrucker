package it.polimi.ingsw.model.adventurecards;

import it.polimi.ingsw.controller.adventureCardsControllers.CardHandler;

import java.io.Serial;
import java.io.Serializable;


/**
 * Abstract class AdventureCard
 * Defines common properties and behavior of AdventureCard
 * */
public abstract class AdventureCard implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    private final String name;
    private final int flyDays;
    private final int level;
    private final String frontPath;
    private final String backPath;
    private String cardResult;
    private String inputRequest;
    private String description;
    private boolean cardResolved;

    public void setInputRequest(String inputRequest) {
        this.inputRequest = inputRequest;
    }

    /**
     * Constructor of AdventureCard
     * */
    public AdventureCard(String name, int level, int flyDays, String frontPath, String backPath) {
        this.name = name;
        this.level = level;
        this.flyDays = flyDays;
        this.frontPath = frontPath;
        this.backPath = backPath;
        this.cardResult = "";
    }

    /**
     *  returns the name of the card
     * */
    public String getName() {
        return name;
    }

    /**
     * setter for the card's result
     * */
    public void setCardResult(String cardResult) {
        this.cardResult = cardResult;
    }
    /**
     * returns the card's result
     * */
    public String getCardResult() {
        return cardResult;
    }
    /**
     * returns the card's description
     * */
    public String getDescription() {
        return description;
    }
    /**
     * returns the flyDays to lose
     * */
    public int getFlyDays() {
        return flyDays;
    }
    /**
     * returns the card's level
     * */
    public int getLevel() {
        return level;
    }

    /**
     * returns the card's front path
     * */
    public String getFrontPath() {
        return frontPath;
    }
    /**
     * returns the card's back path
     * */
    public String getBackPath() {
        return backPath;
    }

    /**
     * returns the card's handler
     * */
    public abstract CardHandler getHandler();
    /**
     * returns the card's inputRequest
     * */
    public String getInputRequest() {
        return inputRequest;
    }

    /**
     * set the card's description
     * */

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCardResolved(boolean cardResolved) {
        this.cardResolved = cardResolved;
    }
    /**
     * returns if card is resolved
     * */
    public boolean isCardResolved() {
        return cardResolved;
    }
}
