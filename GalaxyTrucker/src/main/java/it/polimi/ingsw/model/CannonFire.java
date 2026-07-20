package it.polimi.ingsw.model;

import it.polimi.ingsw.model.components.Component;
import it.polimi.ingsw.model.components.Shield;
import it.polimi.ingsw.enums.Orientation;

import java.io.Serial;
import java.io.Serializable;
import java.util.Random;
/**
 * CannonFire contains the size, orientation and coordinates of a single CannonFire
 * */
public class CannonFire implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    private int row;
    private int col;
    private int isBig;
    public static int ROW_OFFSET = 5;
    public static int COL_OFFSET = 4;
    private Orientation fromWhere;
    private String result = "";

    public CannonFire(int damage, Orientation fromWhere) {
        this.isBig = damage;
        this.fromWhere = fromWhere;
        initCoordinate();
    }

    /**
     * Set random coordinate based on the orientation
     * */
    private void initCoordinate() {
        Random rand = new Random();
        int min = 2;
        int max = 12;
        switch (fromWhere) {
            case North, South -> {
                this.row = -1;
                this.col = min + rand.nextInt(max - min + 1);
            }
            case East, West -> {
                this.row = min + rand.nextInt(max - min + 1);
                this.col = -1;
            }
        }
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public boolean isHeavy() {
        return isBig == 1;
    }

    public Orientation getFromWhere() {
        return fromWhere;
    }

    /**
     * Resolve the effect for a single no heavy CannonFire.
     * The player will protect targetComponent activating a shield
     * The player will lose targetComponent if not protected
     * */
    public void resolve(Player player, int shield){
        if(shield == 1){
            player.getShipboard().consumeBattery(Shield.batteryConsumption);
            this.result = "You spent [" + Shield.batteryConsumption + "] battery."
                    + "You've defended your ship from the attack!";
        }
        else {
            Component target = getTargetComponent(player.getShipboard());
            if (!target.isEmpty()) {
                player.setCosmicCredits(player.getCosmicCredits() - 1);
                player.getShipboard().loseComponent(target.getRow(), target.getCol());
                this.result = "You've lost the component [" + target.getName() + "] in coordinates [" + target.getRow() + "," + target.getCol() + "]";
            } else {
                this.result = "The enemy has missed the attack!";
            }

        }
    }
    /**
     * Resolve the effect for a single heavy CannonFire.
     * The player will lose the targetComponent.
     * */
    public void resolve(Player player){
        Component target = getTargetComponent(player.getShipboard());
        if (!target.isEmpty()) {
            player.setCosmicCredits(player.getCosmicCredits() - 1);
            player.getShipboard().loseComponent(target.getRow(), target.getCol());
            this.result = "You've lost the component [" + target.getName() + "] in coordinate [" + target.getRow() + "," + target.getCol() + "]";

        } else {
            this.result = "The enemy has missed the attack!";
        }

    }

    public String getResult() {
        return result;
    }

    /**
     * returns the target component
     * TargetComponent is the first not empty component con the cannonFire's way
     * */
    private Component getTargetComponent(Shipboard shipboard){
        Component target = null;
        switch (fromWhere) {
            case North, South -> {
                target = shipboard.getAffectedComponent(this.col - COL_OFFSET, this.fromWhere);
            }
            case East, West -> {
                target = shipboard.getAffectedComponent(this.row - ROW_OFFSET, this.fromWhere);
            }
        }
        return target;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public void setCol(int col) {
        this.col = col;
    }

   /**
    * Check if the cannon fire miss player's shipBoard*/
    public boolean isMissed() {
        switch (fromWhere) {
            case North,South ->{
                int realCol = this.col - COL_OFFSET;
                return realCol < 0 || realCol > 6;
            }
            case East,West ->{
                int realRow = this.row - ROW_OFFSET;
                return realRow < 0 || realRow > 4;
            }
        }
        return false;
    }
}
