package it.polimi.ingsw.view.gui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import java.io.IOException;

public class CreateLobbyView extends GridPane {
    @FXML private ComboBox choiceLevel;
    @FXML private TextField NameChoose;
    @FXML private TextField PlayerChoose;
    @FXML private Button Enter;
    static Label statusLabel;
    private GUI gui;

    /**
     * Constructs a new Create Lobby instance
     */
    public CreateLobbyView() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/createLobby.fxml"));
        loader.setRoot(this);
        loader.setControllerFactory(type->this);
        try {
            loader.load();
        } catch (IOException e){
            e.printStackTrace();
        }
        setLayout();

    }

    public void setGui(GUI gui) {
        this.gui = gui;
    }

    /**
     * Sets up the initial layout and properties of the UI elements.
     */

    private void setLayout() {
        this.setPadding(new Insets(20));
        this.setVgap(15);
        this.setHgap(15);
        statusLabel = new Label();
        this.add(statusLabel, 5, 8);
        OptionItem item1 = new OptionItem("Newbie Travel", 0);
        OptionItem item2 = new OptionItem("Normal Travel", 2);
        choiceLevel.getItems().addAll(item1, item2);
        this.Enter.setOnMouseClicked(mouseEvent -> handleEnter());
    }

    /**
     * Handle the action when Connect button is clicked
     */

    private void handleEnter() {
        String name = NameChoose.getText();
        if(!name.isEmpty()) {
            OptionItem item = (OptionItem) choiceLevel.getSelectionModel().getSelectedItem();
            int level = item.getValue();
            int lobbyNumber = -1;
            int numPlayers = PlayerChoose.getText().isEmpty() ? 0 : Integer.parseInt(PlayerChoose.getText());
            if(numPlayers > 1 && numPlayers <= 4) {
                gui.setLevel(level);
                gui.enterLobby(lobbyNumber, name, numPlayers);
                Enter.setDisable(true);
            }else {
                showError("Number of players has to be between 2 and 4");
            }
        }else
            showError("Name is empty");

    }

    public static void showError(String message) {
        statusLabel.setStyle("-fx-text-fill: red;");
        statusLabel.setWrapText(true);
        statusLabel.setText(message);
    }
}


