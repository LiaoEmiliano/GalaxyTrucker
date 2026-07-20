package it.polimi.ingsw.model.components;

import it.polimi.ingsw.enums.ConnectionType;
import it.polimi.ingsw.visitors.ComponentVisitor;

/**
 * The tube component has no other functions, it's like an add-on connector,
 * so it doesn't have any extra fields than the Component class.
 */
public class Tube extends Component {

    /**
     * The constructor of the class Tube
     * @param connections connections of all directions
     */
    public Tube(ConnectionType [] connections ) {
        super("Tube","",connections);
    }

    public boolean isTube() {
        return true;
    }

    @Override
    public void accept(ComponentVisitor visitor) {
        visitor.visit(this);
    }
}
