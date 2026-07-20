package it.polimi.ingsw.model.adventurecards;

import it.polimi.ingsw.controller.adventureCardsControllers.CardHandler;
import it.polimi.ingsw.controller.adventureCardsControllers.SlaversHandler;
import it.polimi.ingsw.model.components.Cabin;
import it.polimi.ingsw.model.Player;

import java.io.Serial;
import java.util.ArrayList;
/**
 *  Slavers, engage in combat against players until they are defeated.
 *  Player who lost will lose astronauts.
 *  The winner will receive some cosmicCredits
 * */
public class Slavers extends AdventureCard {

    @Serial
    private static final long serialVersionUID = 1L;
    private final int attackValue;
    private final int lostMembers;
    private final int cosmicCredits;

    /**
     * Constructor of Slavers
     * */
    public Slavers(int level, int flyDays, int attackDamage, int lostMembers, int cosmicCredits, String frontPath, String backPath) {
        super("Slavers", level, flyDays, frontPath, backPath);
        this.attackValue = attackDamage;
        this.lostMembers = lostMembers;
        this.cosmicCredits = cosmicCredits;
    }

    @Override
    public String getDescription() {
        return null;
    }

    /**
     * return the handler of Slavers
     * */
    @Override
    public CardHandler getHandler() {
        return new SlaversHandler(this);
    }

    /**
     * return the attack value of this card
     * */
    public int getAttackValue() {
        return attackValue;
    }

    /**
     * return number of astronauts to lose
     * */
    public int getLostMembers() {
        return lostMembers;
    }

    /**
     * return the number of cosmicCredits
     * */
    public int getCosmicCredits() {
        return cosmicCredits;
    }
}
