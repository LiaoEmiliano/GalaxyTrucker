package it.polimi.ingsw.enums;

import java.io.Serial;
import java.io.Serializable;

public enum AlienType implements Serializable {
    Power(0, "Pink/POWER"),
    Speed(1, "Brown/SPEED"),
    None(-1, "No alien");

    @Serial
    private static final long serialVersionUID = 1L;
    public final int value;
    public final String color;
    public static final int ALIEN_POWER = 2;
    public static final int ALIEN_SPEED = 2;
    private AlienType(int value,  String color) {
        this.value = value;
        this.color = color;
    }
}
