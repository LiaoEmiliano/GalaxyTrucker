package it.polimi.ingsw.view.gui.componentGui;


import it.polimi.ingsw.model.components.Component;
import it.polimi.ingsw.model.components.Empty;
import it.polimi.ingsw.view.gui.GUI;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.*;

public class SupportView extends GridPane implements Initializable {
    @FXML
    private Button FlipHourGlass;
    @FXML
    private GridPane revealedComponentPool;
    @FXML
    private Pane hourGlass;
    @FXML
    private StackPane countDown;
    @FXML
    private Pane componentPane;
    @FXML
    private Button DrawComponent;
    @FXML
    private Button rejectComponent;
    @FXML
    private Button EndPhase;
    private GUI gui;
    private ComponentPool componentPool;
    private ObjectProperty<Component> selectedComponent = new SimpleObjectProperty<>();
    private ComponentView componentView = null;
    public static final DataFormat COMPONENT_DATA_FORMAT = new DataFormat("application.Component");
    private Map<Component, Pane> revealedComponentList = new HashMap<>();
    private Map<Component, ComponentView> componentViewMap = new HashMap<>();
    private Timeline timeline;
    private int time;
    private int selectedUid;
    private Label count = new Label();

    /**
     * Constructs a new `SupportView`
     * Loads the FXML layout for the support view
     * initializes layout
     *
     * @param gui The main `GUI` instance for game interaction.
     */
    public SupportView(GUI gui, ComponentPool componentPool) {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/SupportView.fxml"));
        fxmlLoader.setRoot(this);
        fxmlLoader.setControllerFactory(type -> this);
        try {
            fxmlLoader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        this.gui = gui;
        this.componentPool = componentPool;
        componentPane.getStyleClass().add("component-cell");
        hourGlass.getStyleClass().add("component-cell");
        initialComponentPool();
        this.hourGlass.setVisible(false);
        this.countDown.setVisible(false);
        initialCountDown();
    }

    /**
     * Returns component in hand and creates its view in Component Pane
     *
     * @param component model to be returned in component Pane
     */
    public void returnInComponentPane(Component component) {
        Platform.runLater(() -> {
            componentPane.getChildren().clear();
            ComponentView view = componentPool.getComponentViewList().get(component);
            componentPane.getChildren().add(view);
            view.bindComponentViewToContainer(componentPane);
            componentView = view;
            gui.setComponentInHand(component);
            view.setComponent(component);
        });
    }

    /**
     * Initializes the controller and binds height and width of hourGlass and countDown
     */

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        hourGlass.prefHeightProperty().bind(heightProperty());
        hourGlass.prefWidthProperty().bind(widthProperty());
        countDown.prefHeightProperty().bind(heightProperty());
        countDown.prefWidthProperty().bind(widthProperty());
    }

    /**
     * Marks hourGlass and countDown visible and starts the hourGlass animation with duration
     * of 180 seconds
     */

    public void placeHourglass() {
        hourGlass.setVisible(true);
        startHourGlass();
        countDown.setVisible(true);
        startCount(180);
    }

    /**
     * Stops current countdown and restarts with a fresh 180-second timer
     */

    public void flipHourglass() {
        this.timeline.stop();
        startCount(180);
    }

    /**
     * Handles the action when button is clicked
     * if player's hand is empty, it requests gui to draw a component
     *
     * @param mouseEvent triggers action
     */

    @FXML
    private void drawComponent(MouseEvent mouseEvent) {
        if (componentPane.getChildren().isEmpty()) {
            if (mouseEvent.getClickCount() == 1 && mouseEvent.getButton() == MouseButton.PRIMARY) {
                gui.drawComponent();
                Component component = gui.getComponentInHand();
                if (!component.isEmpty()) {
                    createComponent(null);
                }
            }
        }
    }

    /**
     * Handles the action when button is clicked
     * if player has a component, it requests gui to reject a component
     *
     * @param mouseEvent triggers action
     */

    @FXML
    private void rejectComponent(MouseEvent mouseEvent) {
        if (componentPane.getChildren() != null) {
            if (mouseEvent.getClickCount() == 1 && mouseEvent.getButton() == MouseButton.PRIMARY) {
                Component component = gui.getComponentInHand();
                gui.returnComponent();
                componentPane.getChildren().clear();
                putComponentOnPool(component);
                }
        }
    }

