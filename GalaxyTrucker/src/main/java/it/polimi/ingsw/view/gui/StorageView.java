package it.polimi.ingsw.view.gui;

import it.polimi.ingsw.model.Good;
import it.polimi.ingsw.model.Shipboard;
import it.polimi.ingsw.model.components.Component;
import it.polimi.ingsw.model.components.Storage;
import it.polimi.ingsw.visitors.ShipStatsVisitor;
import it.polimi.ingsw.enums.GoodColour;
import it.polimi.ingsw.view.gui.builder.ShipBoardBuilder;
import it.polimi.ingsw.view.gui.componentGui.ComponentPool;
import it.polimi.ingsw.view.gui.componentGui.ComponentView;
import it.polimi.ingsw.view.gui.componentGui.SupportView;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.animation.ScaleTransition;
import javafx.util.Duration;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

/**
 * StorageView - Simplified storage management interface
 * Direct shipboard manipulation with improved dialog layout
 */
public class StorageView extends BorderPane {
    
    // FXML UI components
    @FXML private GridPane shipboardContainer;
    @FXML private Label selectedComponentName;
    @FXML private Label selectedComponentDetails;
    @FXML private Label availableRedSpacesInfo;
    @FXML private Label availableOtherSpacesInfo;
    @FXML private VBox remainingGoodsPanel;
    @FXML private Button finishButton;
    
    // Core components
    private GUI gui;
    private Shipboard shipboard;
    private ShipBoardBuilder shipBoardBuilder;
    private ComponentPool componentPool;
    private SupportView supportView;

    // Simple state management
    private ArrayList<Good> remainingGoods;
    private int selectedGoodIndex = 0;
    private Dialog<Void> currentStorageDialog;

    /**
     * Constructor
     */
    public StorageView(Shipboard shipBoard, GUI gui, ComponentPool componentPool, SupportView supportView, ArrayList<Good> goods) {
        this.gui = gui;
        this.shipboard = shipBoard;
        this.componentPool = componentPool;
        this.supportView = supportView;
        this.remainingGoods = new ArrayList<>(goods);
        
        loadFXML();
        setupShipboard();
        setupEventHandlers();
        setupComponentClickHandlers();
        refreshUI();
    }

