package it.polimi.ingsw.visitors;

import it.polimi.ingsw.model.components.*;
import it.polimi.ingsw.enums.Orientation;

/**
 * A visitor that traverses all components on a shipboard once to calculate
 * a comprehensive set of statistics (e.g., speed, power, crew, etc.).
 * This avoids multiple traversals and centralizes statistics-gathering logic.
 */
public class ShipStatsVisitor implements ComponentVisitor {

    private int baseSpeed = 0;
    private double[] basePower = {0, 0, 0, 0};
    private double[] maxPower = {0, 0, 0, 0};
    private int totalAstronauts = 0;
    private int remainingBatteryAmount = 0;
    private int numDoubleEngines = 0;
    private int[] numDoubleCannons = {0,0,0,0};
    private int availableRedGoodSpace = 0;
    private int availableOtherGoodSpace = 0;
    private int shieldCount = 0;
    private int maxSpeed = 0;
    private int numComponents = 0;

    // Getters for calculated statistics
    public int getBaseSpeed() {
        return baseSpeed;
    }

    public double getBasePower() {
        double totalBasePower = 0;
        for(int i=0; i<4; i++){
            totalBasePower += this.basePower[i];
        }
        return totalBasePower;
    }

    public double getBasePowerByOrientation(Orientation orientation) {
        return basePower[orientation.value];
    }

    public int getTotalAstronauts() {
        return totalAstronauts;
    }

    public int getRemainingBatteryAmount() {
        return remainingBatteryAmount;
    }

    public int getNumDoubleEngines() {
        return numDoubleEngines;
    }

    public int getNumDoubleCannons() {
        int numDoubleCannons = 0;
        for(int i=0; i<4; i++){
            numDoubleCannons += this.numDoubleCannons[i];
        }
        return numDoubleCannons;
    }

    public int getNumDoubleCannonsByOrientation(Orientation orientation) {
        return numDoubleCannons[orientation.value];
    }

    public double getActivatedPowerByOrientation(Orientation orientation, int toActivate) {
        return basePower[orientation.value]
                + toActivate * DoubleCannon.DOUBLE_FIRE * orientation.powerFactor;
    }

    public double getActivatedPower(int toActivate) {
        double activatedPower = getBasePower();
        for(Orientation orientation : Orientation.values()) {
            if(numDoubleCannons[orientation.value] >= toActivate){
                activatedPower += toActivate * DoubleCannon.DOUBLE_FIRE * orientation.powerFactor;
                break;
            }else{
                activatedPower += numDoubleCannons[orientation.value] * DoubleCannon.DOUBLE_FIRE * orientation.powerFactor;
                toActivate -= numDoubleCannons[orientation.value];
            }
        }
        return activatedPower;
    }

    public int getActivatedSpeed(int toActivate) {
        return baseSpeed + toActivate * DoubleEngine.DOUBLE_SPEED;
    }


    public int getAvailableRedGoodSpace() {
        return availableRedGoodSpace;
    }

    public int getAvailableOtherGoodSpace() {
        return availableOtherGoodSpace;
    }

    public int getAvailableAllGoodSpace() {
        return availableRedGoodSpace + availableOtherGoodSpace;
    }

    public int getShieldCount() {
        return shieldCount;
    }

    public int getNumComponents() {
        return numComponents;
    }

    public int getMaxSpeed() {
        return maxSpeed;
    }

    public double getMaxPowerByOrientation(Orientation orientation) {
        return maxPower[orientation.value];
    }

    public double getMaxPower() {
        double totalMaxPower = 0;
        for(int i=0; i<4; i++){
            totalMaxPower += maxPower[i];
        }
        return totalMaxPower;
    }


    @Override
    public void visit(Cannon cannon) {
        this.numComponents++;
        Orientation orientation = cannon.getOrientation();
        basePower[cannon.getOrientation().value] += cannon.getBasePower() * orientation.powerFactor;
        maxPower[cannon.getOrientation().value] += cannon.getBasePower() * orientation.powerFactor;
    }

    @Override
    public void visit(DoubleCannon doubleCannon) {
        this.numComponents++;
        Orientation orientation = doubleCannon.getOrientation();
        numDoubleCannons[doubleCannon.getOrientation().value]++;
        maxPower[doubleCannon.getOrientation().value] += DoubleCannon.DOUBLE_FIRE * orientation.powerFactor;
    }

    @Override
    public void visit(Engine engine) {
        this.numComponents++;
        baseSpeed += engine.getBaseSpeed();
        maxSpeed += engine.getBaseSpeed();
    }

    @Override
    public void visit(DoubleEngine doubleEngine) {
        this.numComponents++;
        numDoubleEngines++;
        maxSpeed += DoubleEngine.DOUBLE_SPEED;
    }

    @Override
    public void visit(Cabin cabin) {
        this.numComponents++;
        totalAstronauts += cabin.getNumAstronauts();
        if(cabin.isAlienPresent()){
            totalAstronauts++;
        }
    }

    @Override
    public void visit(StartingCabin startingCabin) {
        this.numComponents++;
        totalAstronauts += startingCabin.getNumAstronauts();
    }

    @Override
    public void visit(Storage storage) {
        this.numComponents++;
        if (storage.isRed()) {
            availableRedGoodSpace += storage.getAvailableSpace();
        } else {
            availableOtherGoodSpace += storage.getAvailableSpace();
        }
    }

    @Override
    public void visit(Battery battery) {
        this.numComponents++;
        remainingBatteryAmount += battery.getRemainingBatteryAmount();
    }

    @Override
    public void visit(Shield shield) {
        this.numComponents++;
        shieldCount++;
    }

    @Override
    public void visit(LifeSuppSys lifeSuppSys) {
        this.numComponents++;
    }

    @Override
    public void visit(Tube tube) {
        this.numComponents++;
    }

    @Override
    public void visit(Empty empty) {
    }

    @Override
    public void visit(UndefinedSpace undefinedSpace) {
    }
} 