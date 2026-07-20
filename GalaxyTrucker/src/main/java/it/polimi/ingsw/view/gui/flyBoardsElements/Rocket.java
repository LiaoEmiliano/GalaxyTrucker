package it.polimi.ingsw.view.gui.flyBoardsElements;

import it.polimi.ingsw.view.gui.builder.FlyBoardBuilder;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.awt.*;

public class Rocket {
    private Rectangle rocket;
    private Label label;
    private FadeTransition fadeTransition;
    private Pane pane;
    private boolean activeSelection = false;
    private FlyBoardBuilder flyBoardBuilder;
    public Rocket(String playerName, Color color, Pane paneContainer, Circle position, FlyBoardBuilder flyBoardBuilder) {
        this.pane = paneContainer;
        this.flyBoardBuilder = flyBoardBuilder;
        rocket = new Rectangle(60,60);
        label = new Label(playerName);
        label.setFont(Font.font("Times New Roman", FontWeight.BOLD, 20));
        label.setTextFill(Color.WHITE);
        rocket.setLayoutY(0);
        rocket.setLayoutX(100);
        if(color == Color.RED)
        {
            rocket.getStyleClass().add("rocketRed");
        }else if(color == Color.BLUE)
        {
            rocket.getStyleClass().add("rocketBlue");
        }else if(color == Color.GREEN)
        {
            rocket.getStyleClass().add("rocketGreen");
        }
        else if(color == Color.YELLOW)
        {
            rocket.getStyleClass().add("rocketYellow");
        }

        rocket.setLayoutY(position.getCenterY());
        rocket.setLayoutX(position.getCenterX());

        int index = flyBoardBuilder.getRoute().getIndexFromCircle(position);
        flyBoardBuilder.getRoute().getOccupied()[index] = true;
        pane.getChildren().add(rocket);

        label.setLayoutX(position.getCenterX());
        label.setLayoutY(position.getCenterY());
        pane.getChildren().add(label);

        fadeTransition = new FadeTransition(Duration.millis(500), rocket);
        fadeTransition.setFromValue(0);
        fadeTransition.setToValue(1);
        fadeTransition.setCycleCount(Animation.INDEFINITE);
        fadeTransition.setAutoReverse(true);

    }


    public Rectangle getRocket() {return rocket;}

    public Label getLabel() {return label;}

    /**
     * Activates the animation of selection on the rocket
     * */

    public void selectRocket() {
        fadeTransition.play();
        activeSelection = true;
    }

    /**
     * Disable the animation of selection of the rocket
     * */

    public void unselectRocket() {
        fadeTransition.stop();
        rocket.setOpacity(1);
        activeSelection = false;
    }

    /**
     * Getter of activeSelection
     * @return the boolean that shows if the selection of this rocket is on or not
     * */

    public boolean isActiveSelection() {return activeSelection;}

    /**
     * Move the rocket from one position( initial one) to another (final position)
     * @param initialPosition the position that rocket is on
     * @param finalPosition the destination of this move
     * */
    public void moveRocket(Circle initialPosition, Circle finalPosition) {
        TranslateTransition translateTransition= new TranslateTransition(Duration.millis(1000), rocket);
        TranslateTransition translateTransition2= new TranslateTransition(Duration.millis(1000), label);

        rocket.setTranslateX(0);
        rocket.setTranslateY(0);
        label.setTranslateX(0);
        label.setTranslateY(0);

        translateTransition.setToX(finalPosition.getCenterX()-initialPosition.getCenterX());
        translateTransition.setToY(finalPosition.getCenterY()-initialPosition.getCenterY());
        translateTransition.setCycleCount(1);
        translateTransition.setAutoReverse(false);
        translateTransition2.setToX(finalPosition.getCenterX()-initialPosition.getCenterX());
        translateTransition2.setToY(finalPosition.getCenterY()-initialPosition.getCenterY());
        translateTransition2.setCycleCount(1);
        translateTransition2.setAutoReverse(false);

        translateTransition.setOnFinished(event -> {
            rocket.setLayoutX(finalPosition.getCenterX());
            rocket.setLayoutY(finalPosition.getCenterY());
            rocket.setTranslateX(0);
            rocket.setTranslateY(0);
        });
        translateTransition.play();

        translateTransition2.setOnFinished(event -> {
            label.setLayoutX(finalPosition.getCenterX());
            label.setLayoutY(finalPosition.getCenterY());
            label.setTranslateX(0);
            label.setTranslateY(0);
        });
        translateTransition2.play();



    }

}
