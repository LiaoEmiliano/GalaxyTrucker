package it.polimi.ingsw.model.adventurecards;

import it.polimi.ingsw.controller.adventureCardsControllers.CardHandler;
import it.polimi.ingsw.controller.adventureCardsControllers.SmugglersHandler;
import it.polimi.ingsw.model.Good;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.model.components.Battery;
import it.polimi.ingsw.model.components.Storage;
import it.polimi.ingsw.enums.GoodColour;

import java.io.Serial;
import java.util.*;

/**
 *  Smugglers, engage in combat against players until they are defeated.
 *  Player who lost will lose goods and/or batteries.
 *  The winner gain new goods
 * */
public class Smugglers extends AdventureCard {

    @Serial
    private static final long serialVersionUID = 1L;
    private final int attackValue;
    private final int lostGoods;
    private final ArrayList<Good> goods;

    /**
     * Constructor of Smugglers
     * */
    public Smugglers(int level, int flyDays, int lostGoods, ArrayList<Good> goods, String frontPath, String backPath, int attackValue) {
        super("Smugglers", level, flyDays, frontPath, backPath);
        this.lostGoods = lostGoods;
        this.goods = goods;
        this.attackValue = attackValue;
    }

    /**
     * Resolve the penalty for the given player
     * @param player the player who should receive penalties
     * */

    public void resolvePenalty(Player player){
        ArrayList<Storage> storages = player.getShipboard().getOtherStorages();
        Map<GoodColour, ArrayList<Storage>> goodsMap = new HashMap<>();
        for(GoodColour goodColour : GoodColour.values()){
            goodsMap.put(goodColour, new ArrayList<>());
        }

        for(Storage s : storages){
            ArrayList<Good> goods = s.getContents();
            for(Good g : goods){
                goodsMap.get(g.getColour()).add(s);
            }
        }
        boolean allEmpty = true;
        int remainingToLose = lostGoods;
        StringBuilder result = new StringBuilder();
        result.append("You lost following goods and batteries:\n");
        while(remainingToLose > 0){
            for(GoodColour goodColour : GoodColour.values()){
                if(!goodsMap.get(goodColour).isEmpty()){
                    Storage s = goodsMap.get(goodColour).removeFirst();
                    s.loseGood(goodColour);
                    allEmpty = false;
                    remainingToLose--;
                    result.append("A [").append(goodColour).append("] good\n");
                    break;
                }
            }
            if(allEmpty){
                break;
            }
        }
        int lost = 0;
        if(remainingToLose <= player.getShipboard().getRemainingBatteryAmount()){
            ArrayList<Battery> batteries = player.getShipboard().getBatteries();
            for(Battery b : batteries){
                if(b.getRemainingBatteryAmount() >= remainingToLose){
                    b.setRemainingBatteryAmount(b.getRemainingBatteryAmount() - remainingToLose);
                    lost += remainingToLose;
                    remainingToLose = 0;
                }else{
                    remainingToLose -= b.getRemainingBatteryAmount();
                    lost += b.getRemainingBatteryAmount();
                    b.setRemainingBatteryAmount(0);
                }
            }
            result.append("[").append(lost).append("] batteries\n");
        }else{
            result.append("[").append(player.getShipboard().getRemainingBatteryAmount()).append("] batteries\n");
            for(Battery b : player.getShipboard().getBatteries()){
                b.setRemainingBatteryAmount(0);
            }
        }

        setCardResult(result.toString());
    }

    @Override
    public String getDescription() {
        return null;
    }

    @Override
    public CardHandler getHandler() {
        return new SmugglersHandler(this);
    }

    public int getAttackValue() {
        return attackValue;
    }

    /**
     * return the list of available goods
     * */
    public ArrayList<Good> getGoods() {
        return goods;
    }
}
