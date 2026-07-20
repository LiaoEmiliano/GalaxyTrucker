package it.polimi.ingsw.view.gui;

import it.polimi.ingsw.model.Shipboard;
import it.polimi.ingsw.model.components.Cabin;
import it.polimi.ingsw.model.components.Component;
import it.polimi.ingsw.model.components.StartingCabin;
import it.polimi.ingsw.visitors.SpecialComponentVisitor;
import it.polimi.ingsw.enums.AlienType;
import it.polimi.ingsw.view.gui.builder.ShipBoardBuilder;
import it.polimi.ingsw.view.gui.componentGui.ComponentPool;
import it.polimi.ingsw.view.gui.componentGui.ComponentView;
import it.polimi.ingsw.view.gui.componentGui.SupportView;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.animation.ScaleTransition;
import javafx.util.Duration;
import javafx.application.Platform;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * CabinView - Cabin management interface for managing astronauts and aliens
 */
public class CabinView extends BorderPane {
    
    // FXML UI components
    @FXML private GridPane shipboardContainer;
    @FXML private Label selectedComponentName;
    @FXML private Label selectedComponentDetails;
    @FXML private Label totalAstronautsInfo;
    @FXML private Label totalAliensInfo;
    @FXML private Label remainingToRemoveLabel;
    @FXML private Button finishButton;
    
    // Core components
    private GUI gui;
    private Shipboard shipboard;
    private ShipBoardBuilder shipBoardBuilder;
    private ComponentPool componentPool;
    private SupportView supportView;
    private Map<Integer, Integer> choiceMap;
    private int remainingToRemove;
    private Dialog<Void> currentCabinDialog;
    private Component currentlySelectedComponent; // Track currently selected component
    private boolean dialogClosedProgrammatically = false; // Flag to track programmatic close

    /**
     * Constructor for CabinView
     * @param shipBoard shipboard
     * @param gui GUI instance
     * @param componentPool component pool
     * @param supportView support view
     * @param remainingToRemove number of crew members to remove
     */
    public CabinView(Shipboard shipBoard, GUI gui, ComponentPool componentPool, SupportView supportView, int remainingToRemove) {
        this.gui = gui;
        this.shipboard = shipBoard;
        this.componentPool = componentPool;
        this.supportView = supportView;
        this.remainingToRemove = remainingToRemove;
        this.choiceMap = new HashMap<Integer, Integer>();
        loadFXML();
        setupShipboard();
        setupEventHandlers();
        setupComponentClickHandlers();
        updateCabinStats();
    }

