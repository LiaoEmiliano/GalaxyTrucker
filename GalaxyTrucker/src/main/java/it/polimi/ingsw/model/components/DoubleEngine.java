package it.polimi.ingsw.model.components;

import it.polimi.ingsw.enums.ConnectionType;
import it.polimi.ingsw.visitors.ComponentVisitor;

public class DoubleEngine extends Engine {

    /** Indicates the speed when it's activated by using a battery. */
    public static final int DOUBLE_SPEED = 2;

    /**
     * Constructor of the class DoubleEngine, it doesn't have any differences from
     * the class Engine.
     */
    public DoubleEngine(int baseSpeed, ConnectionType[] connections, int batteryConsumption) {
        super("DoubleEngine", baseSpeed, connections, batteryConsumption);
    }

    @Override
    public boolean isDoubleEngine() {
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
