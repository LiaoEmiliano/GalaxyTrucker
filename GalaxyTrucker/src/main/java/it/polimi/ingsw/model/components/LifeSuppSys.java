package it.polimi.ingsw.model.components;

import it.polimi.ingsw.enums.AlienType;
import it.polimi.ingsw.enums.ConnectionType;
import it.polimi.ingsw.visitors.ComponentVisitor;

/**
 * Life supporting system for the alien, a lls can only support an alien.
 */
public class LifeSuppSys extends Component {

    /** Type of alien being supported by the system */
    AlienType type;

    /**
     * Constructor of the class LifeSuppSys.
     * @param type type of alien being supported by the system
     * @param connections connections of all directions
     */
    public LifeSuppSys(AlienType type, ConnectionType [] connections) {
        super("LifeSuppSys","",connections);
        this.type = type;
        if(this.type == AlienType.Power){
            super.setDescription("It's pink");
        }else if(this.type == AlienType.Speed){
            super.setDescription("It's brown");
        }
    }

    public AlienType getAlienType(){
        return this.type;
    }

    public boolean isLifeSuppSys() {
        return true;
    }

    @Override
    public void accept(ComponentVisitor visitor) {
        visitor.visit(this);
    }
}
