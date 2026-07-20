package it.polimi.ingsw.view.gui;

import it.polimi.ingsw.model.Shipboard;
import it.polimi.ingsw.enums.AlienType;
import it.polimi.ingsw.view.gui.builder.ShipBoardBuilder;
import it.polimi.ingsw.view.gui.componentGui.ComponentPool;
import it.polimi.ingsw.view.gui.componentGui.SupportView;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.io.IOException;
import java.util.*;

public class PrepareActionPhase extends GridPane {
    @FXML private GridPane shipboardBuilderGridPane;
    @FXML private ComboBox<int []> speedCombo;
    @FXML private ComboBox<int []> powerCombo;
    @FXML private Button chooseButton;
    private GUI gui;
    private SupportView supportView;
    private ComponentPool componentPool;
    private Map<AlienType, ArrayList<int[]>> coordinates;
    private ArrayList<int[]> list;

    /**
     *  Constructs a new Prepare Action instance
     * @param coordinates contain valid coordinates for alien
     * @param gui         The main instance for game interaction
     * @param supportView needed to create shipboard builder
     * @param componentPool needed to create shipboard builder
     */
    public PrepareActionPhase(Map<AlienType, ArrayList<int[]>> coordinates, GUI gui, SupportView supportView, ComponentPool componentPool) {
        this.gui=gui;
        this.supportView=supportView;
        this.componentPool=componentPool;
        this.coordinates=coordinates;
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/prepareAction.fxml"));
        loader.setRoot(this);
        loader.setControllerFactory(type->this);
        try {
            loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        initial();
    }

    private void initial(){
        Shipboard shipboard = gui.getMyPlayer().getShipboard();
        shipboardBuilderGridPane.getChildren().clear();
        ShipBoardBuilder ship=new ShipBoardBuilder(shipboard,supportView,gui,componentPool,gui.getLevel());
        gui.setMyShipBoardBuilder(ship);
        shipboardBuilderGridPane.setMaxSize(860,623);
        System.out.println("width"+shipboardBuilderGridPane.getWidth()+" "+shipboardBuilderGridPane.getHeight());
        shipboardBuilderGridPane.getChildren().add(ship);
        list=new ArrayList<>();
        if(!coordinates.get(AlienType.Speed).isEmpty()){
            list.addAll(coordinates.get(AlienType.Speed));
        }
        if(!coordinates.get(AlienType.Power).isEmpty()){
            list.addAll(coordinates.get(AlienType.Power));
        }

        ship.forAlien(list);
        comboBoxes();
        chooseButton.setOnMouseClicked(event -> handler());
    }

    private void comboBoxes() {
        powerCombo.setConverter(new StringConverter<int[]>() {
            @Override
            public String toString(int[] object) {
                if (object == null) {
                    return "Nessuna scelta (Power)";
                }
                return "(" + object[0] + ", " + object[1] + ")";
            }
            @Override
            public int[] fromString(String string) { return null; }
        });
        powerCombo.getItems().add(null);

        if (!coordinates.get(AlienType.Power).isEmpty()) {
            powerCombo.getItems().addAll(coordinates.get(AlienType.Power));
        }
        powerCombo.getSelectionModel().selectFirst();

        speedCombo.setConverter(new StringConverter<int[]>() {
            @Override
            public String toString(int[] object) {
                if (object == null) {
                    return "Nessuna scelta (Speed)";
                }
                return "(" + object[0] + ", " + object[1] + ")";
            }
            @Override
            public int[] fromString(String string) { return null; }
        });
        speedCombo.getItems().add(null);

        if (!coordinates.get(AlienType.Speed).isEmpty()) {
            speedCombo.getItems().addAll(coordinates.get(AlienType.Speed));
        }
        speedCombo.getSelectionModel().selectFirst();
    }


    private void handler(){
        int[] selectedPowerCoords =  powerCombo.getSelectionModel().getSelectedItem();
        int[] selectedSpeedCoords =  speedCombo.getSelectionModel().getSelectedItem();

        Map<AlienType, int[]> finalChoices = new HashMap<>();
        if (selectedPowerCoords != null) {
            finalChoices.put(AlienType.Power, selectedPowerCoords);
            System.out.println("Scelta Power Alien: " + Arrays.toString(selectedPowerCoords));
        } else {
            finalChoices.put(AlienType.Power, new int[]{-1, -1});
            System.out.println("Nessuna scelta per Power Alien.");
        }

        if (selectedSpeedCoords != null) {
            if (selectedPowerCoords != null && Arrays.equals(selectedPowerCoords, selectedSpeedCoords)) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Errore di Selezione");
                alert.setHeaderText(null);
                alert.setContentText("Non puoi posizionare due alieni nella stessa cabina!");
                alert.showAndWait();
                return;
            }
            finalChoices.put(AlienType.Speed, selectedSpeedCoords);
            System.out.println("Scelta Speed Alien: " + Arrays.toString(selectedSpeedCoords));
        } else {
            finalChoices.put(AlienType.Speed, new int[]{-1, -1});
            System.out.println("Nessuna scelta per Speed Alien.");
        }

        gui.choiceForAlien(finalChoices);
    }

}
