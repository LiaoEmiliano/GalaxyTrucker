package it.polimi.ingsw.model.components;

import it.polimi.ingsw.enums.AlienType;
import it.polimi.ingsw.enums.ConnectionType;
import it.polimi.ingsw.visitors.ComponentVisitor;

import java.util.ArrayList;

/**
 * The starting cabin of the player, it's different to a general cabin as it
 * can't contain any aliens.
 */
public class StartingCabin extends Cabin {

    private String color;
    private static int index = 0;

    /** Path of the starting cabins, will be set automatically. */
    private static ArrayList<String> FRONT_PATH = new ArrayList<>() {
        {
            add("/components/GT-new_tiles_16_for web33.jpg");
            add("/components/GT-new_tiles_16_for web34.jpg");
            add("/components/GT-new_tiles_16_for web52.jpg");
            add("/components/GT-new_tiles_16_for web61.jpg");
        }
    };

    /**
     * Constructor of the class StartingCabin, the front path is set here, as it is not
     * loaded in the component pool, therefore, it's not contained in the json file.&nbsp
     * The numAstronauts is set to 2 as default, because it can contain astronauts only.
     * @param connections connections of all directions
     */
    public StartingCabin(ConnectionType[] connections) {
        super("StartingCabin", "", connections);
        super.setFrontPath(FRONT_PATH.get(index));
        index++;
        if(index == FRONT_PATH.size()) {
            index = 0;
        }
        super.setBackPath("/components/GT-new_tiles_16_for web157.jpg");
        super.setAlienPresence(AlienType.None);
        super.updateAlienPermit(AlienType.Power, false);
        super.updateAlienPermit(AlienType.Speed, false);
        super.setLaunched(true);
        super.setRemovable(false);;
        setColor();
        super.setAstronauts(2);  // 使用父类方法设置宇航员数量
        super.setRow(2);
        super.setCol(3);
    }
    /**
     * Gives the relative color to the starting cabin based on the image path.
     */
    private void setColor(){
        switch (super.getFrontPath()) {
            case "/components/GT-new_tiles_16_for web33.jpg":
                this.color = "Blue";
                break;

            case "/components/GT-new_tiles_16_for web34.jpg":
                this.color = "Green";
                break;

            case "/components/GT-new_tiles_16_for web52.jpg":
                this.color = "Red";
                break;

            case "/components/GT-new_tiles_16_for web61.jpg":
                this.color = "Yellow";
        }
    }

    public boolean isStartingCabin() {
        return true;
    }

    public String getStartingCabinColor() {
        return color;
    }

    @Override
    public void accept(ComponentVisitor visitor) {
        visitor.visit(this);
    }

    /**
     * Update alien presence based on alien permit,
     * or you can call it "check whether the alien in it has gone".&nbsp\n
     * The returned type is useful for the shipboard to remove alienPresence in the shipboard tag.
     * @return the type of alien that is dead
     */
    @Override
    public AlienType updateAlienPresence() {
        return AlienType.None;
    }

    /**
     * @return living permits of the two types of alien
     */
    @Override
    public Boolean[] getAlienPermits() {
        return new Boolean[]{false,false};
    }

    public AlienType getAlienType() {
        return AlienType.None;
    }

    /**
     * Sets the type of alien living in this cabin.
     * @param type type of alien
     */
    @Override
    public void setAlienPresence(AlienType type) {
        super.setAlienPresence(AlienType.None);
    }

    @Override
    public boolean isAlienPresent(){
        return false;
    }

    @Override
    public void updateAlienPermit(AlienType type, boolean permit) {
        super.updateAlienPermit(type, false);
    }

    public static void renewPath(){
        StartingCabin.FRONT_PATH = new ArrayList<>() {
            {
                add("/components/GT-new_tiles_16_for web33.jpg");
                add("/components/GT-new_tiles_16_for web34.jpg");
                add("/components/GT-new_tiles_16_for web52.jpg");
                add("/components/GT-new_tiles_16_for web61.jpg");
            }
        };
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }
}
