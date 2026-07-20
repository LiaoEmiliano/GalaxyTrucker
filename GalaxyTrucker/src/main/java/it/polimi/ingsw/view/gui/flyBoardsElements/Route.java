package it.polimi.ingsw.view.gui.flyBoardsElements;

import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;

import java.util.ArrayList;

/**
 * Abstract class and the father class of all types of route, it contains all methods/behaviors
 * that a route may have.
 */

public abstract class Route {
    private ArrayList<Circle> route;
    private ArrayList<Circle> initialPositions;
    private Pane paneFlyBoard;
    private boolean[] occupied;

    public Route() {
    }

    public ArrayList<Circle> getRoute() { return route; }

    public ArrayList<Circle> getInitialPositions() { return initialPositions; }

    public boolean[] getOccupied() { return occupied; }


    /**
     * Find a circle of the route that has the given coordinates
     * @param x the centerX value that the circle should have
     * @param y the centerY value that the circle should have
     * @return the circle in route that has the property needed
     * */
    public Circle getCircleFromCoordinates(double x, double y) {
        for(Circle circle: route)
        {
            if(circle.getCenterX() == x && circle.getCenterY() == y)
                return circle;
        }
        return null;
    }


    /**
     * Find the index of the given circle in route
     * @param circle the circle for which need to find the index
     * @return the index of the given circle in route
     * */
    public int getIndexFromCircle(Circle circle) {
        for(Circle c: route)
        {
            if (c == circle)
                return route.indexOf(circle);
        }
        return -1;
    }
}
