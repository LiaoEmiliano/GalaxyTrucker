package it.polimi.ingsw.model.components;

import it.polimi.ingsw.enums.ConnectionType;
import it.polimi.ingsw.enums.Orientation;
import it.polimi.ingsw.visitors.ComponentVisitor;

import java.io.Serializable;
import java.util.Objects;


/**
 * Abstract class and the father class of all types of components, it contains all methods/behaviors
 * that a component may have, in most of the cases the methods are empty or just return false, but
 * in this way, there's no need to identify the specific component type and call the relative methods,
 * as if we are having a different component type, the methods return simply a 0 or a false, avoiding
 * any effects or behaviors that we don't want see
 */
public abstract class Component implements Serializable {

    /** Static uidCounter, enumerate every component loaded */
    private static int uidCounter = 0;

    /** Unique identifier of every component */
    private int uid;

    private String name;

    /** Connection types in all directions, starting from North in position 0, and West in position 3 */
    private ConnectionType[] connections;
    private String description;
    private Orientation orientation;
    private String frontPath;
    private String backPath;

    /** Used in GUI to identify whether a component has been revealed */
    private boolean revealed;

    private boolean reserved = false;
    private boolean launched = false;
    private boolean removable = true;

    /** Row where it is located */
    private int row;

    /** Column where it is located */
    private int col;

    /**
     * Constructor of the class Component, sets the common fields of all types
     * @param name name of the component
     * @param description description of the component
     * @param connections connections of all directions
     */
    public Component(String name, String description, ConnectionType []connections) {
        if(!name.equalsIgnoreCase("Empty"))
            this.uid = uidCounter++;
        else
            this.uid = 0;
        this.name = name;
        this.description = description;
        this.connections = connections;
        this.orientation = Orientation.North;
        revealed = false;
        this.row = -1;
        this.col = -1;
    }


    /** Test used constructor */
    public Component(String name, String description){
        this.uid = uidCounter++;
        this.name = name;
        this.description = description;
        this.orientation = Orientation.North;
        this.connections = new ConnectionType[]{ConnectionType.valueOf("Universal"),ConnectionType.valueOf("Universal"),ConnectionType.valueOf("Universal"),ConnectionType.valueOf("Universal")};
    }

    public String getName() {
        return name;
    }

    public ConnectionType getConnectionType(Orientation orientation) {
        return connections[orientation.value];
    }

    public String getDescription() {
        return description;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    public int getUid() {
        return uid;
    }

    public String getFrontPath() {return frontPath;}

    public String getBackPath() {return backPath;}

    public int getRow() {return row;}

    public int getCol() {return col;}

    public void setFrontPath(String path) {this.frontPath = path;}

    public void setBackPath(String path) {this.backPath = path;}

    public void setRow(int row) {this.row = row;}

    public void setCol(int col) {this.col = col;}

    /**
     * Rotates the component, in clockwise or counterclockwise, -1 for counterclockwise and 1 for clockwise
     * @param direction direction of the rotation
     */
    public void rotate(int direction) {
        if(direction == -1){
            int newOrientationValue = (this.orientation.value == 0) ?  3 : (this.orientation.value + direction) % 4;
            this.orientation = Orientation.values()[newOrientationValue];
            ConnectionType[] rotatedConnections = new ConnectionType[4];
            rotatedConnections[0] = this.connections[1];
            rotatedConnections[1] = this.connections[2];
            rotatedConnections[2] = this.connections[3];
            rotatedConnections[3] = this.connections[0];
            this.connections = rotatedConnections;
        }else if(direction == 1){
            int newOrientationValue = (this.orientation.value == 3) ?  0 : (this.orientation.value + direction) % 4;
            ConnectionType[] rotatedConnections = new ConnectionType[4];
            this.orientation = Orientation.values()[newOrientationValue];
            rotatedConnections[0] = this.connections[3];
            rotatedConnections[1] = this.connections[0];
            rotatedConnections[2] = this.connections[1];
            rotatedConnections[3] = this.connections[2];
            this.connections = rotatedConnections;
        }
    }

    /**
     * Override the original equals method for specific use
     * @param o object to compare
     * @return result
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Component component = (Component) o;
        return uid == component.uid;
    }

    @Override
    public int hashCode() {
        return Objects.hash(uid);
    }

    @Override
    public String toString() {
        return "Component{" +
                "name='" + name + '\'' +
                ", uid=" + uid +
                '}';
    }

    public boolean isEmpty(){
        return false;
    }

    public boolean isUndefinedSpace() {
        return false;
    }

    public abstract void accept(ComponentVisitor visitor);

    protected void setDescription(String description) {
        this.description = description;
    }

    public boolean isRevealed() {
        return this.revealed;
    }

    public boolean isReserved() {
        return reserved;
    }

    public void setReserved(boolean reserved) {
        this.reserved = reserved;
    }

    public boolean isLaunched() {
        return launched;
    }

    public void setLaunched(boolean launched) {
        this.launched = launched;
    }

    public boolean isRemovable() {
        return removable;
    }

    public void setRemovable(boolean removable) {
        this.removable = removable;
    }

}
