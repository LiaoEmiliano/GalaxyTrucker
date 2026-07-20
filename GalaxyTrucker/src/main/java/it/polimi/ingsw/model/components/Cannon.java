package it.polimi.ingsw.model.components;

import it.polimi.ingsw.enums.ConnectionType;
import it.polimi.ingsw.visitors.ComponentVisitor;

public class Cannon extends Component {

    private final double basePower;
    private final int batteryConsumption;

    /**
     * Constructor of the class Cannon.
     * @param basePower power without consuming battery
     * @param connections connections of all directions
     * @param batteryConsumption battery consumed when activated
     */
    public Cannon(String name, double basePower, ConnectionType [] connections, int batteryConsumption) {
        super(name, "", connections);
        this.basePower = basePower;
        this.batteryConsumption = batteryConsumption;
        if(this.basePower > 0){
            super.setDescription("It's a single cannon");
        }else{
            super.setDescription("It's a double cannon");
        }
    }

    public double getBasePower() {
        return basePower;
    }

    public int getBatteryConsumption() {
        return batteryConsumption;
    }

    public boolean isCannon() {
        return true;
    }

    public boolean isDoubleCannon() {
        return false;
    }

    @Override
    public void accept(ComponentVisitor visitor) {
        visitor.visit(this);
    }
}
