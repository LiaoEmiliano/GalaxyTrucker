package it.polimi.ingsw.model.components;

import it.polimi.ingsw.enums.ConnectionType;
import it.polimi.ingsw.visitors.ComponentVisitor;

/**
 * A simple shield component class which contains only the battery amount consumed
 * when activated.
 */
public class Shield extends Component {

    /** Battery consumed when activated. */
    public static final int batteryConsumption = 1;

    /**
     * Constructor of the class Shield, it doesn't have any particular fields.
     * @param connections connections of all directions
     */
    public Shield(ConnectionType [] connections) {
        super("Shield","",connections);
    }

    public boolean isShield() {
        return true;
    }

    @Override
    public void accept(ComponentVisitor visitor) {
        visitor.visit(this);
    }
}
