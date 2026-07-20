package it.polimi.ingsw.enums;

import java.io.Serial;
import java.io.Serializable;

public enum Action implements Serializable {
    Cancel(-3),
    Return(-2),
    Reserve(-1),
    TakeByFirstReserve(0),
    TakeBySecondReserve(1),
    Rotate(2),
    Launch(3),
    Default(99);

    @Serial
    private static final long serialVersionUID = 1L;
    public final int choice;

    Action(int choice) {
        this.choice = choice;
    }

    public static Action fromValue(int choice) {
        for (Action action : Action.values()) {
            if (action.choice == choice) {
                return action;
            }
        }
        throw new IllegalArgumentException("No enum constant with value: " + choice);
    }
}
