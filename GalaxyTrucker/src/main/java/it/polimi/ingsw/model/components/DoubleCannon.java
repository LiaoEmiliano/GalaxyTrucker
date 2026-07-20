package it.polimi.ingsw.model.components;

import it.polimi.ingsw.enums.ConnectionType;
import it.polimi.ingsw.visitors.ComponentVisitor;

public class DoubleCannon extends Cannon {

    /** Indicates the power when it's activated by using a battery. */
    public static final double DOUBLE_FIRE = 2;

    /**
     * Constructor of the class DoubleCannon, it doesn't have any differences from
     * the class Cannon.
     */
    public DoubleCannon(double basePower, ConnectionType [] connections, int batteryConsumption) {
        super("DoubleCannon", basePower, connections, batteryConsumption);
    }

    public boolean isDoubleCannon() {
        return true;
    }

    @Override
    public int getBatteryConsumption() {
        return super.getBatteryConsumption();
    }

    @Override
    public void accept(ComponentVisitor visitor) {
        visitor.visit(this);
    }
}
