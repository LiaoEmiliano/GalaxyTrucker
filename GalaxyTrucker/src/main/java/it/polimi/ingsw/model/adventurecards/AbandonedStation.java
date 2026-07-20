package it.polimi.ingsw.model.adventurecards;

import it.polimi.ingsw.controller.adventureCardsControllers.AbandonedStationHandler;
import it.polimi.ingsw.controller.adventureCardsControllers.CardHandler;
import it.polimi.ingsw.model.Good;

import java.io.Serial;
import java.util.ArrayList;

/**
 *  AbandonedStation, ask all players one by one until a player accept this card or
 *  all players reject it.
 *  The player who accept this card will receive some goods, loosing flyDays
 * */
public class AbandonedStation extends AdventureCard {

    @Serial
    private static final long serialVersionUID = 1L;
    private final int lostMembers;
    private final ArrayList<Good> goods;

    /**
     *  Constructor of class AbandonedStation
     * */
    public AbandonedStation(int flyDays, int level, int requiredAstronaut, ArrayList<Good> goods, String frontPath, String backPath) {
        super("AbandonedStation", level, flyDays, frontPath, backPath);
        this.lostMembers = requiredAstronaut;
        this.goods = goods;
        setInputRequest("Do you want to accept the effect?");
    }

    @Override
    public String getDescription() {
        return "If you accept this card, you will get the goods: " + goods.toString() + " but you will lose [" + this.getFlyDays() + "]flyDays";
    }

    /**
     * returns the handler of AbandonedStation
     * */
    @Override
    public CardHandler getHandler() {
        return new AbandonedStationHandler(this);
    }

    /**
     * return the number of astronauts to lose
     * */
    public int getLostMembers() {
        return lostMembers;
    }

    /**
     * return the list of available goods
     * */
    public ArrayList<Good> getGoods() {
        return goods;
    }
}
