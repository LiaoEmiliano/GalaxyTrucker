package it.polimi.ingsw.view.gui;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import java.io.IOException;
import java.util.ArrayList;

public class JoinView extends GridPane {
    @FXML private Button Refresh;
    @FXML private TextField Name;
    @FXML private Button Connect;
    @FXML private ComboBox<String> listLobby;
    private GUI gui;
    private ArrayList<String> list;
    private ArrayList<String> listName;

    /**
     * Constructs a new Join view instance
     */
    public JoinView() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/joinLobby.fxml"));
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
        list=gui.listLobby();
        updateLobbyChooser(list);
    }


    private void updateLobbyChooser(ArrayList<String> lobbies) {
        Platform.runLater(() -> {
            ObservableList<String> items = FXCollections.observableArrayList();
            System.out.println(lobbies);
            if (lobbies != null && !lobbies.contains("[]")) {
                for (String lobby : lobbies) {
                    if (!"-1".equals(lobby)) {
                        items.add(lobby);
                    }
                }
            }
            listLobby.setItems(items);
            listLobby.getSelectionModel().selectFirst();
        });
    }

    private void refresh(){
        Platform.runLater(()->{
            gui.updateLobby();
            updateLobbyChooser(gui.listLobby());
        });
    }


    private void setLayout() {
        this.setPadding(new Insets(20));
        this.setVgap(15);
        this.setHgap(15);
        Name.setPromptText("Name");
        listLobby.setPromptText("Lobby");
        Connect.setOnMouseClicked(mouseEvent -> handleEnter());
        Refresh.setOnMouseClicked(mouseEvent -> refresh());
    }

    private void handleEnter() {
        String name = Name.getText();
        int lobbyNumber = listLobby.getSelectionModel().getSelectedIndex();
        System.out.println("ha scelto"+lobbyNumber);
        int numPlayers = 2;
        gui.checkLobbyAvailability(lobbyNumber,name);
        if(gui.isValidNickname() && lobbyNumber>=0){
            gui.enterLobby(lobbyNumber,name,numPlayers);
            Connect.setDisable(true);
        }else
            System.out.println("name used");
    }

}
