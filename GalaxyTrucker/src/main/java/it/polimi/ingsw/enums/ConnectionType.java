package it.polimi.ingsw.enums;

import java.io.Serial;
import java.io.Serializable;

public enum ConnectionType implements Serializable {
    None(-1),
    Special(0),
    Single(1),
    Double(2),
    Universal(3);

    @Serial
    private static final long serialVersionUID = 1L;

    public int value;
    private ConnectionType(int value){
        this.value = value;
    }
}