    /**
     * Load FXML file
     */
    private void loadFXML() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cabinView.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        try {
            loader.load();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load FXML: " + e.getMessage(), e);
        }
    }

    /**
     * Setup shipboard area
     */
    private void setupShipboard() {
        int level = gui.getLevel();
        this.shipBoardBuilder = new ShipBoardBuilder(shipboard, supportView, gui, componentPool, level);
        shipBoardBuilder.refreshBoardView(shipboard);

        shipboardContainer.getChildren().clear();
        shipboardContainer.getChildren().add(shipBoardBuilder);
    }

    /**
     * Setup event handlers
     */
    private void setupEventHandlers() {
        finishButton.setOnAction(e -> handleFinishButton());
    }

    private void handleFinishButton() {
        if (remainingToRemove > 0 && shipboard.getTotalAstronauts() != 0) {
            int totalCrewMembers = shipboard.getTotalAstronauts();
            if (totalCrewMembers > 0) {
                showErrorMessage("You still need to remove " + remainingToRemove + " crew member(s)!");
            }else{
                shipBoardBuilder.getChildren().forEach(node -> {
                    if (node instanceof ComponentView componentView) {
                        componentView.setOnMouseClicked(null);
                        componentView.setOnMouseEntered(null);
                        componentView.setOnMouseExited(null);
                    }
                });

                gui.finishCabinManage(choiceMap);
            }
            return;
        }
        shipBoardBuilder.getChildren().forEach(node -> {
            if (node instanceof ComponentView componentView) {
                componentView.setOnMouseClicked(null);
                componentView.setOnMouseEntered(null);
                componentView.setOnMouseExited(null);
            }
        });
        gui.finishCabinManage(choiceMap);
    }

    private void showErrorMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Cannot Finish");
        alert.setHeaderText("Action Required");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void setupComponentClickHandlers() {
        Platform.runLater(() -> {
            addClickHandlersToShipboard();
        });
    }

    private void addClickHandlersToShipboard() {
        if (shipBoardBuilder != null) {
            addClickHandlerToPane(shipBoardBuilder);
        }
    }

    private void addClickHandlerToPane(Pane pane) {
        pane.getChildren().forEach(node -> {
            if (node instanceof ComponentView componentView) {
                // Clear any existing handlers to prevent duplicates
                componentView.setOnMouseClicked(null);
                componentView.setOnMouseEntered(null);
                componentView.setOnMouseExited(null);
                
                // Set our handlers
                componentView.setOnMouseClicked(event -> handleComponentClick(componentView, event));
                componentView.setOnMouseEntered(e -> addHoverEffect(componentView));
                componentView.setOnMouseExited(e -> removeHoverEffect(componentView));
            } else if (node instanceof Pane) {
                addClickHandlerToPane((Pane) node);
            }
        });
    }

    private void addHoverEffect(ComponentView componentView) {
        DropShadow hover = new DropShadow();
        hover.setColor(Color.LIGHTBLUE);
        hover.setRadius(8);
        componentView.setEffect(hover);
    }

    private void removeHoverEffect(ComponentView componentView) {
        componentView.setEffect(null);
    }

    private void handleComponentClick(ComponentView componentView, MouseEvent event) {
        Component component = componentView.getComponent();
        
        // Track the currently selected component
        currentlySelectedComponent = component;

        updateSelectedComponentInfo(component);

        if (component instanceof Cabin cabin) {
            handleCabinClick(cabin);
        }
        
        addClickAnimation(componentView);

        System.out.println("Clicked on: " + component.getName() + " at position (" + 
                          event.getX() + ", " + event.getY() + ")");
    }

    private void updateSelectedComponentInfo(Component component) {
        selectedComponentName.setText(component.getName());
        selectedComponentName.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        String details = "Type: " + component.getClass().getSimpleName();
        if (component instanceof Cabin cabin) {
            // Get the actual current cabin object for accurate information
            int cabinPosition = getCabinPosition(cabin);
            if (cabinPosition != -1) {
                SpecialComponentVisitor visitor = shipboard.getSpecialComponents();
                ArrayList<Cabin> currentCabins = visitor.getCabins();
                Cabin currentCabin = currentCabins.get(cabinPosition);

                details += "\nAstronauts: " + currentCabin.getNumAstronauts();
                details += "\nAlien Present: " + (currentCabin.isAlienPresent() ? currentCabin.getAlienType().color : "None");
                if (currentCabin instanceof StartingCabin) {
                    details += "\n(Starting Cabin - No aliens allowed)";
                }
            } else {
                // Fallback to passed cabin if position not found
                System.err.println("Warning: Could not find cabin position in updateSelectedComponentInfo, using passed cabin");
                details += "\nAstronauts: " + cabin.getNumAstronauts();
                details += "\nAlien Present: " + (cabin.isAlienPresent() ? cabin.getAlienType().color : "None");
                if (cabin instanceof StartingCabin) {
                    details += "\n(Starting Cabin - No aliens allowed)";
                }
            }
            details += "\nClick for management options";
        }
        
        selectedComponentDetails.setText(details);
        selectedComponentDetails.setStyle("-fx-text-fill: #333333;");
    }

    private void addClickAnimation(ComponentView componentView) {
        DropShadow glow = new DropShadow();
        glow.setColor(Color.LIGHTBLUE);
        glow.setRadius(10);
        componentView.setEffect(glow);
        
        ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(150), componentView);
        scaleTransition.setFromX(1.0);
        scaleTransition.setFromY(1.0);
        scaleTransition.setToX(1.05);
        scaleTransition.setToY(1.05);
        scaleTransition.setAutoReverse(true);
        scaleTransition.setCycleCount(2);
        scaleTransition.play();
    }

    private void handleCabinClick(Cabin cabin) {
        if (currentCabinDialog != null && currentCabinDialog.isShowing()) {
            currentCabinDialog.close();
        }
        
        showCabinManagementDialog(cabin);
        updateCabinStats();
    }

    private void showCabinManagementDialog(Cabin cabin) {
        currentCabinDialog = new Dialog<>();
        currentCabinDialog.setTitle("Cabin Management");
        currentCabinDialog.setHeaderText("Managing " + (cabin instanceof StartingCabin ? "Starting Cabin" : "Cabin"));
        
        currentCabinDialog.setResizable(true);
        
        VBox mainContent = createCabinDialogContent(cabin);
        
        currentCabinDialog.getDialogPane().setContent(mainContent);
        currentCabinDialog.getDialogPane().setPrefSize(480, 380);
        
        currentCabinDialog.getDialogPane().getButtonTypes().addAll(ButtonType.CLOSE);
        
        Button closeButton = (Button) currentCabinDialog.getDialogPane().lookupButton(ButtonType.CLOSE);
        closeButton.setText("Close");
        closeButton.setOnAction(e -> {
            dialogClosedProgrammatically = true; // Mark as programmatic close
            currentCabinDialog.close();
        });
        
        currentCabinDialog.setOnHidden(e -> {
            currentCabinDialog = null;
            dialogClosedProgrammatically = false; // Reset flag
        });
        
        // Only prevent window close via X button, but allow programmatic closing
        currentCabinDialog.setOnCloseRequest(e -> {
            // Check if this is a programmatic close (flagged) or X button close
            if (!dialogClosedProgrammatically) {
                e.consume(); // Prevent X button close
            }
            // Allow programmatic close (from Close button) to proceed
        });
        
        currentCabinDialog.show();
    }

    private VBox createCabinDialogContent(Cabin cabin) {
        // Get the actual current cabin object
        int cabinPosition = getCabinPosition(cabin);
        if (cabinPosition == -1) {
            // Fallback to passed cabin if position not found
            System.err.println("Warning: Could not find cabin position in createCabinDialogContent, using passed cabin");
        } else {
            SpecialComponentVisitor visitor = shipboard.getSpecialComponents();
            ArrayList<Cabin> currentCabins = visitor.getCabins();
            cabin = currentCabins.get(cabinPosition); // Use the actual current cabin
        }
        
        VBox mainContent = new VBox(15);
        mainContent.setStyle("-fx-padding: 20;");
        
        Label cabinInfoLabel = new Label("Cabin Information:");
        cabinInfoLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        Label typeLabel = new Label("Type: " + (cabin instanceof StartingCabin ? "Starting Cabin" : "Regular Cabin"));
        Label astronautsLabel = new Label("Astronauts: " + cabin.getNumAstronauts());
        Label alienLabel = new Label("Alien: " + (cabin.isAlienPresent() ? cabin.getAlienType().color : "None"));

        Label currentCrewLabel = new Label("Current Crew:");
        currentCrewLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 0 5 0;");
        
        VBox currentCrewPanel = createCurrentCrewPanel(cabin);
        
        HBox buttonPanel = createCabinButtonPanel(cabin);
        
        mainContent.getChildren().addAll(
            cabinInfoLabel,
            typeLabel, 
            astronautsLabel,
            alienLabel,
            currentCrewLabel,
            currentCrewPanel,
            buttonPanel
        );
        
        return mainContent;
    }

    private VBox createCurrentCrewPanel(Cabin cabin) {
        VBox panel = new VBox(5);
        panel.setStyle("-fx-background-color: #f8f8f8; -fx-padding: 10; -fx-border-radius: 3; -fx-max-height: 100;");
        
        int totalCrew = cabin.getNumAstronauts() + (cabin.isAlienPresent() ? 1 : 0);

        if (totalCrew == 0) {
            Label emptyLabel = new Label("No crew members");
            emptyLabel.setStyle("-fx-text-fill: #666666; -fx-font-style: italic;");
            panel.getChildren().add(emptyLabel);
        } else {
            if (cabin.getNumAstronauts() > 0) {
                HBox astronautRow = new HBox(10);
                astronautRow.setStyle("-fx-alignment: center-left;");
                
                javafx.scene.shape.Circle astronautIndicator = new javafx.scene.shape.Circle(6);
                astronautIndicator.setFill(Color.LIGHTBLUE);
                astronautIndicator.setStroke(Color.BLACK);
                astronautIndicator.setStrokeWidth(1);
                
                Label astronautLabel = new Label("Astronauts: " + cabin.getNumAstronauts());
                astronautLabel.setStyle("-fx-font-size: 11px;");
                
                astronautRow.getChildren().addAll(astronautIndicator, astronautLabel);
                panel.getChildren().add(astronautRow);
            }
            
            if (cabin.isAlienPresent()) {
                HBox alienRow = new HBox(10);
                alienRow.setStyle("-fx-alignment: center-left;");
                
                javafx.scene.shape.Circle alienIndicator = new javafx.scene.shape.Circle(6);
                alienIndicator.setFill(getColorForAlien(cabin.getAlienType()));
                alienIndicator.setStroke(Color.BLACK);
                alienIndicator.setStrokeWidth(1);
                
                Label alienLabel = new Label("Alien: " + cabin.getAlienType().color);
                alienLabel.setStyle("-fx-font-size: 11px;");
                
                alienRow.getChildren().addAll(alienIndicator, alienLabel);
                panel.getChildren().add(alienRow);
            }
        }
        
        return panel;
    }

    private HBox createCabinButtonPanel(Cabin cabin) {
        HBox buttonPanel = new HBox(10);
        buttonPanel.setStyle("-fx-alignment: center; -fx-padding: 15 0 0 0;");
        
        Button reduceButton = new Button("Reduce Crew Member");
        reduceButton.setPrefWidth(200);
        reduceButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
        reduceButton.setOnAction(e -> handleReduceCrew(cabin));
        
        // Check if we can reduce from this cabin
        boolean canReduce = (cabin.getNumAstronauts() > 0 || cabin.isAlienPresent()) && remainingToRemove > 0;

        if (!canReduce) {
            reduceButton.setDisable(true);
            if (cabin.getNumAstronauts() == 0 && !cabin.isAlienPresent()) {
                reduceButton.setText("No Crew Members");
            } else if (remainingToRemove == 0) {
                reduceButton.setText("Nothing to Remove");
            }
        }
        
        buttonPanel.getChildren().add(reduceButton);
        return buttonPanel;
    }

    /**
     * Get the position of a cabin in the shipboard's cabin ArrayList
     */
    private int getCabinPosition(Cabin targetCabin) {
        // Always get the current cabin list from SpecialComponentVisitor to ensure consistency
        SpecialComponentVisitor visitor = shipboard.getSpecialComponents();
        ArrayList<Cabin> currentCabins = visitor.getCabins();

        for (int i = 0; i < currentCabins.size(); i++) {
            Cabin cabin = currentCabins.get(i);
            // Compare by position since cabins might not have equals method
            if (cabin.getRow() == targetCabin.getRow() && cabin.getCol() == targetCabin.getCol()) {
                return i;
            }
        }
        
        return -1; // Should never happen
    }

    /**
     * Handle reducing crew member from cabin (either astronaut or alien)
     */
    private void handleReduceCrew(Cabin clickedCabin) {
        if (remainingToRemove <= 0) {
            return;
        }
        
        int cabinPosition = getCabinPosition(clickedCabin);
        if (cabinPosition == -1) {
            System.err.println("Could not find cabin position!");
            return;
        }
        
        // Get the actual cabin from the current list to ensure we work with the right object
        SpecialComponentVisitor visitor = shipboard.getSpecialComponents();
        ArrayList<Cabin> currentCabins = visitor.getCabins();
        Cabin actualCabin = currentCabins.get(cabinPosition);

        boolean removed = false;
        
        // Try to remove astronaut first, then alien
        if (actualCabin.getNumAstronauts() > 0) {
            actualCabin.loseAstronaut(1);
            removed = true;
            System.out.println("Removed 1 astronaut from cabin at position " + cabinPosition);
        } else if (actualCabin.isAlienPresent()) {
            actualCabin.setAlienPresence(AlienType.None);
            removed = true;
            System.out.println("Removed alien from cabin at position " + cabinPosition);
        }
        
        if (removed) {
            // Track this choice in choiceMap
            if (choiceMap.containsKey(cabinPosition)) {
                choiceMap.compute(cabinPosition, (k, currentCount) -> currentCount + 1);
            } else {
                choiceMap.put(cabinPosition, 1);
            }
            
            remainingToRemove--;
            
            // Refresh dialog with the clicked cabin (for UI purposes)
            refreshCabinDialog(clickedCabin);
            updateCabinStats();
            
            // Also refresh the selected component info if it's a cabin
            if (currentlySelectedComponent instanceof Cabin) {
                updateSelectedComponentInfo(currentlySelectedComponent);
            }
        }
    }

    private void refreshCabinDialog(Cabin cabin) {
        if (currentCabinDialog != null && currentCabinDialog.isShowing()) {
            // Always get the most current cabin object for refresh
            int cabinPosition = getCabinPosition(cabin);
            if (cabinPosition != -1) {
                SpecialComponentVisitor visitor = shipboard.getSpecialComponents();
                ArrayList<Cabin> currentCabins = visitor.getCabins();
                Cabin currentCabin = currentCabins.get(cabinPosition);
                VBox mainContent = createCabinDialogContent(currentCabin);
                currentCabinDialog.getDialogPane().setContent(mainContent);
            } else {
                System.err.println("Warning: Could not find cabin position during refresh");
                VBox mainContent = createCabinDialogContent(cabin);
                currentCabinDialog.getDialogPane().setContent(mainContent);
            }
        }
    }

    private void updateCabinStats() {
        if (shipboard == null) return;
        
        int totalAstronauts = getTotalAstronauts();
        totalAstronautsInfo.setText("Total astronauts: " + totalAstronauts);

        int totalAliens = getTotalAliens();
        totalAliensInfo.setText("Total aliens: " + totalAliens);

        remainingToRemoveLabel.setText(String.valueOf(remainingToRemove));

        updateFinishButtonState(totalAstronauts, totalAliens);
    }

    private void updateFinishButtonState(int totalAstronauts, int totalAliens) {
        boolean canFinish = true;
        String buttonText = "Finish Management";
        String buttonStyle = "-fx-background-color: #45b7d1; -fx-text-fill: white; -fx-font-size: 14px;";
        
        if (remainingToRemove > 0) {
            int totalCrewMembers = totalAstronauts + totalAliens;
            if (totalCrewMembers > 0) {
                canFinish = false;
                buttonText = "Remove " + remainingToRemove + " More";
                buttonStyle = "-fx-background-color: #f44336; -fx-text-fill: white; -fx-font-size: 14px;";
            }
        }
        
        finishButton.setDisable(!canFinish);
        finishButton.setText(buttonText);
        finishButton.setStyle(buttonStyle);
    }

    private int getTotalAstronauts() {
        return shipboard.getTotalAstronauts();
    }

    private int getTotalAliens() {
        SpecialComponentVisitor visitor = shipboard.getSpecialComponents();
        ArrayList<Cabin> cabins = visitor.getCabins();
        int total = 0;
        for (Cabin cabin : cabins) {
            if (cabin.isAlienPresent()) {
                total++;
            }
        }
        return total;
    }

    private Color getColorForAlien(AlienType alienType) {
        return switch (alienType) {
            case Power -> Color.HOTPINK;
            case Speed -> Color.BROWN;
            case None -> Color.LIGHTGRAY;
            default -> Color.GRAY;
        };
    }
}

