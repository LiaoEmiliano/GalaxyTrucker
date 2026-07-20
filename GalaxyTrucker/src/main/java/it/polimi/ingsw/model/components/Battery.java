package it.polimi.ingsw.model.components;

import it.polimi.ingsw.enums.ConnectionType;
import it.polimi.ingsw.visitors.ComponentVisitor;

public class Battery extends Component {

    private int remainingBatteryAmount;

    /**
     * Constructor of the class Battery, no need to have a MaxBattery field as we don't have
     * any possibilities to increment the remaining battery amount.
     * @param remainingBatteryAmount max and beginning battery amount
     * @param connections its connections
     */
    public Battery(int remainingBatteryAmount, ConnectionType [] connections) {
        super("Battery","",connections);
        this.remainingBatteryAmount = remainingBatteryAmount;
    }

    // Testing stuff
    public Battery() {
        super("Battery","");
        this.remainingBatteryAmount = 2;
    }

    public int getRemainingBatteryAmount() {
        return this.remainingBatteryAmount;
    }

    public boolean consumeBattery(int batteryConsumption) {
        if(remainingBatteryAmount >= batteryConsumption){
            this.remainingBatteryAmount -= batteryConsumption;
            return true;
        }else
            return false;
    }

    public void setRemainingBatteryAmount(int remainingBatteryAmount) {
        this.remainingBatteryAmount = remainingBatteryAmount;
    }

    public boolean isBattery(){
        return true;
    }

    @Override
    public void accept(ComponentVisitor visitor) {
        visitor.visit(this);
    }
}
