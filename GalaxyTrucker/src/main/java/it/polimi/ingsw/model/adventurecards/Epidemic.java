package it.polimi.ingsw.model.adventurecards;

import it.polimi.ingsw.controller.adventureCardsControllers.CardHandler;
import it.polimi.ingsw.controller.adventureCardsControllers.EpidemicHandler;

import java.io.Serial;

public class Epidemic extends AdventureCard {

    @Serial
    private static final long serialVersionUID = 1L;

    public Epidemic(int level, String frontPath, String backPath) {
        super("Epidemic", level, 0, frontPath, backPath);
    }

    @Override
    public String getDescription() {
        return null;
    }
    /**
     * return the handler of Epidemic
     * */
    @Override
    public CardHandler getHandler() {
        return new EpidemicHandler(this);
    }

}
