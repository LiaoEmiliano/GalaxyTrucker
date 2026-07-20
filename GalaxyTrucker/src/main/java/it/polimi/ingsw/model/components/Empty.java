package it.polimi.ingsw.model.components;

import it.polimi.ingsw.enums.ConnectionType;
import it.polimi.ingsw.visitors.ComponentVisitor;

/**
 * An empty component, which replaces the "NULL" behavior when a grid of the shipboard
 * doesn't contain any components.
 */
public class Empty extends Component {

    /**
     * It doesnt have any connectors!
     */
    private static final ConnectionType[] connections = {ConnectionType.None, ConnectionType.None, ConnectionType.None, ConnectionType.None};

    public Empty() {
        super("Empty","",connections);
    }

    @Override
    public boolean isEmpty() {
        return true;
    }

    @Override
    public void accept(ComponentVisitor visitor) {
        visitor.visit(this);
    }
}
