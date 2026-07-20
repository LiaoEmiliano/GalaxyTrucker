package it.polimi.ingsw.enums;

import java.io.Serial;
import java.io.Serializable;

public enum Orientation implements Serializable {
    North(0, 1, -1, 0),
    East(1, 0.5, 0, 1),
    South(2, 0.5, 1, 0),
    West(3, 0.5, 0, -1);

    @Serial
    private static final long serialVersionUID = 1L;
    public final int value;
    public final int rowOffset;
    public final int colOffset;
    public final double powerFactor;

    Orientation(int value, double powerFactor, int rowOffset, int colOffset) {
        this.value = value;
        this.powerFactor = powerFactor;
        this.rowOffset = rowOffset;
        this.colOffset = colOffset;
    }

    public Orientation getMirrorOrientation() {
        return switch (this) {
            case North -> Orientation.South;
            case East -> Orientation.West;
            case South -> Orientation.North;
            case West -> Orientation.East;
        };
    }

    public Orientation nextOrientation() {
        return switch (this) {
            case North -> Orientation.East;
            case East -> Orientation.South;
            case South -> Orientation.West;
            case West -> Orientation.North;
        };
    }


    public static Orientation fromValue(int value) {
        for (Orientation orientation : Orientation.values()) {
            if (orientation.value == value) {
                return orientation;
            }
        }
        throw new IllegalArgumentException("No enum constant with value: " + value);
    }
}
