package it.polimi.ingsw.view.gui;

import it.polimi.ingsw.model.Shipboard;
import it.polimi.ingsw.view.gui.builder.ShipBoardBuilder;
import it.polimi.ingsw.view.gui.componentGui.ComponentPool;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import it.polimi.ingsw.view.gui.componentGui.SupportView;


public class CheckPhase extends VBox {

    @FXML private ScrollPane mainScrollPane;
    @FXML private GridPane checkPhaseGridPane;
    private GUI gui;
    private SupportView supportView;
    private List<List<int[]>> list;
    private ComponentPool componentPool;

    /**
     * Constructs a new CheckPhase view.
     *
     * @param gui         The main `GUI` instance for game interaction.
     * @param groups      A `List` of `List<int[]>` where each inner list represents
     * a group of coordinates defining a shipboard configuration.
     * @param supportView The `SupportView` instance, needed for `ShipBoardBuilder` creation.
     * @param componentPool The `ComponentPool` instance, needed for `ShipBoardBuilder` creation.
     */
    public CheckPhase(GUI gui, List<List<int[]>> groups, SupportView supportView, ComponentPool componentPool) {
        this.gui=gui;
        this.supportView=supportView;
        this.componentPool=componentPool;
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/checkPhase.fxml"));
        loader.setRoot(this);
        loader.setControllerFactory(type->this);
        list=groups;
        try {
            loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        VBox.setVgrow(mainScrollPane, Priority.ALWAYS);
        Platform.runLater(()->initialCheck(list));
    }

    /**
     * Initializes and populates the checkPhaseGridPane
     *
     * @param groups A `List` of `List<int[]>` where each inner list defines a shipboard arrangement.
     */

    public void initialCheck(List<List<int[]>> groups) {
        checkPhaseGridPane.getChildren().clear();
        checkPhaseGridPane.getColumnConstraints().clear();
        checkPhaseGridPane.getRowConstraints().clear();
        checkPhaseGridPane.setHgap(20);
        checkPhaseGridPane.setVgap(20);
        int row=0;
        int col=0;
        if(groups.size()==1){
            row=1;
            col=1;
            ColumnConstraints colConstraints = new ColumnConstraints();
            colConstraints.setHgrow(Priority.ALWAYS);
            colConstraints.setPercentWidth(100.0);
            checkPhaseGridPane.getColumnConstraints().add(colConstraints);
            RowConstraints rowConstraints = new RowConstraints();
            rowConstraints.setVgrow(Priority.ALWAYS);
            rowConstraints.setPercentHeight(100.0); 
            checkPhaseGridPane.getRowConstraints().add(rowConstraints);
        } else if (groups.size()==2) {
            col=2;
            row= 1;
            for (int i = 0; i < col; i++) {
                ColumnConstraints colConstraints = new ColumnConstraints();
                colConstraints.setHgrow(Priority.SOMETIMES);
                colConstraints.setPrefWidth(720);
                checkPhaseGridPane.getColumnConstraints().add(colConstraints);
            }
            RowConstraints rowConstraints = new RowConstraints();
            rowConstraints.setVgrow(Priority.SOMETIMES);
            rowConstraints.setPrefHeight(480);
            checkPhaseGridPane.getRowConstraints().add(rowConstraints);

        }else{
            col=3;
            row=groups.size()/col;
            for (int i = 0; i < col; i++) {
                ColumnConstraints colConstraints = new ColumnConstraints();
                colConstraints.setHgrow(Priority.SOMETIMES);
                colConstraints.setPrefWidth(720);
                checkPhaseGridPane.getColumnConstraints().add(colConstraints);
            }
            for (int i = 0; i < row; i++) {
                RowConstraints rowConstraints = new RowConstraints();
                rowConstraints.setVgrow(Priority.SOMETIMES);
                rowConstraints.setPrefHeight(480);
                checkPhaseGridPane.getRowConstraints().add(rowConstraints);
            }

        }
        int k=0;
        for (int i = 0; i < row; i++) {
            for (int j = 0; j < col; j++) {
                if (k < groups.size()) {
                    Shipboard shipboard = new Shipboard(gui.getMyPlayer().getShipboard(), groups.get(k));
                    GridPane pane = createGridPane(shipboard);
                    this.checkPhaseGridPane.add(pane, j, i);
                    System.out.println("group size "+groups.size());
                }
                k++;
                if(k==groups.size()){
                    break;
                }
            }
        }
    }

    /**
     * Creates a GridPane to serve as a container for a `ShipBoardBuilder`.
     * @param shipboard The Shipboard model to be displayed
     * @return A GridPane containing a ShipBoardBuilder
     */

    public GridPane createGridPane(Shipboard shipboard) {
        GridPane pane=new GridPane();
        pane.setPrefSize(720, 522);
        pane.setMaxSize(720, 522);
        pane.setMinSize(720, 522);
        int level= gui.getLevel();
        pane.getChildren().clear();
        ShipBoardBuilder shipBoardBuilder=new ShipBoardBuilder(shipboard,supportView,gui,componentPool,level);

        pane.getChildren().add(shipBoardBuilder);
        pane.setOnMouseClicked(event -> {
            if(event.getClickCount()==2 && !pane.getChildren().isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Confirmation");
                alert.setHeaderText(null);
                alert.setContentText("Are you sure to choose this group?");
                Optional<ButtonType> result = alert.showAndWait();
                if(result.isPresent() && result.get() == ButtonType.OK) {
                    int row=GridPane.getRowIndex(pane);
                    int col=GridPane.getColumnIndex(pane);
                    int r=col+row;
                    shipBoardBuilder.unlockShipboard();
                    gui.handleCheckPhase(list,r);
                    System.out.println("you chose "+r);
                }
            }
        });
        Platform.runLater(() -> shipBoardBuilder.refreshBoardView(shipboard));
        return pane;
    }


}
