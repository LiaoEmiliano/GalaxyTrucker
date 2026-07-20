package it.polimi.ingsw.view.gui.flyBoardsElements;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;

import java.util.ArrayList;

public class RouteLevelTwo extends Route{

    private Circle c0,c1,c2, c3, c4,c5,c6,c7,c8,c9,c10,c11,c12;
    @FXML private Circle c13;
    @FXML private Circle c14;
    @FXML private Circle c15;
    @FXML private Circle c16;
    @FXML private Circle c17;
    @FXML private Circle c18;
    @FXML private Circle c19;
    @FXML private Circle c20;
    @FXML private Circle c21;
    @FXML private Circle c22;
    @FXML private Circle c23;

    private Pane paneFlyBoard;

    private double radius = 3;
    private ArrayList<Circle> route;
    private ArrayList<Circle> initialPositions;
    private boolean[] occupied = new boolean[24];

    public RouteLevelTwo(Pane backGroundPane) {
        super();
        paneFlyBoard = backGroundPane;
        for(int i= 0; i<24; i++){
            occupied[i] = false;
        }
        route = new ArrayList<>();
        CreateRoute();
        initialPositions = new ArrayList<>();
        initialPositions.add(c0);
        initialPositions.add(c21);
        initialPositions.add(c19);
        initialPositions.add(c18);
    }

    private void CreateRoute(){
        c0 = createCircle(685.0,215.0);
        c1 = createCircle(760.0,245);
        c2 = createCircle(818.0,290);
        c3 = createCircle(865.0,355);
        c4 = createCircle(860.0,460);
        c5 = createCircle(813.0,512);
        c6 = createCircle(745,553);
        c7 = createCircle(668,582);
        c8 = createCircle(600.0,595);
        c9 = createCircle(530.0,605);
        c10 = createCircle(450,605);
        c11 = createCircle(380,600);
        c12 = createCircle(310,585);
        c13 = createCircle(240,550);
        c14 = createCircle(173,505.0);
        c15 = createCircle(125,435);
        c16 = createCircle(120.0,345.0);
        c17 = createCircle(170.0,280.0);
        c18 = createCircle(240,235.0);
        c19 = createCircle(310,212.0);
        c20 = createCircle(380,200.0);
        c21 = createCircle(455,180.0);
        c22 = createCircle(540,185.0);
        c23 = createCircle(610,195.0);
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