    /**
     * Handles the action when button is clicked
     * Displays a confirmation dialog to the user before calling the GUI to end the construction phase.
     *
     * @param mouseEvent triggers action
     */
    @FXML
    private void endConstructionPhase(MouseEvent mouseEvent) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("End Building");
        alert.setHeaderText("Do you want end phase, you can't modify your ship after click");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            gui.handleEndConstruction();
            EndPhase.setDisable(true);
        }
    }

    /**
     * * Handles the action when button is clicked
     * Displays a confirmation dialog to the user
     *
     * @param mouseEvent triggers action
     */
    @FXML
    private void FlipHourGlass(MouseEvent mouseEvent) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        if (time == 0) {
            alert.setTitle("Flip hour glass");
            alert.setHeaderText("Do you want flip hour glass");
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                gui.revertGlass();
            }
        } else {
            alert.setTitle("Flip hour glass");
            alert.setHeaderText("You still have to wait [" + time + " sec] before reverting the hourglass. ");
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
            }
        }
    }

    /**
     * Initializes the countdown Label
     */
    private void initialCountDown() {
        StackPane.setAlignment(count, javafx.geometry.Pos.CENTER);
        countDown.getChildren().add(count);
    }

    /**
     * Starts a countdown timer and count label is updated every second.
     *
     * @param seconds The duration of the countdown in seconds.
     */
    private void startCount(int seconds) {
        this.time = seconds;
        updateLabelCount();
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            time--;
            updateLabelCount();
            if (time == 0) {
                timeline.stop();
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    /**
     * Updates the text of the count label
     */
    private void updateLabelCount() {
        if (count != null) {
            int minute = time / 60;
            int seconds = time % 60;
            String timeString = String.format("%02d:%02d", minute, seconds);
            Platform.runLater(() -> count.setText(timeString));
        }
    }

    /**
     * Initializes the componentPool
     */
    private void initialComponentPool() {
        revealedComponentPool.getChildren().clear();
        int row = revealedComponentPool.getRowCount();
        int col = revealedComponentPool.getColumnCount();
        for (int i = 0; i < col; i++) {
            ColumnConstraints colConstraints = new ColumnConstraints();
            colConstraints.setPercentWidth(100.0 / col);
        }

        for (int i = 0; i < row; i++) {
            RowConstraints rowConstraints = new RowConstraints();
            rowConstraints.setPercentHeight(100.0 / row);
        }
        for (int i = 0; i < row; i++) {
            for (int j = 0; j < col; j++) {
                Pane pane = createCell();
                pane.prefWidthProperty().bind(revealedComponentPool.widthProperty().divide(col));
                pane.prefHeightProperty().bind(revealedComponentPool.heightProperty().divide(row));
                revealedComponentPool.add(pane, j, i);
            }
        }
    }

    /**
     * Creates and configures a single pane
     *
     * @return The newly created and configured cell
     */
    public Pane createCell() {
        Pane pane = new Pane();
        pane.setMaxSize(80, 80);
        pane.setMinSize(80, 80);
        pane.getStyleClass().add("component-cell");
        pane.setOnMouseClicked(mouseEvent -> {
            if (!pane.getChildren().isEmpty() && componentPane.getChildren().isEmpty()) {
                if (mouseEvent.getClickCount() == 2 && mouseEvent.getButton() == MouseButton.PRIMARY) {
                    ComponentView view = (ComponentView) pane.getChildren().getFirst();
                    this.componentView = view;
                    gui.getRevealedComponent(componentView.getComponent().getUid());
                    Component component = gui.getComponentInHand();
                    if(!component.isEmpty()){
                        selectedComponent.set(component);
                        Platform.runLater(() -> {
                            view.bindComponentViewToContainer(pane);
                        });
                        componentPane.getChildren().add(view);
                        revealedComponentList.remove(component);
                        pane.getChildren().clear();
                        if (!componentPane.getChildren().isEmpty()) {
                            view.setComponent(selectedComponent.get());
                        }
                    }

                }
            }
        });
        return pane;
    }

    /**
     * Adds a componentView to first available cell in the component pool
     *
     * @param componentView model to be added in component pool
     */
    private void addComponentViewInPool(ComponentView componentView) {
        int row = revealedComponentPool.getRowCount();
        int col = revealedComponentPool.getColumnCount();

        for (int i = 0; i < row; i++) {
            for (int j = 0; j < col; j++) {
                Pane pane = (Pane) findPane(i, j);
                if (pane != null && pane.getChildren().isEmpty()) {
                    pane.getChildren().add(componentView);
                    revealedComponentList.put(componentView.getComponent(), pane);
                    componentView.bindComponentViewToContainer(pane);
                    return;
                }
            }
        }
    }

    /**
     * Finds and returns a pane
     *
     * @param row indicates row of pane
     * @param col indicates col of pane
     * @return the node with [row col] coordinates, or null if it isn't present
     */
    private Node findPane(int row, int col) {
        Node result = null;
        for (Node node : revealedComponentPool.getChildren()) {
            int indexR = GridPane.getRowIndex(node);
            int indexC = GridPane.getColumnIndex(node);
            if (indexC == col && indexR == row) {
                result = node;
                return result;
            }
        }
        return result;
    }

    /**
     * Updates component in player's hand
     *
     * @param view model to be created
     */
    public void updateHand(ComponentView view) {
        if (componentPane.getChildren().isEmpty())
            createComponent(view);
    }

    /**
     * Creates a ComponentView for a component
     *
     * @param previousView An optional `ComponentView` to copy the rotation from
     */
    private void createComponent(ComponentView previousView) {
        componentPane.getChildren().clear();
        Component component = gui.getComponentInHand();
        ComponentView view = componentPool.getComponentViewList().get(component);
        selectedComponent.set(component);
        this.componentView = view;

        if (previousView != null)
            view.setRotate(previousView.getRotate());

        Platform.runLater(() -> {
            view.bindComponentViewToContainer(componentPane);
        });

        componentPane.getChildren().add(view);
    }

    /**
     * Updates component pool
     * Removes component that no longer and adds new revealed components
     *
     * @param newRevealedList a list of component to be revealed in component pool
     */
    public synchronized void updateRevealedComponents(List<Component> newRevealedList) {

        List<Component> componentToRemove=new ArrayList<>();

        for(Component component:revealedComponentList.keySet()){
            if(!newRevealedList.contains(component)){
                componentToRemove.add(component);
            }
        }

        for(Component component: componentToRemove){
            Pane pane=revealedComponentList.get(component);
            if(pane!=null){
                pane.getChildren().clear();
            }
            revealedComponentList.remove(component);
        }

        for (Component component : newRevealedList) {
            if (!revealedComponentList.containsKey(component)) {
                ComponentView view = componentPool.getComponentViewList().get(component);
                addComponentViewInPool(view);
            }
        }

        refreshComponentPool();
    }

    /**
     * Refreshes the visual display of the componentPool
     */

    private void refreshComponentPool() {
        for (Node node : revealedComponentPool.getChildren()) {
            if (node instanceof Pane cell) {
                if (!cell.getChildren().isEmpty()) {
                    cell.getChildren().clear();
                }
            }
        }

        for (Component component : revealedComponentList.keySet()) {
            Pane pane = revealedComponentList.get(component);
            ComponentView view = componentPool.getComponentViewList().get(component);
            pane.getChildren().add(view);
            view.bindComponentViewToContainer(pane);
            view.updateVisualRotation(component);
        }
    }

    /**
     * Removes a component from the player's hand(Component Pane)
     *
     * @param component model to be removed from the hand display.
     */
    public void putComponentOnPool(Component component) {
        if (selectedComponent.get() == component) {
            selectedComponent.set(new Empty());
            componentPane.getChildren().clear();
            componentView = null;
        } else {
            componentPane.getChildren().clear();
            componentView = null;
        }
    }

    /**
     * Clears the player's hand (`componentPane`) and the `selectedComponent` property
     * after a component has been successfully placed on the shipboard.
     * Also triggers a refresh of the `componentPool` to update its state.
     *
     * @param component The `Component` that was placed on the shipboard.
     */
    public void putOnShipBoard(Component component) {
        Platform.runLater(() -> {
            selectedComponent.set(null);
            componentPane.getChildren().clear();
            componentView = null;
            refreshComponentPool();
        });

    }

    /**
     * Starts the hourglass animation
     */

    private void startHourGlass() {
        Image gif = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/HourGlass.gif")));
        ImageView hourGlass = new ImageView(gif);
        hourGlass.fitHeightProperty().bind(this.hourGlass.heightProperty());
        hourGlass.fitWidthProperty().bind(this.hourGlass.widthProperty());
        hourGlass.setPreserveRatio(true);
        this.hourGlass.getChildren().clear();
        this.hourGlass.getChildren().add(hourGlass);
    }


    public Component getSelectedComponent() {
        return selectedComponent.get();
    }

    public ObjectProperty<Component> selectedComponentProperty() {
        return selectedComponent;
    }

    public Map<Component, ComponentView> getComponentViewMap() {
        return componentViewMap;
    }

    public void setSelectedUid(Component selectedComponent) {
        this.selectedUid = selectedComponent.getUid();
    }

    public int getSelectedUid(){
        return selectedUid;
    }
}
