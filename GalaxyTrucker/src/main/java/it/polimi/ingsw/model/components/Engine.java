package it.polimi.ingsw.model.components;

import it.polimi.ingsw.enums.ConnectionType;
import it.polimi.ingsw.visitors.ComponentVisitor;

public class Engine extends Component {

    private final int baseSpeed;
    private final int batteryConsumption;

    /**
     * Constructor of the class Cannon.
     * @param baseSpeed power without consuming battery
     * @param connections connections of all directions
     * @param batteryConsumption battery consumed when activated
     */
    public Engine(String name, int baseSpeed, ConnectionType[] connections, int batteryConsumption) {
        super(name, "", connections);
        this.baseSpeed = baseSpeed;
        this.batteryConsumption = batteryConsumption;
        if(this.baseSpeed > 0){
            super.setDescription("It's a single engine");
        }else{
            super.setDescription("It's a double engine");
        }
    }

    public int getBaseSpeed() {
        return baseSpeed;
    }


    public boolean isDoubleEngine() {
        return false;
    }

    public int getBatteryConsumption() {
        return batteryConsumption;
    }

    public boolean isEngine() {
        return true;
    }

    @Override
    public void accept(ComponentVisitor visitor) {
        visitor.visit(this);
    }
}
