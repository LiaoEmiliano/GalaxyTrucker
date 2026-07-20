package it.polimi.ingsw.model.components;

import it.polimi.ingsw.model.Good;
import it.polimi.ingsw.enums.ConnectionType;
import it.polimi.ingsw.enums.GoodColour;
import it.polimi.ingsw.visitors.ComponentVisitor;

import java.util.ArrayList;
import java.util.Comparator;

/**
 * The storage component which contains the goods got during the travel.
 */
public class Storage extends Component {

    /**
     * Color of the storage, only red storage can store a red good.
     */
    private final GoodColour color;

    /**
     * How many available space it still has got.
     */
    private int availableSpace;

    /**
     * Which goods are contained in this storage.
     */
    private ArrayList<Good> contents;

    /**
     * Constructor of the class Storage.
     *
     * @param color          color of the storage
     * @param availableSpace remaining available space
     * @param connections    connections of all directions
     */
    public Storage(GoodColour color, int availableSpace, ConnectionType[] connections) {
        super("Storage", "", connections);
        this.color = color;
        this.availableSpace = availableSpace;
        this.contents = new ArrayList<>();
    }

    public boolean isRed() {
        return this.color == GoodColour.Red;
    }

    public GoodColour getColor() {
        return this.color;
    }

    public int getAvailableSpace() {
        return this.availableSpace;
    }

    public boolean enoughSpace(int amount) {
        return this.availableSpace >= amount;
    }

    /**
     * Adds the given good to the contents list of the storage.
     * @param good given good
     */
    public void addGood(Good good) {
        this.contents.add(good);
        this.availableSpace--;
        this.contents.sort(Comparator.comparingInt(Good::getValue));
    }

    /**
     * Removes a good from the storage, it selects automatically a not-red good if possible.
     */
    public void removeGood() {
        this.contents.sort(Comparator.comparingInt(Good::getValue));
        contents.removeFirst();
        availableSpace++;
    }

    public boolean isFull() {
        return this.availableSpace == 0;
    }

    public boolean isStorage() {
        return true;
    }

    public ArrayList<Good> getContents() {
        return this.contents;
    }

    public GoodColour removeFirstGood(){
        if(!this.contents.isEmpty()){
            this.availableSpace++;
            return this.contents.removeFirst().getColour();
        }
        return GoodColour.None;
    }

    @Override
    public void accept(ComponentVisitor visitor) {
        visitor.visit(this);
    }

    public void loseGood(GoodColour goodColour) {
        for(int i = 0; i < this.contents.size(); i++){
            if(this.contents.get(i).getColour().equals(goodColour)){
                this.contents.remove(i);
                this.availableSpace++;
                this.contents.sort(Comparator.comparingInt(Good::getValue));
                return;
            }
        }
    }

    public void removeAllGoods() {
        this.availableSpace += this.contents.size();
        this.contents = new ArrayList<>();
    }

    public void setContents(ArrayList<Good> goods) {
        this.contents = goods;
        this.availableSpace -= this.contents.size();
    }
}
