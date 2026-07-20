package it.polimi.ingsw.view.gui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;

import java.io.IOException;

public class ChooseLobbyView extends GridPane {
    @FXML private Button CreateLobby;
    @FXML private Button Join;
    private GUI gui;

    /**
     * Constructs a new `ChooseLobbyView`.
     */
    public ChooseLobbyView() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/chooseLobby.fxml"));
        loader.setRoot(this);
        loader.setControllerFactory(type->this);
        try {
            loader.load();
        } catch (IOException e){
            e.printStackTrace();
        }
        CreateLobby.setPrefWidth(100);
        CreateLobby.setPrefHeight(60);
        Join.setPrefWidth(100);
        Join.setPrefHeight(60);
        CreateLobby.setOnAction(event -> gui.switchToCreate());
        Join.setOnAction(event -> gui.switchToJoin());
    }
    public void setGui(GUI gui) {
        this.gui = gui;
    }

}
