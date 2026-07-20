package it.polimi.ingsw.view.gui.flyBoardsElements;

import javafx.fxml.FXML;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;

import java.util.ArrayList;

public class RouteLevelZero extends Route {
    private Circle c0, c1, c2,c3;
    @FXML private Circle c4;
    @FXML private Circle c5;
    @FXML private Circle c6;
    @FXML private Circle c7;
    @FXML private Circle c8;
    @FXML private Circle c9;
    @FXML private Circle c10;
    @FXML private Circle c11;
    @FXML private Circle c12;
    @FXML private Circle c13;
    @FXML private Circle c14;
    @FXML private Circle c15;
    @FXML private Circle c16;
    @FXML private Circle c17;

    private Pane paneFlyBoard;

    private double radius = 3;
    private ArrayList<Circle> route;
    private ArrayList<Circle> initialPositions;
    private boolean[] occupied = new boolean[18];

    public RouteLevelZero(Pane backGroundPane) {
        super();
        paneFlyBoard = backGroundPane;
        for(int i= 0; i<18; i++){
            occupied[i] = false;
        }
        route = new ArrayList<>();
        CreateRoute();
        initialPositions = new ArrayList<>();
        initialPositions.add(c0);
        initialPositions.add(c16);
        initialPositions.add(c15);
        initialPositions.add(c14);
    }

    private void CreateRoute(){
        c0 = createCircle(643.0,218.0);
        c1 = createCircle(733.0,246);
        c2 = createCircle(815.0,300);
        c3 = createCircle(855.0,415);
        c4 = createCircle(810.0,500);
        c5 = createCircle(733.0,553);
        c6 = createCircle(635,582);
        c7 = createCircle(538,595);
        c8 = createCircle(450.0,595);
        c9 = createCircle(360,585);
        c10 = createCircle(265,552);
        c11 = createCircle(176,494);
        c12 = createCircle(133,390);
        c13 = createCircle(170,300);
        c14 = createCircle(260,250);
        c15 = createCircle(350,220);
        c16 = createCircle(450, 210);
        c17 = createCircle(540,210);
        paneFlyBoard.getChildren().addAll(route);
    }

    private Circle createCircle(double x, double y) {
        Circle circle = new Circle(x, y, radius);
        route.add(circle);
        return circle;
    }

    @Override
    public ArrayList<Circle> getRoute() { return route; }

    @Override
    public ArrayList<Circle> getInitialPositions() { return initialPositions; }

    @Override
    public boolean[] getOccupied() { return occupied; }

    @Override
    public Circle getCircleFromCoordinates(double x, double y) {
        for(Circle circle: route)
        {
            if(circle.getCenterX() == x && circle.getCenterY() == y)
                return circle;
        }
        return null;
    }

    @Override
    public int getIndexFromCircle(Circle circle) {
        for(Circle c: route)
        {
            if (c == circle)
                return route.indexOf(circle);
        }
        return -1;
    }
}
