package it.polimi.ingsw.model.adventurecards;

import it.polimi.ingsw.model.CannonFire;
import it.polimi.ingsw.controller.adventureCardsControllers.CardHandler;
import it.polimi.ingsw.controller.adventureCardsControllers.PiratesHandler;

import java.io.Serial;
import java.util.ArrayList;

/**
 *  Pirates, engage in combat against players until they are defeated.
 *  Player who lost has to defend his ship from cannonFires.
 *  The winner will receive some cosmicCredits
 * */
public class Pirates extends AdventureCard {

    @Serial
    private static final long serialVersionUID = 1L;
    private final int attackValue;
    private final ArrayList<CannonFire> attacks;
    private final int cosmicCredits;

    /**
     *  Constructor of Pirates
     * */
    public Pirates(int level, int flyDays, int cosmicCredits, int attackValue, ArrayList<CannonFire> attacks, String frontPath, String backPath) {
        super("Pirates", level, flyDays, frontPath, backPath);
        this.cosmicCredits = cosmicCredits;
        this.attackValue = attackValue;
        this.attacks = attacks;
    }

    @Override
    public String getDescription() {
        return null;
    }

    /**
     * return the handler of Pirates
     * */
    @Override
    public CardHandler getHandler() {
        return new PiratesHandler(this);
    }

    /**
     * return the attack value of this card
     * */
    public int getAttackValue() {
        return attackValue;
    }

    /**
     * return the list of cannonFires to be resolved
     * */
    public ArrayList<CannonFire> getCannonFires() {
        return attacks;
    }

    /**
     * return the number of cosmicCredits
     * */
    public int getCosmicCredits() {
        return cosmicCredits;
    }
}
