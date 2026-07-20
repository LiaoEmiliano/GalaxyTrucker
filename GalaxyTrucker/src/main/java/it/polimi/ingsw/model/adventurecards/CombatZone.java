package it.polimi.ingsw.model.adventurecards;

import it.polimi.ingsw.model.CannonFire;
import it.polimi.ingsw.controller.adventureCardsControllers.CardHandler;
import it.polimi.ingsw.controller.adventureCardsControllers.CombatZoneHandler;

import java.io.Serial;
import java.util.*;

/**
 * The CombatZone class compares three fields of each player's ShipBoard.
 * For each of these fields, the player with the weakest value receives a penalty.
 * */
public class CombatZone extends AdventureCard {

    @Serial
    private static final long serialVersionUID = 1L;
    private final int lostFlyDays;
    private int lostMembers;
    private final int lostGoods;
    private final ArrayList<CannonFire> attacks;

    private final ArrayList<String> checks;
    private final ArrayList<String> penalties;

    /**
     * Constructor of class CombatZone
     * */
    public CombatZone(int level, int lostFlyDays, int lostMembers, int lostGoods, ArrayList<String> checks,
                      ArrayList<String> penalties, String frontPath, String backPath, ArrayList<CannonFire> attacks) {
        super("CombatZone", level, lostFlyDays, frontPath, backPath);
        this.lostFlyDays = lostFlyDays;
        this.lostMembers = lostMembers;
        this.lostGoods = lostGoods;
        this.attacks = attacks;
        this.checks = checks;
        this.penalties = penalties;
    }

    public int getLostFlyDays() {
        return lostFlyDays;
    }

    /**
     * returns the number of astronauts to lose
     * */
    public int getLostMembers() {
        return lostMembers;
    }

    /**
     * returns the number of goods to lose
     * */
    public int getLostGoods() {
        return lostGoods;
    }

    @Override
    public String getDescription() {
        return null;
    }

    /**
     * returns the cannonFires to be resolved
     * */
    public ArrayList<CannonFire> getAttacks() {
        return attacks;
    }

    /**
     * Returns the list of fields to be compared
     * */
    public ArrayList<String> getChecks() {
        return checks;
    }

    /***
     * return the list of penalties
     */
    public ArrayList<String> getPenalties() {
        return penalties;
    }

    /**
     * return the handler of CombatZone
     * */
    @Override
    public CardHandler getHandler() {
        return new CombatZoneHandler(this);
    }

}
