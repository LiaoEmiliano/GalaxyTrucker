package it.polimi.ingsw.model;

import it.polimi.ingsw.enums.GoodColour;

import java.io.Serial;
import java.io.Serializable;

/**
 * Good contains the color of a single good
 * */
public class Good implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    private final GoodColour type;

    public Good(GoodColour colour) {
        this.type = colour;
    }

    public int getValue(){
        return type.value;
    }

    public boolean isRed(){
        return this.type.value == GoodColour.Red.value;
    }

    public GoodColour getColour(){
        return this.type;
    }

    public String toString(){
        return "<"+this.type.toString()+">";
    }
}
