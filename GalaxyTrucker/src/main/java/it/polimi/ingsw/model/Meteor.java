package it.polimi.ingsw.model;

import it.polimi.ingsw.model.components.Component;
import it.polimi.ingsw.enums.ConnectionType;
import it.polimi.ingsw.enums.Orientation;

import java.io.Serial;
import java.io.Serializable;
import java.util.Random;

/**
 * Meteor contains the size, fromWhere and coordinates of a single meteor
 */
public class Meteor implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    private int row;
    private int col;
    private int size;
    public static int COL_OFFSET = 4;
    public static int ROW_OFFSET = 5;
    private Orientation fromWhere;
    private String result;

    public Meteor(int size, Orientation orientation) {
        this.size = size;
        this.fromWhere = orientation;
        this.result = "";
        initCoordinate();
    }

    /**
     * Initialize coordinates based on fromWhere
     */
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

    public int getCol() {
        return col;
    }

    public void setCol(int col) {
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public Orientation getFromWhere() {
        return fromWhere;
    }

    public boolean isBig() {
        return size == 2;
    }

    public void resetResult() {
        this.result = "";
    }

    public String getResult(){
        return result;
    }

    /**
     * Resolve the effect for a single meteor
     */
    public void resolve(Player player, int answer) {
        if (this.isBig()) {
            resolveBigMeteor(player, answer);
        }
        else{
            resolveSmallMeteor(player, answer);
        }
    }

    public boolean checkMiss() {
        switch (fromWhere) {
            case North,South ->{
                if(col<4 || col>10){
                    return true;
                }
            }
            case East,West ->{
                if(row<5 || row>9){
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Resolve the effect for a small meteor
     * Target component is protected if a shield is activated or the targetConnection is none
     */
    private void resolveSmallMeteor(Player player, int answer) {
        if(answer == 1){
            boolean checkBattery = player.getShipboard().enoughBatteries(1);
            if(checkBattery){
                player.getShipboard().consumeBattery(1);
                this.result = "Shield on! You have protected you ship from the meteor!";
                return;
            }
            this.result = "You don't have enough batteries!\n";
            Component target = getTargetComponent(player.getShipboard());
            if(!target.isEmpty()){
                onTargetFound(player, target);
            }
            else{
                this.result = "The meteor missed your ship!";
            }
        }
        else{
            Component target = getTargetComponent(player.getShipboard());
            if(!target.isEmpty()){
                if(target.getConnectionType(fromWhere).value == ConnectionType.None.value){
                    this.result = "The meteor rebounds on the component, nothing happened!\n";
                }
                else{
                    onTargetFound(player, target);}
            }else{
                this.result = "The meteor missed your ship!";
            }
        }
    }

    /**
     * Resolve the effect for a big meteor
     * Target component is protected a cannon can shoot on the meteor
     */
    private void resolveBigMeteor(Player player, int answer) {
        if(answer == 1){
            boolean checkBattery = player.getShipboard().enoughBatteries(1);
            if(checkBattery){
                player.getShipboard().consumeBattery(1);
                this.result = "Cannon shoot! You have protected you ship, the meteor has been destroyed!";
                return;
            }
            this.result = "You don't have enough batteries!\n";
            Component target = getTargetComponent(player.getShipboard());
            if(!target.isEmpty()){
                onTargetFound(player, target);
            }
        } else {
            this.result = "You don't have a cannon on the meteor target lane!\n";
            Component target = getTargetComponent(player.getShipboard());
            if(!target.isEmpty()){
                onTargetFound(player, target);
            }
        }
    }

    public void onTargetFound(Player player, Component target) {
        player.setCosmicCredits(player.getCosmicCredits() - 1);
        player.getShipboard().loseComponent(target.getRow(), target.getCol());
        this.result += "You've lost the component ["+target.getName()+"] in coordinate["+target.getRow()+","+target.getCol()+"]";

    }

    public void resolve(Player player) {
        this.result = "Cannon shoot! You have protected you ship, the meteor has been destroyed!";
    }

    /**
     * returns the target component
     * TargetComponent is the first non empty component con the cannonFire's way
     * */
    private Component getTargetComponent(Shipboard shipboard) {
        Component target = null;
        switch(fromWhere) {
            case North,South ->{
                target = shipboard.getAffectedComponent(this.col - COL_OFFSET, this.fromWhere);
            }
            case East,West ->{
                target = shipboard.getAffectedComponent(this.row - ROW_OFFSET,this.fromWhere);
            }
        }
        return target;
    }

    public String toString() {
        String s = "" + this.size + this.getFromWhere();
        return s;
    }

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
