package it.polimi.ingsw.enums;

import java.io.Serial;
import java.io.Serializable;

public enum GoodColour implements Serializable {
    Red(4),
    Yellow(3),
    Green(2),
    Blue(1),
    None(0);

    @Serial
    private static final long serialVersionUID = 1L;
    public final int value;

    GoodColour(int value) {
        this.value = value;
    }

    public static GoodColour fromValue(int value) {
        for (GoodColour goodColour : GoodColour.values()) {
            if (goodColour.value == value) {
                return goodColour;
            }
        }
        throw new IllegalArgumentException("No enum constant with value: " + value);
    }

    public String toString() {
        return this.name() + " value:" + this.value;
    }
}
