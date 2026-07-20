package it.polimi.ingsw.model.components;

import it.polimi.ingsw.enums.AlienType;
import it.polimi.ingsw.enums.ConnectionType;
import it.polimi.ingsw.visitors.ComponentVisitor;

/**
 * It's the place where we store astronauts and aliens.
 */
public class Cabin extends Component {

    private int numAstronaut;

    /** Which type of alien is living in this cabin. */
    private AlienType alienPresence;

    /** If a given type of alien can live in this cabin. */
    private Boolean[] alienPermits;

    /**
     * Constructor of the class cabin, as default, the number of astronauts living in the cabin is 0,
     * just in case there's no alien at the beginning of the travel in it (for any reasons), it will
     * be set to 2.
     * @param connections connection types of all directions
     */
    public Cabin(ConnectionType[] connections) {
        super("Cabin", "", connections);
        this.alienPresence = AlienType.None;
        this.alienPermits = new Boolean[]{false, false};
        this.numAstronaut = 0;
    }

    public Cabin(String name, String description, ConnectionType[] connections) {
        super(name, description, connections);
        this.alienPermits = new Boolean[]{false, false};
    }

    /**
     * Update whether a given type of alien can live in this cabin or not.
     * @param type type of alien
     * @param permit can live in it or not
     */
    public void updateAlienPermit(AlienType type, boolean permit) {
        this.alienPermits[type.value] = permit;
    }

    /**
     * Update alien presence based on alien permit,
     * or you can call it "check whether the alien in it has gone".&nbsp\n
     * The returned type is useful for the shipboard to remove alienPresence in the shipboard tag.
     * @return the type of alien that is dead
     */
    public AlienType updateAlienPresence() {
        if (!this.alienPermits[0] && this.alienPresence.equals(AlienType.Power)) {
            alienPresence = AlienType.None;
            return AlienType.Power;
        }
        if (!this.alienPermits[1] && this.alienPresence.equals(AlienType.Speed)) {
            alienPresence = AlienType.None;
            return AlienType.Speed;
        }
        return AlienType.None;
    }

    /**
     * @return living permits of the two types of alien
     */
    public Boolean[] getAlienPermits() {
        return alienPermits;
    }

    /**
     * Sets the type of alien living in this cabin.
     * @param type type of alien
     */
    public void setAlienPresence(AlienType type) {
        this.alienPresence = type;
    }

    /**
     * Used in prepare phase, if there's no alien, then we can put two astronauts in it.
     */
    public void initialize() {
        if(alienPresence.equals(AlienType.None)) {
            this.numAstronaut = 2;
        }
    }

    /** Regular identifier method. */
    public boolean isCabin(){
        return true;
    }

    public AlienType getAlienType() {
        return this.alienPresence;
    }

    public int getNumAstronauts() {
        return numAstronaut;
    }

    /**
     * Since there can be only one alien in a cabin, when the alien type is set to None,
     * it means "there's no alien in this cabin".
     * @return whether the alien is present or not
     */
    public boolean isAlienPresent(){
        return alienPresence != AlienType.None;
    }

    public void setAstronauts(int numAstronaut) {
        this.numAstronaut = numAstronaut;
    }

    public void loseAstronaut(int numAstronaut) {
        this.numAstronaut -= numAstronaut;
    }

    @Override
    public void accept(ComponentVisitor visitor) {
        visitor.visit(this);
    }

    public void setAlienPermits(Boolean[] alienPermits) {
        this.alienPermits = alienPermits;
    }
}