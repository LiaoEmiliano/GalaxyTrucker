package it.polimi.ingsw.model.adventurecards;

import it.polimi.ingsw.controller.adventureCardsControllers.CardHandler;
import it.polimi.ingsw.controller.adventureCardsControllers.StardustHandler;

import java.io.Serial;

public class Stardust extends AdventureCard {

    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * Constructor of StarDust
     * */
    public Stardust(int level, int flyDays, String frontPath, String backPath) {
        super("Stardust", level, flyDays, frontPath, backPath);
    }

    @Override
    public String getDescription() {
        return null;
    }

    /**
     * return the handler of StarDust
     * */
    @Override
    public CardHandler getHandler() {
        return new StardustHandler(this);
    }
}
