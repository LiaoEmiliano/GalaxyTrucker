package it.polimi.ingsw.model.adventurecards;

import it.polimi.ingsw.model.Good;
import it.polimi.ingsw.controller.adventureCardsControllers.CardHandler;
import it.polimi.ingsw.controller.adventureCardsControllers.PlanetsHandler;

import java.io.Serial;
import java.util.ArrayList;


/**
 * Planets, players can choose to land on planets, gaining goods but losing flyDays
 * */
public class Planets extends AdventureCard {

    @Serial
    private static final long serialVersionUID = 1L;
    private final ArrayList<Good>[] goods;

    /**
     * Constructor of Planets
     * */
    public Planets(int level, int flyDays, ArrayList<Good>[] goods, String frontPath, String backPath) {
        super("Planets", level, flyDays, frontPath, backPath);
        this.goods = goods;
    }

    @Override
    public String getDescription() {
        return null;
    }

    /**
     * return the handler of Planets
     * */
    @Override
    public CardHandler getHandler() {
        return new PlanetsHandler(this);
    }

    /**
     * return the list of planets
     * */
    public ArrayList<Good>[] getGoods() {
        return goods;
    }
}
