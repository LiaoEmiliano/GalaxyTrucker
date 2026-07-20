package it.polimi.ingsw.model.adventurecards;

import it.polimi.ingsw.controller.adventureCardsControllers.CardHandler;
import it.polimi.ingsw.controller.adventureCardsControllers.OpenSpaceHandler;

import java.io.Serial;

/**
 *  OpenSpace, each player gains a number of flyDays equal to the speed they declare.
 * */
public class OpenSpace extends AdventureCard {
    @Serial
    private static final long serialVersionUID = 1L;

    public OpenSpace(int level, String frontPath, String backPath) {
        super("OpenSpace", level, 0, frontPath, backPath);
        super.setDescription("Start your engines ando fly forward!\n" +
                "If your speed is [0] you must leave the flight");
    }
    /**
     * return the handler of OpenSpace
     * */
    @Override
    public CardHandler getHandler() {
        return new OpenSpaceHandler(this);
    }
}
