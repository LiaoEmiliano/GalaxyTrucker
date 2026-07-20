package it.polimi.ingsw.model.components;

import it.polimi.ingsw.enums.ConnectionType;
import it.polimi.ingsw.visitors.ComponentVisitor;

/**
 * The UndefinedSpace class doesn't exist in the real game, but it defines the grid which
 * doesn't contain any component and is not possible to launch a component in it
 */
public class UndefinedSpace extends Component{

    public UndefinedSpace() {
        super("N.A.", "", new ConnectionType[] {ConnectionType.None, ConnectionType.None, ConnectionType.None, ConnectionType.None});
    }

    @Override
    public boolean isUndefinedSpace() {
        return true;
    }

    @Override
    public void accept(ComponentVisitor visitor) {
        visitor.visit(this);
    }
}
