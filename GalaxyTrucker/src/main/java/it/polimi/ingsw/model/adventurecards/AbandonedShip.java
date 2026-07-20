package it.polimi.ingsw.model.adventurecards;

import it.polimi.ingsw.controller.adventureCardsControllers.AbandonedShipHandler;
import it.polimi.ingsw.controller.adventureCardsControllers.CardHandler;

import java.io.Serial;

/**
 *  AbandonedShip, ask all players one by one until a player accept this card or
 *  all players reject it.
 *  The player who accept this card will receive some cosmic credits, loosing astronauts from his ship
 * */
public class AbandonedShip extends AdventureCard {

    @Serial
    private static final long serialVersionUID = 1L;
    private final int lostMembers;
    private final int cosmicCredits;

    /**
     * Constructor of the class AbandonedShip
     * */
    public AbandonedShip(int flyDays, int level, int lostMembers, int cosmicCredits, String frontPath, String backPath) {
        super("AbandonedShip", level, flyDays, frontPath, backPath);
        this.lostMembers = lostMembers;
        this.cosmicCredits = cosmicCredits;
        super.setDescription("You find an abandoned ship! \n" +
                "If you explore it you will gain "+this.cosmicCredits+" but you will lose "+this.lostMembers+" members!\n" +
                "Need "+this.getFlyDays()+" to explore.");
        super.setInputRequest("""
                Do you want to accept the effect? Choose one of the following options:
                [0] Reject
                [1] Accept""");

    }

    /**
     * return the handler of AbandonedShip
     * */
    @Override
    public CardHandler getHandler() {
        return new AbandonedShipHandler(this);
    }

    /**
     * returns the number of astronauts to lose
     * */
    public int getLostMembers(){
        return lostMembers;
    }

    /**
     * returns the number of cosmicCredit
     */
    public int getCosmicCredits(){
        return cosmicCredits;
    }
}
