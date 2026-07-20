package it.polimi.ingsw.model.adventurecards;

import it.polimi.ingsw.model.Meteor;
import it.polimi.ingsw.controller.adventureCardsControllers.CardHandler;
import it.polimi.ingsw.controller.adventureCardsControllers.MeteorSwarmHandler;

import java.io.Serial;
import java.util.*;

/**
 *  MeteorSwarm, all players will be attacked from some meteors
 * */
public class MeteorSwarm extends AdventureCard {

    @Serial
    private static final long serialVersionUID = 1L;
    private final ArrayList<Meteor> meteors;

    public MeteorSwarm(int level, ArrayList<Meteor> meteors, String frontPath, String backPath) {
        super("MeteorSwarm", level, 0, frontPath, backPath);
        this.meteors = meteors;
        System.out.println("card:"+this.hashCode()+"this meteors: "+this.meteors);
    }

    /**
     * returns the list of coming meteors
     * */
    public ArrayList<Meteor> getMeteors() {
        System.out.println("card:"+this.hashCode()+"in get: "+this.meteors);
        return meteors;
    }

    @Override
    public String getDescription() {
        return null;
    }

    /**
     * return the handler of MeteorSwarm
     * */
    @Override
    public CardHandler getHandler() {
        System.out.println("in Card: "+this.getMeteors());
        return new MeteorSwarmHandler(this);
    }
}
