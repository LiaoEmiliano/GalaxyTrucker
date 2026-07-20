package it.polimi.ingsw.view.gui.builder;

import it.polimi.ingsw.model.Good;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.model.Shipboard;
import it.polimi.ingsw.model.components.Component;
import it.polimi.ingsw.model.components.Empty;
import it.polimi.ingsw.model.components.Storage;
import it.polimi.ingsw.visitors.ComponentTypeCheckVisitor;
import it.polimi.ingsw.view.gui.GUI;
import it.polimi.ingsw.view.gui.componentGui.ComponentPool;
import it.polimi.ingsw.view.gui.componentGui.SupportView;
import it.polimi.ingsw.view.gui.componentGui.ComponentView;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.geometry.Point2D;
import javafx.beans.property.*;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class ShipBoardBuilder extends GridPane {

    private final ObjectProperty<Shipboard> shipboardProperty = new SimpleObjectProperty<>();
    private final ObjectProperty<Component> selectedComponent = new SimpleObjectProperty<>();
    private final SimpleBooleanProperty interactive = new SimpleBooleanProperty(false);
    private final SimpleBooleanProperty lock = new SimpleBooleanProperty(false);

    private final Map<Pane, ComponentView> paneComponentViewHashMap = new HashMap<>();
    private Map<Point2D, Pane> cellPanes = new HashMap<>();
    private Map<Point2D, StackPane> reserveBoxPanes = new HashMap<>();
    private Map<Pane, Boolean> paneDraggedOverStatus = new HashMap<>();

    private Shipboard shipboardModel;
    private GUI gui;
    private SupportView supportView;
    private ComponentPool componentPool;
    private int level;

    private Map<Point2D,ArrayList<Good>> hashMapGoods = new HashMap<>();


    @FXML
    private Pane Pane0_2, Pane0_3, Pane0_4, Pane1_1, Pane1_2, Pane1_3, Pane1_4, Pane2_0, Pane2_1, Pane2_2, Pane2_3,
            Pane2_4, Pane3_1, Pane3_3, Pane3_2, Pane4_0, Pane4_3, Pane4_1, Pane4_2, Pane4_4, Pane5_3, Pane5_1, Pane6_3,
            Pane5_2, Pane5_4, Pane6_2, Pane6_4, Pane3_0,Pane0_0;
    ;
    @FXML
    private GridPane shipBoardGridPane, mainLayoutGrid;

    @FXML private Region topRegion,leftRegion,rightRegion,bottomRegion;
    @FXML private StackPane stackPane6_0, stackPane5_0;

    /**
     * Constructs a new ShipBoardBuilder.
     * @param shipboard     model to be displayed.
     * @param supportView   instance for managing components.
     * @param gui           main instance.
     * @param componentPool for accessing component views.
     * @param level         The level of the shipboard, determining its layout.
     */

    public ShipBoardBuilder(Shipboard shipboard, SupportView supportView, GUI gui, ComponentPool componentPool, int level) {
        this.shipboardModel = shipboard;
        this.shipboardProperty.set(shipboard);
        FXMLLoader loader = new FXMLLoader(getClass().getResource(("/shipBoardLevel2.fxml")));
        loader.setRoot(this);
        loader.setControllerFactory(type -> this);
        try {
            loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        this.supportView = supportView;
        sceneProperty().addListener((observable, oldvalue, newValue) -> {
            if (newValue != null) {
                prefHeightProperty().bind(getScene().heightProperty());
                prefWidthProperty().bind(getScene().widthProperty());
            }
        });
        this.gui = gui;
        this.level = level;
        this.componentPool = componentPool;
        Platform.runLater(() -> setupLayout(level));
        //backgroundImageView.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/cardboard/cardboard-1b.jpg"))));
    }

    public void readyToFly(){
        shipBoardGridPane.getChildren().removeAll(stackPane6_0,stackPane5_0);
    }

    /**
     * permit player to interact with shipboard's view
     * @param  interactive true to enable interactive
     */
    public void setInteractive(boolean interactive) {
        this.interactive.set(interactive);
        if (this.interactive.get()) {
            setMouseTransparent(false);
            setHover(true);
        } else {
            this.setOnDragOver(null);
            this.setOnDragDropped(null);
            this.setOnDragDetected(null);
            this.setMouseTransparent(true);
            this.setHover(false);
            this.setOnMouseClicked(null);
        }
    }

    /**
     *  updates shipboard model
     *  @param  shipboard model to update
     */

    public void updateShipboardModel(Shipboard shipboard) {
        this.shipboardModel = shipboard;
    }

    /**
     * updates the shipboard's view to reflect state of player
     * @param player whose model is to be displayed
     */

    public void updateShipboardBuilderView(Player player) {
        this.shipboardProperty.set(this.shipboardModel);
        this.shipboardModel = player.getShipboard();
        Platform.runLater(()->{
            refreshBoardView(player.getShipboard());
        });
    }

    /**
     * updates the shipboard's view with clearing component launched previously
     * @param player whose model is to be displayed
     */

    public void updateShipboardWithReset(Player player) {
        this.shipboardProperty.set(this.shipboardModel);
        Platform.runLater(()->{
            refreshBoardViewWithReset(player.getShipboard());
        });
    }

    /**
     * sets up shipboard's layout based on the provided level
     * @param level determines quantity of cell to create
     */

    public void setupLayout(int level) {
        stackPane6_0.setId("Box2");
        stackPane5_0.setId("Box1");
        createReserveBox(stackPane6_0);
        createReserveBox(stackPane5_0);

        int c = GridPane.getColumnIndex(stackPane5_0);
        int r = GridPane.getRowIndex(stackPane5_0);
        reserveBoxPanes.put(new Point2D(r, c), stackPane5_0);

        int c1 = GridPane.getColumnIndex(stackPane6_0);
        int c2 = GridPane.getRowIndex(stackPane6_0);
        reserveBoxPanes.put(new Point2D(c1, c2), stackPane6_0);

        if (level == 2) {
            Pane[] cells = {Pane0_2, Pane0_3, Pane0_4, Pane1_1, Pane1_2, Pane1_3, Pane1_4, Pane2_0, Pane2_1, Pane2_2, Pane2_3,
                    Pane2_4, Pane3_1, Pane3_2, Pane3_3, Pane4_0, Pane4_1, Pane4_2, Pane4_3, Pane4_4, Pane5_1, Pane5_2, Pane5_3,
                    Pane5_4, Pane6_2, Pane6_3, Pane6_4};
            for (Pane cell : cells) {
                createCell(cell);
              //  cell.setStyle("-fx-border-color: gray; -fx-border-style: solid;");
                int t1 = GridPane.getColumnIndex(cell);
                int t2 = GridPane.getRowIndex(cell);
                cellPanes.put(new Point2D(t1, t2), cell);
                this.getStyleClass().add("shipBoard1");
            }
        } else {
            Pane[] cells = {Pane1_3, Pane1_2, Pane1_4, Pane2_1, Pane2_2, Pane2_3, Pane2_4, Pane3_0, Pane3_1, Pane3_2, Pane3_3,
                    Pane4_1, Pane4_2, Pane4_3, Pane4_4, Pane5_2, Pane5_3, Pane5_4};
            for (Pane cell : cells) {
               // cell.setStyle("-fx-border-color: gray; -fx-border-style: solid;");
                createCell(cell);
                int t1 = GridPane.getColumnIndex(cell);
                int t2 = GridPane.getRowIndex(cell);
                cellPanes.put(new Point2D(t1, t2), cell);
                this.getStyleClass().add("shipBoard2");
            }
        }
    }

    /**
     * refresh shipboard's view based on current shipboard model
     */

    public void refreshBoardView(Shipboard shipboard) {
        this.shipboardModel = shipboard;
        if(!lock.get()){
            for (Pane cell : cellPanes.values()) {
                cell.getChildren().clear();
            }

            for(Pane box:reserveBoxPanes.values()) {
                box.getChildren().clear();
            }

            Platform.runLater(() -> {
                Component[][] space = shipboardModel.getSpace();
                for (int row = 0; row < space.length; row++) {
                    for (int col = 0; col < space[row].length; col++) {
                        Component comp = space[row][col];
//                    if (comp != null && !comp.isEmpty()) {
                        Point2D key = new Point2D(col, row);
                        Pane targetPane = cellPanes.get(key);
                        if (targetPane == null) {
                            continue;
                        }
                        ComponentView compView = componentPool.getComponentViewList().get(comp);
                        if (compView != null) {
                            compView.updateVisualRotation(comp);
                            compView.prefWidthProperty().bind(targetPane.widthProperty());
                            compView.prefHeightProperty().bind(targetPane.heightProperty());
                            targetPane.getChildren().clear();
                            targetPane.getChildren().add(compView);
                        }
                    }

                }

                Component[] reservedComponents = shipboardModel.getReservedComponents();
                if (!reservedComponents[0].isEmpty()) {
                    ComponentView compView = componentPool.getComponentViewList().get(reservedComponents[0]);
                    compView.updateVisualRotation(compView.getComponent());
                    compView.prefWidthProperty().bind(stackPane5_0.widthProperty());
                    compView.prefHeightProperty().bind(stackPane5_0.heightProperty());
                    stackPane5_0.getChildren().clear();
                    stackPane5_0.getChildren().add(compView);
                }else{
                    stackPane5_0.getChildren().clear();
                }

                if (!reservedComponents[1].isEmpty()) {
                    ComponentView compView = componentPool.getComponentViewList().get(reservedComponents[1]);
                    compView.prefWidthProperty().bind(stackPane6_0.widthProperty());
                    compView.prefHeightProperty().bind(stackPane6_0.heightProperty());
                    stackPane6_0.getChildren().clear();
                    stackPane6_0.getChildren().add(compView);
                }else{
                    stackPane6_0.getChildren().clear();
                }
            });
        }
    }

    /**
     * refresh shipboard's view with clearing component launched previously
     */

    public void refreshBoardViewWithReset(Shipboard shipboard) {
        this.shipboardModel = shipboard;
        Platform.runLater(() -> {
            Component[][] space = shipboardModel.getSpace();
            for (int row = 0; row < space.length; row++) {
                for (int col = 0; col < space[row].length; col++) {
                    Component comp = space[row][col];
//                    if (comp != null && !comp.isEmpty()) {
                    Point2D key = new Point2D(col, row);
                    Pane targetPane = cellPanes.get(key);
                    int[] prevPosition = shipboardModel.getPreviousComponentPositions();
                    if (row == prevPosition[0] && col == prevPosition[1]) {
                        targetPane.getChildren().clear();
                    }
                    if (targetPane == null) {
                        continue;
                    }
                    ComponentView compView = componentPool.getComponentViewList().get(comp);
                    if (compView != null) {
                        compView.updateVisualRotation(comp);


                        comp.setLaunched(true);
                        compView.prefWidthProperty().bind(targetPane.widthProperty());
                        compView.prefHeightProperty().bind(targetPane.heightProperty());
                        targetPane.getChildren().clear();
                        targetPane.getChildren().add(compView);
                    }

                }
            }
        });

    }

    /**
     * defines a pane to act as a cell on shipboard
     * @param pane cell where to be acted
     */

    private void createReserveBox(StackPane pane) {
        pane.prefHeightProperty().bind(this.heightProperty().divide(5));
        pane.prefWidthProperty().bind(this.widthProperty().divide(7));

        pane.setOnDragOver(event -> {
            if (event.getDragboard().hasContent(SupportView.COMPONENT_DATA_FORMAT)) {
                boolean isOccupied = !pane.getChildren().isEmpty();
                if (!isOccupied)
                    event.acceptTransferModes(TransferMode.MOVE);
                event.consume();
            }
        });

        pane.setOnDragDropped(event -> {
            if (event.getTransferMode() == TransferMode.MOVE && event.getDragboard().hasContent(SupportView.COMPONENT_DATA_FORMAT)) {
                Component component = new Empty();
                if(gui.getComponentInHand().getUid() == supportView.getSelectedUid()){
                    component = gui.getComponentInHand();
                }else{
                    for(Component c : shipboardModel.getReservedComponents()){
                        if(c.getUid() == supportView.getSelectedUid()){
                            component = c;
                        }
                    }
                }

                if(!component.isReserved()){
                    boolean launch = gui.reserveComponent(component);

                    if (pane.getChildren().isEmpty() && launch) {
                        ComponentView view = componentPool.getComponentViewList().get(component);
                        view.prefWidthProperty().bind(pane.maxWidthProperty());
                        view.prefHeightProperty().bind(pane.maxHeightProperty());
                        if(pane.getId().equals("Box1") && pane.getChildren().isEmpty()){
                            pane.getChildren().add(view);
                        }else{
                            stackPane6_0.getChildren().add(view);
                        }
                        paneComponentViewHashMap.put(pane, view);
                        supportView.putOnShipBoard(component);
                        event.setDropCompleted(true);
//                    view.setRemovable(true);
                        view.updateVisualRotation(component);
                        selectedComponent.set(component);

                        // gui.componentDragDone();
                    } else {
                        event.setDropCompleted(false);
//                    supportView.returnInComponentPane(component);
                    }
                }else {
                    event.setDropCompleted(false);
//                    supportView.returnInComponentPane(component);
                }

                event.consume();
            }
        });

        pane.setOnDragDone(event -> {
            Component draggedComponent = supportView.getSelectedComponent();
            if (event.getTransferMode() == TransferMode.MOVE && event.isAccepted()) {
                if (draggedComponent != null) {
                    supportView.selectedComponentProperty().set(null);
                    selectedComponent.set(draggedComponent);
                }
            } else if (event.getTransferMode() == TransferMode.MOVE && !event.isAccepted()) {
                ComponentView viewToReturn = componentPool.getComponentViewList().get(draggedComponent);
                if (event.getGestureSource() == pane) {
                    if (pane.getChildren().isEmpty()) {
                        pane.getChildren().add(viewToReturn);
                        viewToReturn.prefWidthProperty().bind(pane.widthProperty());
                        viewToReturn.prefHeightProperty().bind(pane.heightProperty());
                        paneComponentViewHashMap.put(pane, viewToReturn);
                        } else {
                        supportView.returnInComponentPane(draggedComponent);
                        }
                } else {
                    supportView.returnInComponentPane(draggedComponent);
                    }
            }
            event.consume();
        });

    }

    private void createCell(Pane cell) {
        paneDraggedOverStatus.put(cell, false);

        cell.setOnDragDetected(null);
        cell.setOnDragDropped(event -> {
            if (event.getTransferMode() == TransferMode.MOVE) {
                Component component = new Empty();
                if(gui.getComponentInHand().getUid() == supportView.getSelectedUid()){
                    component = gui.getComponentInHand();
                }else{
                    for(Component c : shipboardModel.getReservedComponents()){
                        if(c.getUid() == supportView.getSelectedUid()){
                            component = c;
                        }
                    }
                }

                AtomicBoolean isFromStackPane6 = new AtomicBoolean(false);
                AtomicBoolean isFromStackPane5 = new AtomicBoolean(false);

                ComponentView componentView = paneComponentViewHashMap.get(stackPane5_0);
                if (componentView != null && componentView.getComponent().equals(component)) {
                        isFromStackPane5.set(true);
                }
                componentView = paneComponentViewHashMap.get(stackPane6_0);
                if (componentView != null && componentView.getComponent().equals(component)) {
                        isFromStackPane6.set(true);
                }
                Integer row = GridPane.getRowIndex(cell);
                Integer col = GridPane.getColumnIndex(cell);
                boolean launched = false;
                if (isFromStackPane6.get()) {
                    launched = gui.takeByReserve(1, row, col);
                }else if (isFromStackPane5.get()) {
                    launched = gui.takeByReserve(0, row, col);
                }else{
                    launched = gui.launchComponent(row, col);
                    if(launched){
                        component.setLaunched(true);
                        supportView.putOnShipBoard(component);
                    }
                }

                if(launched){
                    if(isFromStackPane5.get()){
                        stackPane5_0.getChildren().clear();
                    }else if(isFromStackPane6.get()){
                        stackPane6_0.getChildren().clear();
                    }
//
//                    ComponentView view = supportView.getComponentViewMap().get(component);
//                    view.prefWidthProperty().bind(cell.widthProperty());
//                    view.prefHeightProperty().bind(cell.heightProperty());
//                    component.setLaunched(true);
//                    cell.getChildren().add(view);
//                    paneComponentViewHashMap.put(cell, view);
//                    view.updateVisualRotation(component);
                }

                event.setDropCompleted(true);

                event.consume();
            }
        });
        cell.setOnDragOver(event -> {
            if (event.getTransferMode() == TransferMode.MOVE) {
                Integer row = GridPane.getRowIndex(cell);
                Integer col = GridPane.getColumnIndex(cell);
                boolean cellOccupied = shipboardModel.getSpace()[row][col] != null;
                boolean cellIsEmptyInModel = shipboardModel.getSpace()[row][col] == null || shipboardModel.getSpace()[row][col].isEmpty();
                if (cellIsEmptyInModel || cellOccupied) {
                    event.acceptTransferModes(TransferMode.MOVE);
                    if (!paneDraggedOverStatus.get(cell)) {
                        paneDraggedOverStatus.put(cell, true);
                    }
                }
                event.consume();
            }
        });

        cell.setOnDragDone(event -> {
            Component draggedComponent = supportView.getSelectedComponent();
            if (event.getTransferMode() == TransferMode.MOVE && event.isAccepted()) {
                if (draggedComponent != null) {
                    supportView.selectedComponentProperty().set(null);
                    selectedComponent.set(draggedComponent);
                }
            } else if (event.getTransferMode() == TransferMode.MOVE && !event.isAccepted()) {
                supportView.returnInComponentPane(draggedComponent);

            }
            event.consume();
        });

    }

    public void forAlien(ArrayList<int[]> coordinate) {
        Platform.runLater(() -> {
            Component[][] space = shipboardModel.getSpace();
            for (int row = 0; row < space.length; row++) {
                for (int col = 0; col < space[row].length; col++) {
                    Component comp = space[row][col];
                    if (comp != null && !comp.isEmpty()) {
                        Point2D key = new Point2D(col, row);
                        Pane targetPane = cellPanes.get(key);
                        if (targetPane != null) {
                            boolean isCabin = false;
                            for (int[] coordinat : coordinate) {
                                if (coordinat[0] == row && coordinat[1] == col) {
                                    isCabin = true;
                                    }
                            }
                            Pane pane = new Pane();
                            targetPane.getChildren().clear();
                            ImageView imageView = new ImageView();
                            imageView.setPreserveRatio(true);
                            imageView.setSmooth(true);
                            imageView.fitHeightProperty().bind(targetPane.heightProperty());
                            imageView.fitWidthProperty().bind(targetPane.widthProperty());
                            Image image = new Image(comp.getFrontPath());
                            imageView.setImage(image);
                            pane.getChildren().add(imageView);
                            if (!isCabin)
                                targetPane.setOpacity(0.5);
                            int targetAngle = switch (comp.getOrientation()) {
                                case East -> 90;
                                case South -> 180;
                                case West -> 270;
                                default -> 0;
                            };
                            pane.setRotate(targetAngle);
                            targetPane.getChildren().add(pane);
                        }
                    }
                }
            }
        });

    }

    public void lockShipboard(){
        lock.set(true);
    }

    public void unlockShipboard(){
        lock.set(false);
    }
}
