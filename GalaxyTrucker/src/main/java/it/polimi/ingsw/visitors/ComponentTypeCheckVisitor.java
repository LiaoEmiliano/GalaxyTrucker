package it.polimi.ingsw.visitors;

import it.polimi.ingsw.model.components.*;
import it.polimi.ingsw.enums.AlienType;

/**
 * A visitor that checks if a Component is an exact instance of a specific target class,
 * without matching subclasses. This provides a precise, type-safe way to identify
 * component types without using instanceof or string comparisons.
 */
public class ComponentTypeCheckVisitor implements ComponentVisitor {

    private final Class<? extends Component> targetType;
    private boolean isMatch = false;
    private AlienType alienType;

    /**
     * Constructs a visitor that will check for a specific, exact component type.
     * @param targetType The Class object of the component type to check for (e.g., Cannon.class).
     */
    public ComponentTypeCheckVisitor(Class<? extends Component> targetType) {
        this.targetType = targetType;
    }

    /**
     * Returns true if the visited component was an exact instance of the target type.
     * @return true if an exact match was found, false otherwise.
     */
    public boolean isMatch() {
        return isMatch;
    }

    public AlienType getAlienType() {
        return this.alienType;
    }

    // The 'visit' methods are called via double-dispatch, ensuring the parameter
    // 'cannon' is always of the exact type Cannon. We then check if this is the
    // type we were looking for.

    @Override
    public void visit(Cannon cannon) {
        if (this.targetType == cannon.getClass()) {
            this.isMatch = true;
        }
    }

    @Override
    public void visit(DoubleCannon doubleCannon) {
        if (this.targetType == doubleCannon.getClass()) {
            this.isMatch = true;
        }
    }

    @Override
    public void visit(Engine engine) {
        if (this.targetType == engine.getClass()) {
            this.isMatch = true;
        }
    }

    @Override
    public void visit(DoubleEngine doubleEngine) {
        if (this.targetType == doubleEngine.getClass()) {
            this.isMatch = true;
        }
    }

    @Override
    public void visit(Cabin cabin) {
        if (this.targetType == cabin.getClass()) {
            this.isMatch = true;
        }
    }

    @Override
    public void visit(StartingCabin startingCabin) {
        if (this.targetType == startingCabin.getClass()) {
            this.isMatch = true;
        }
    }

    @Override
    public void visit(Storage storage) {
        if (this.targetType == storage.getClass()) {
            this.isMatch = true;
        }
    }

    @Override
    public void visit(Battery battery) {
        if (this.targetType == battery.getClass()) {
            this.isMatch = true;
        }
    }

    @Override
    public void visit(Shield shield) {
        if (this.targetType == shield.getClass()) {
            this.isMatch = true;
        }
    }

    @Override
    public void visit(LifeSuppSys lifeSuppSys) {
        if (this.targetType == lifeSuppSys.getClass()) {
            this.isMatch = true;
            this.alienType = lifeSuppSys.getAlienType();
        }
    }

    @Override
    public void visit(Tube tube) {
        if (this.targetType == tube.getClass()) {
            this.isMatch = true;
        }
    }

    @Override
    public void visit(Empty empty) {
        if (this.targetType == empty.getClass()) {
            this.isMatch = true;
        }
    }

    @Override
    public void visit(UndefinedSpace undefinedSpace) {
        if (this.targetType == undefinedSpace.getClass()) {
            this.isMatch = true;
        }
    }
}