    /**
     * Load FXML file
     */
    private void loadFXML() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/storageView.fxml"));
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
        finishButton.setOnAction(e -> {
            // Generate goodsMap from final shipboard state
            Map<Integer, ArrayList<Integer>> finalGoodsMap = generateGoodsMap();

            shipBoardBuilder.getChildren().forEach(node -> {
                if (node instanceof ComponentView componentView) {

                    // Clear previous handlers
                    componentView.setOnMouseClicked(null);

                    componentView.setOnMouseClicked(event -> {
                        handleComponentClick(componentView, event);
                    });

                    componentView.setOnMouseEntered(null);
                    componentView.setOnMouseExited(null);
                } else if (node instanceof Pane) {
                    addClickHandlerToPane((Pane) node);
                }
            });

            gui.finishGoodManage(finalGoodsMap);
        });
    }

    /**
     * Generate goodsMap from current shipboard state
     */
    private Map<Integer, ArrayList<Integer>> generateGoodsMap() {
        Map<Integer, ArrayList<Integer>> goodsMap = new HashMap<>();
        
        for (Storage storage : shipboard.getAllStorages()) {
            goodsMap.put(storage.getUid(), new ArrayList<>());
            for(Good good : storage.getContents()){
                goodsMap.get(storage.getUid()).add(good.getValue());
            }
        }
        
        System.out.println("Generated goodsMap with " + goodsMap.size() + " storages");
        return goodsMap;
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
            if (node instanceof ComponentView) {
                ComponentView componentView = (ComponentView) node;
                
                // Clear previous handlers
                componentView.setOnMouseClicked(null);
                
                componentView.setOnMouseClicked(event -> {
                    handleComponentClick(componentView, event);
                });
                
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
        updateSelectedComponentInfo(component);

        if (component instanceof Storage storage) {
            // Find the actual storage from shipboard
            Storage actualStorage = findStorageInShipboard(storage);
            if (actualStorage != null) {
                handleStorageClick(actualStorage);
            }
        }
        
        addClickAnimation(componentView);
    }

    /**
     * Find the actual storage object in shipboard by position
     */
    private Storage findStorageInShipboard(Storage targetStorage) {
        for (Storage storage : shipboard.getAllStorages()) {
            if (storage.getRow() == targetStorage.getRow() && 
                storage.getCol() == targetStorage.getCol()) {
                return storage;
            }
        }
        return null;
    }

    private void updateSelectedComponentInfo(Component component) {
        selectedComponentName.setText(component.getName());
        selectedComponentName.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        String details = "Type: " + component.getClass().getSimpleName();
        if (component instanceof Storage storage) {
            // Find actual storage for accurate info
            Storage actualStorage = findStorageInShipboard(storage);
            if (actualStorage != null) {
                details += "\nColor: " + actualStorage.getColor().name();
                details += "\nAvailable Space: " + actualStorage.getAvailableSpace();
                details += "\nStored Goods: " + actualStorage.getContents().size();
                details += "\nClick for management options";
            }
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

    private void handleStorageClick(Storage storage) {
        if (currentStorageDialog != null && currentStorageDialog.isShowing()) {
            currentStorageDialog.close();
        }
        
        showStorageManagementDialog(storage);
    }

    private void showStorageManagementDialog(Storage storage) {
        selectedGoodIndex = 0;
        
        currentStorageDialog = new Dialog<>();
        currentStorageDialog.setTitle("Storage Management");
        currentStorageDialog.setHeaderText("Managing " + storage.getColor().name() + " Storage");
        currentStorageDialog.setResizable(true);
        
        VBox mainContent = createStorageDialogContent(storage);
        StackPane rootPane = new StackPane(mainContent);
        
        currentStorageDialog.getDialogPane().setContent(rootPane);
        currentStorageDialog.getDialogPane().setPrefSize(600, 650); // Slightly wider for left-right layout
        
        currentStorageDialog.getDialogPane().getButtonTypes().addAll(ButtonType.CLOSE);
        Button closeButton = (Button) currentStorageDialog.getDialogPane().lookupButton(ButtonType.CLOSE);
        closeButton.setText("Close");
        closeButton.setOnAction(e -> {
            if (currentStorageDialog != null) {
                currentStorageDialog.close();
            }
        });
        
        currentStorageDialog.setOnHidden(e -> {
            currentStorageDialog = null;
            refreshUI(); // Refresh main UI when dialog closes
        });
        
        currentStorageDialog.show();
    }

    private VBox createStorageDialogContent(Storage storage) {
        VBox mainContent = new VBox(15);
        mainContent.setStyle("-fx-padding: 20;");
        
        // Upper section: Left-Right layout
        HBox upperSection = new HBox(20);
        upperSection.setStyle("-fx-alignment: top-left;");
        
        // Left side: Storage Information
        VBox leftSection = createStorageInfoSection(storage);
        leftSection.setPrefWidth(250);
        
        // Right side: Current Goods with ScrollPane
        VBox rightSection = createCurrentGoodsSection(storage);
        rightSection.setPrefWidth(280);
        
        upperSection.getChildren().addAll(leftSection, rightSection);
        
        // Lower section: Good Selector (unchanged)
        VBox goodSelectorSection = createGoodSelectorSection(storage);
        
        // Buttons (always at bottom)
        HBox buttonPanel = createStorageButtonPanel(storage);
        
        mainContent.getChildren().addAll(
            upperSection,
            new Separator(),
            goodSelectorSection,
            buttonPanel
        );
        
        return mainContent;
    }

    private VBox createStorageInfoSection(Storage storage) {
        VBox infoSection = new VBox(10);
        infoSection.setStyle(
            "-fx-background-color: #f0f8ff; " +
            "-fx-padding: 15; " +
            "-fx-border-radius: 8; " +
            "-fx-background-radius: 8; " +
            "-fx-border-color: #4a90e2; " +
            "-fx-border-width: 1;"
        );
        
        Label sectionTitle = new Label("Storage Information");
        sectionTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        Label colorLabel = new Label("Color: " + storage.getColor().name());
        colorLabel.setStyle("-fx-font-size: 12px;");
        
        Label spaceLabel = new Label("Available Space: " + storage.getAvailableSpace());
        spaceLabel.setStyle("-fx-font-size: 12px;");
        
        Label totalSpaceLabel = new Label("Total Capacity: " + (storage.getAvailableSpace() + storage.getContents().size()));
        totalSpaceLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #666666;");
        
        Label positionLabel = new Label("Position: (" + storage.getRow() + ", " + storage.getCol() + ")");
        positionLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #888888;");
        
        infoSection.getChildren().addAll(
            sectionTitle,
            colorLabel,
            spaceLabel,
            totalSpaceLabel,
            positionLabel
        );
        
        return infoSection;
    }

    private VBox createCurrentGoodsSection(Storage storage) {
        VBox goodsSection = new VBox(10);
        goodsSection.setStyle(
            "-fx-background-color: #f8f8ff; " +
            "-fx-padding: 15; " +
            "-fx-border-radius: 8; " +
            "-fx-background-radius: 8; " +
            "-fx-border-color: #9370db; " +
            "-fx-border-width: 1;"
        );
        
        Label sectionTitle = new Label("Current Goods");
        sectionTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        VBox currentGoodsPanel = createCurrentGoodsPanel(storage);
        ScrollPane goodsScrollPane = new ScrollPane(currentGoodsPanel);
        goodsScrollPane.setFitToWidth(true);
        goodsScrollPane.setFitToHeight(false);
        goodsScrollPane.setMaxHeight(150); // Increased height for better viewing
        goodsScrollPane.setStyle("-fx-background-color: transparent;");
        goodsScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        goodsScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        
        goodsSection.getChildren().addAll(sectionTitle, goodsScrollPane);
        
        return goodsSection;
    }

    private VBox createGoodSelectorSection(Storage storage) {
        VBox selectorSection = new VBox(10);
        selectorSection.setStyle(
            "-fx-background-color: #e8f4fd; " +
            "-fx-padding: 15; " +
            "-fx-border-radius: 8; " +
            "-fx-background-radius: 8; " +
            "-fx-border-color: #4a90e2; " +
            "-fx-border-width: 1;"
        );
        
        Label selectorLabel = new Label("Select Good to Load:");
        selectorLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        
        if (remainingGoods.isEmpty()) {
            Label noGoodsLabel = new Label("No goods available to load");
            noGoodsLabel.setStyle("-fx-text-fill: #666666; -fx-font-style: italic;");
            selectorSection.getChildren().addAll(selectorLabel, noGoodsLabel);
            return selectorSection;
        }
        
        // Ensure valid index
        if (selectedGoodIndex >= remainingGoods.size()) {
            selectedGoodIndex = 0;
        }
        
        // Good display area
        HBox goodDisplayArea = new HBox(15);
        goodDisplayArea.setStyle("-fx-alignment: center; -fx-padding: 10;");
        
        // Previous button
        Button prevButton = new Button("◀ Previous");
        prevButton.setPrefWidth(100);
        prevButton.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; -fx-font-size: 11px;");
        prevButton.setDisable(selectedGoodIndex <= 0);
        prevButton.setOnAction(e -> {
            if (selectedGoodIndex > 0) {
                selectedGoodIndex--;
                refreshStorageDialog(storage);
            }
        });
        
        // Current good display
        VBox goodDisplay = createSelectedGoodDisplay();
        
        // Next button
        Button nextButton = new Button("Next ▶");
        nextButton.setPrefWidth(100);
        nextButton.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; -fx-font-size: 11px;");
        nextButton.setDisable(selectedGoodIndex >= remainingGoods.size() - 1);
        nextButton.setOnAction(e -> {
            if (selectedGoodIndex < remainingGoods.size() - 1) {
                selectedGoodIndex++;
                refreshStorageDialog(storage);
            }
        });
        
        goodDisplayArea.getChildren().addAll(prevButton, goodDisplay, nextButton);
        
        // Index indicator
        Label indexLabel = new Label("Good " + (selectedGoodIndex + 1) + " of " + remainingGoods.size());
        indexLabel.setStyle("-fx-text-fill: #666666; -fx-font-size: 11px; -fx-alignment: center;");
        
        selectorSection.getChildren().addAll(selectorLabel, goodDisplayArea, indexLabel);
        return selectorSection;
    }

    private VBox createSelectedGoodDisplay() {
        VBox display = new VBox(8);
        display.setStyle(
            "-fx-alignment: center; " +
            "-fx-background-color: white; " +
            "-fx-padding: 15; " +
            "-fx-border-radius: 5; " +
            "-fx-background-radius: 5; " +
            "-fx-border-color: #ddd; " +
            "-fx-border-width: 1; " +
            "-fx-min-width: 120;"
        );
        
        Good selectedGood = remainingGoods.get(selectedGoodIndex);
        
        // Color indicator
        javafx.scene.shape.Circle colorIndicator = new javafx.scene.shape.Circle(20);
        colorIndicator.setFill(getColorForGood(selectedGood.getColour()));
        colorIndicator.setStroke(Color.BLACK);
        colorIndicator.setStrokeWidth(2);
        
        // Good info
        Label colorLabel = new Label(selectedGood.getColour().name());
        colorLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        
        Label valueLabel = new Label("Value: " + selectedGood.getValue());
        valueLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
        
        display.getChildren().addAll(colorIndicator, colorLabel, valueLabel);
        return display;
    }

    private VBox createCurrentGoodsPanel(Storage storage) {
        VBox panel = new VBox(5);
        panel.setStyle("-fx-background-color: #ffffff; -fx-padding: 10; -fx-border-radius: 3;");
        
        if (storage.getContents().isEmpty()) {
            Label emptyLabel = new Label("No goods stored");
            emptyLabel.setStyle("-fx-text-fill: #666666; -fx-font-style: italic;");
            panel.getChildren().add(emptyLabel);
        } else {
            Map<GoodColour, Integer> goodsCount = new HashMap<>();
            Map<GoodColour, Integer> goodsValue = new HashMap<>();
            int totalValue = 0;
            
            for (Good good : storage.getContents()) {
                GoodColour colour = good.getColour();
                goodsCount.put(colour, goodsCount.getOrDefault(colour, 0) + 1);
                goodsValue.put(colour, goodsValue.getOrDefault(colour, 0) + good.getValue());
                totalValue += good.getValue();
            }
            
            for (Map.Entry<GoodColour, Integer> entry : goodsCount.entrySet()) {
                HBox goodRow = new HBox(10);
                goodRow.setStyle("-fx-alignment: center-left;");
                
                javafx.scene.shape.Circle colorIndicator = new javafx.scene.shape.Circle(6);
                colorIndicator.setFill(getColorForGood(entry.getKey()));
                colorIndicator.setStroke(Color.BLACK);
                colorIndicator.setStrokeWidth(1);
                
                int count = entry.getValue();
                int value = goodsValue.get(entry.getKey());
                Label goodLabel = new Label(entry.getKey().name() + ": " + count + " (value: " + value + ")");
                goodLabel.setStyle("-fx-font-size: 11px;");
                
                goodRow.getChildren().addAll(colorIndicator, goodLabel);
                panel.getChildren().add(goodRow);
            }
            
            Label totalLabel = new Label("Total value: " + totalValue);
            totalLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 5 0 0 0;");
            panel.getChildren().add(totalLabel);
        }
        
        return panel;
    }

    private HBox createStorageButtonPanel(Storage storage) {
        HBox buttonPanel = new HBox(10);
        buttonPanel.setStyle("-fx-alignment: center; -fx-padding: 15 0 0 0;");
        
        Button loadButton = new Button("Load Selected Good");
        loadButton.setPrefWidth(150);
        loadButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        loadButton.setOnAction(e -> loadSelectedGood(storage));
        
        boolean canLoad = !remainingGoods.isEmpty() && storage.getAvailableSpace() > 0;
        if (!canLoad) {
            loadButton.setDisable(true);
            if (remainingGoods.isEmpty()) {
                loadButton.setText("No Goods to Load");
            } else {
                loadButton.setText("Storage Full");
            }
        }
        
        Button unloadButton = new Button("Unload Lowest Value");
        unloadButton.setPrefWidth(150);
        unloadButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
        unloadButton.setOnAction(e -> unloadLowestValue(storage));
        
        if (storage.getContents().isEmpty()) {
            unloadButton.setDisable(true);
            unloadButton.setText("No Goods to Unload");
        }
        
        buttonPanel.getChildren().addAll(loadButton, unloadButton);
        return buttonPanel;
    }

    /**
     * Load selected good into storage - DIRECT shipboard operation
     */
    private void loadSelectedGood(Storage storage) {
        if (remainingGoods.isEmpty() || storage.getAvailableSpace() <= 0) {
            return;
        }
        
        if (selectedGoodIndex >= remainingGoods.size()) {
            selectedGoodIndex = 0;
        }
        
        Good selectedGood = remainingGoods.get(selectedGoodIndex);
        
        // Validate red good constraint
        if (selectedGood.isRed() && !storage.isRed()) {
            showErrorMessage("Red goods can only be stored in red storage!");
            return;
        }
        
        // Direct operation on shipboard storage
        storage.addGood(selectedGood);
        remainingGoods.remove(selectedGoodIndex);
        
        // Adjust index
        if (selectedGoodIndex >= remainingGoods.size() && selectedGoodIndex > 0) {
            selectedGoodIndex--;
        }
        
        refreshStorageDialog(storage);
        System.out.println("Loaded " + selectedGood.getColour() + " good (value: " + selectedGood.getValue() + ") into storage");
    }

    /**
     * Unload lowest value good from storage - DIRECT shipboard operation
     */
    private void unloadLowestValue(Storage storage) {
        if (storage.getContents().isEmpty()) {
            return;
        }
        
        // Sort to find lowest value good (same as Storage.removeGood() does)
        storage.getContents().sort(java.util.Comparator.comparingInt(Good::getValue));
        Good removedGood = storage.getContents().get(0);
        
        // Direct operation on shipboard storage
        storage.removeGood();
        remainingGoods.add(removedGood);
        
        refreshStorageDialog(storage);
        System.out.println("Unloaded " + removedGood.getColour() + " good (value: " + removedGood.getValue() + ") from storage");
    }

    private void refreshStorageDialog(Storage storage) {
        if (currentStorageDialog != null && currentStorageDialog.isShowing()) {
            VBox mainContent = createStorageDialogContent(storage);
            StackPane rootPane = new StackPane(mainContent);
            currentStorageDialog.getDialogPane().setContent(rootPane);
        }
    }

    private void showErrorMessage(String message) {
        if (currentStorageDialog == null || !currentStorageDialog.isShowing()) {
            return;
        }
        
        VBox errorOverlay = new VBox();
        errorOverlay.setStyle(
            "-fx-background-color: rgba(255, 0, 0, 0.9); " +
            "-fx-padding: 15; " +
            "-fx-alignment: center; " +
            "-fx-border-radius: 5; " +
            "-fx-background-radius: 5;"
        );
        errorOverlay.setMaxWidth(480);
        
        Label messageLabel = new Label(message);
        messageLabel.setStyle(
            "-fx-text-fill: white; " +
            "-fx-font-weight: bold; " +
            "-fx-font-size: 13px; " +
            "-fx-text-alignment: center; " +
            "-fx-wrap-text: true;"
        );
        messageLabel.setMaxWidth(450);
        
        errorOverlay.getChildren().add(messageLabel);
        
        StackPane rootPane = (StackPane) currentStorageDialog.getDialogPane().getContent();
        
        // Prevent duplicates
        for (javafx.scene.Node node : rootPane.getChildren()) {
            if (node.equals(errorOverlay)) {
                return;
            }
        }
        
        rootPane.getChildren().add(errorOverlay);
        StackPane.setAlignment(errorOverlay, Pos.TOP_CENTER);
        StackPane.setMargin(errorOverlay, new Insets(20, 0, 0, 0));
        
        errorOverlay.setMouseTransparent(true);
        
        // Auto-remove after 3 seconds
        javafx.animation.Timeline timeline = new javafx.animation.Timeline(
            new javafx.animation.KeyFrame(javafx.util.Duration.seconds(3), e -> {
                if (rootPane.getChildren().contains(errorOverlay)) {
                    rootPane.getChildren().remove(errorOverlay);
                }
            })
        );
        timeline.play();
    }

    /**
     * Refresh entire UI based on current shipboard state
     */
    private void refreshUI() {
        Platform.runLater(() -> {
            updateStorageStats();
            updateRemainingGoodsDisplay();
        });
    }

    private void updateStorageStats() {
        if (shipboard == null) return;
        
        ShipStatsVisitor stats = shipboard.getShipStats();
        int redSpace = stats.getAvailableRedGoodSpace();
        int otherSpace = stats.getAvailableOtherGoodSpace();
        
        availableRedSpacesInfo.setText("Available red spaces: " + redSpace);
        availableOtherSpacesInfo.setText("Available other spaces: " + otherSpace);
    }

    private void updateRemainingGoodsDisplay() {
        remainingGoodsPanel.getChildren().clear();

        if (remainingGoods == null || remainingGoods.isEmpty()) {
            Label noGoodsLabel = new Label("No goods to load");
            noGoodsLabel.setStyle("-fx-text-fill: #666666; -fx-font-style: italic;");
            remainingGoodsPanel.getChildren().add(noGoodsLabel);
            return;
        }

        Map<GoodColour, Integer> goodsCount = new HashMap<>();
        Map<GoodColour, Integer> goodsValue = new HashMap<>();
        int totalValue = 0;

        for (Good good : remainingGoods) {
            GoodColour colour = good.getColour();
            goodsCount.put(colour, goodsCount.getOrDefault(colour, 0) + 1);
            goodsValue.put(colour, goodsValue.getOrDefault(colour, 0) + good.getValue());
            totalValue += good.getValue();
        }

        for (Map.Entry<GoodColour, Integer> entry : goodsCount.entrySet()) {
            HBox goodRow = new HBox(10);
            goodRow.setStyle("-fx-alignment: center-left;");

            javafx.scene.shape.Circle colorIndicator = new javafx.scene.shape.Circle(8);
            colorIndicator.setFill(getColorForGood(entry.getKey()));
            colorIndicator.setStroke(Color.BLACK);
            colorIndicator.setStrokeWidth(1);

            int count = entry.getValue();
            int value = goodsValue.get(entry.getKey());
            Label goodLabel = new Label(entry.getKey().name() + ": " + count + " (value: " + value + ")");
            goodLabel.setStyle("-fx-font-size: 12px;");

            goodRow.getChildren().addAll(colorIndicator, goodLabel);
            remainingGoodsPanel.getChildren().add(goodRow);
        }

        Label totalLabel = new Label("Total value: " + totalValue);
        totalLabel.setStyle("-fx-font-weight: bold; -fx-padding: 5 0 0 0;");
        remainingGoodsPanel.getChildren().add(totalLabel);
    }

    private Color getColorForGood(GoodColour goodColour) {
        return switch (goodColour) {
            case Red -> Color.RED;
            case Blue -> Color.BLUE;
            case Green -> Color.GREEN;
            case Yellow -> Color.YELLOW;
            case None -> Color.LIGHTGRAY;
            default -> Color.GRAY;
        };
    }
} 