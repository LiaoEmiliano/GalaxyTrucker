package it.polimi.ingsw.view.gui.builder;

import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.model.Shipboard;
import it.polimi.ingsw.enums.AlienType;
import it.polimi.ingsw.enums.Orientation;
import it.polimi.ingsw.view.gui.GUI;
import it.polimi.ingsw.view.gui.card.AdventureCardView;

import it.polimi.ingsw.view.gui.flyBoardsElements.Rocket;
import it.polimi.ingsw.view.gui.flyBoardsElements.Route;
import it.polimi.ingsw.view.gui.flyBoardsElements.RouteLevelTwo;
import it.polimi.ingsw.view.gui.flyBoardsElements.RouteLevelZero;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.io.Serial;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.ConcurrentLinkedQueue;

import it.polimi.ingsw.view.gui.utils.UIStyleHelper;

public class FlyBoardBuilder {
    @FXML
    public ColumnConstraints column1, column2;

    @FXML
    private GridPane screen;

    @FXML
    private GridPane grid;
    @FXML
    public ImageView BackGround0, BackGround1, BackGround2, BackGround3;
    @FXML
    private Pane pane0, pane1, pane2, pane3;

    @FXML
    private Pane paneFlyBoard;
    @FXML
    private Pane backGroundBoard;
    
    // Info Panel components
    @FXML
    private AnchorPane infoPanel;
    @FXML
    private ScrollPane messagesScrollPane;
    @FXML
    private VBox messagesContainer;
    @FXML
    private Button clearMessagesButton;

    // Interactive input components
    private VBox inputContainer;
    private boolean isInputActive = false;

    // Simple message push system
    private final ConcurrentLinkedQueue<String> messageQueue = new ConcurrentLinkedQueue<>();
    private Timeline pushTimer;
    private boolean pushEnabled = false;

    private Route route;
    private AdventureCardView finalDeckView;
    private ArrayList<Rocket> rockets;
    private FXMLLoader fxmlLoader;
    private Scene scene;
    private GUI gui;
    private final StringBuffer moveLock = new StringBuffer();
    private Button endGameButton;
    private ArrayList<Player> players;
    private Map<Player, ShipBoardBuilder> shipBoardBuilderMap;
    private Button manageGoodsButton;
    private boolean canMove = true;
    private boolean rocketsCreated = false;

    public FlyBoardBuilder(GUI gui, ArrayList<Player> players, Map<Player, ShipBoardBuilder> shipBoardBuilderMap) throws IOException {
        this.gui = gui;
        this.players = players;
        this.shipBoardBuilderMap = shipBoardBuilderMap;
        gui.setFlyBoardBuilder(this);

        screen = new GridPane();
        grid = new GridPane();

        pane0 = new Pane();
        pane1 = new Pane();
        pane2 = new Pane();
        pane3 = new Pane();

        paneFlyBoard = new Pane();
        backGroundBoard = new Pane();

        RowConstraints row1 = new RowConstraints(200);
        RowConstraints row2 = new RowConstraints(200);
        RowConstraints row3 = new RowConstraints(200);
        RowConstraints row4 = new RowConstraints(200);
        grid.getRowConstraints().addAll(row1, row2, row3, row4);
        grid.add(pane0, 0, 0);
        grid.add(pane1, 0, 1);
        grid.add(pane2, 0, 2);
        grid.add(pane3, 0, 3);

        ColumnConstraints column1 = new ColumnConstraints(280);
        ColumnConstraints column2 = new ColumnConstraints(1000);
        ColumnConstraints column3 = new ColumnConstraints(220);

        screen.getColumnConstraints().addAll(column1, column2, column3);
        screen.setPrefHeight(800);
        screen.setPrefWidth(1500);
        screen.add(grid, 0, 0);
        screen.add(backGroundBoard, 1, 0);
        screen.add(paneFlyBoard, 1, 0);
    }

    /**
     * Initialization of a flyBoardBuilder of level 2 (Normal) loading its corresponding fxml and creating its route
     * */
    public void initLevelTwo() throws IOException {

        fxmlLoader = new FXMLLoader(getClass().getResource("/FlyBoardBuilderLevel2.fxml"));
        fxmlLoader.setRoot(screen);
        fxmlLoader.setControllerFactory(type -> this);
        scene = new Scene(fxmlLoader.load(), 1500, 800);

        CreateRouteLevelTwo();

        init();
        setupInfoPanel();
        startPush();
    }

    /**
     * Refreshes the shipBoardBuilder of the given player
     * @param player the player who needs to refresh their shipBoardBuilder
     * */

    public void refreshShipBoard(Player player) {
        Platform.runLater(() -> {
            ShipBoardBuilder builder = shipBoardBuilderMap.get(player);
            if (builder != null) {
                builder.updateShipboardBuilderView(player);
            } else {
                System.err.println("Errore: shipBoardBuilder non trovato per il player " + player.getNickname());
            }
        });

        for (Player value : players) {
            if (value.getNickname().equals(player.getNickname())) {
                value.setShipboard(player.getShipboard());
            }
        }
    }

    /**
     * Gets corresponding color of the Starting Cabin's image, obtained using the frontPath given
     * @param frontPath a path for the Starting Cabin's image
     * @return the color of Starting Cabin in the picture indicated by frontPath
     * */

    public Color getColor(String frontPath) {
        return switch (frontPath) {
            case "/components/GT-new_tiles_16_for web33.jpg" -> Color.BLUE;
            case "/components/GT-new_tiles_16_for web34.jpg" -> Color.GREEN;
            case "/components/GT-new_tiles_16_for web52.jpg" -> Color.RED;
            case "/components/GT-new_tiles_16_for web61.jpg" -> Color.YELLOW;
            default -> null;
        };
    }

    /**
     * Initialization of a flyBoardBuilder of level 0 (Newbie) loading its corresponding fxml and creating its route
     * */

    public void initLevelZero() throws IOException {
        fxmlLoader = new FXMLLoader(getClass().getResource("/FlyBoardBuilderLevel0.fxml"));
        fxmlLoader.setRoot(screen);
        fxmlLoader.setControllerFactory(type -> this);
        scene = new Scene(fxmlLoader.load(), 1500, 800);

        CreateRouteLevelZero();

        init();
        setupInfoPanel();
        startPush();
    }

    /**
     * Initializes the flyBoardBuilder
     * */

    public void init() throws IOException {
        CreateRockets();

        paneFlyBoard.prefWidthProperty().bind(paneFlyBoard.widthProperty());
        paneFlyBoard.prefHeightProperty().bind(paneFlyBoard.heightProperty());

        setFinalDeck();
        setEndGameButton();
    }

    /**
     * Creates the route of level 2
     * */

    public void CreateRouteLevelTwo() throws IOException {
        route = new RouteLevelTwo(backGroundBoard);
    }

    /**
     * Creates the route of level 0
     * */

    public void CreateRouteLevelZero() throws IOException {
        route = new RouteLevelZero(backGroundBoard);
    }


    /**
     * Calculates the positions that the rocket should assume, using the given number of step to take
     * and then moves the rocket to these positions
     * @param stepToTake the number of step that should be taken
     * @param rocket the Rocket
     * */

    public synchronized void movePosition(int stepToTake, Rocket rocket) {
        if(stepToTake == 0) {
            return;
        }

        notifyMoveStarted();

        Circle initialPosition = route.getCircleFromCoordinates(rocket.getRocket().getLayoutX(), rocket.getRocket().getLayoutY());
        ArrayList<Circle> newPositions = new ArrayList<>();

        if (stepToTake > 0) {
            for (int i = route.getIndexFromCircle(initialPosition); i < route.getRoute().size() && stepToTake > 0; i++) {
                newPositions.add(route.getRoute().get(i));
                if (!route.getOccupied()[i]) {
                    stepToTake--;
                }
            }
            for (int i = 0; stepToTake > 0; i++) {
                newPositions.add(route.getRoute().get(i));
                if (!route.getOccupied()[i]) {
                    stepToTake--;
                }
            }
        } else {
            for (int i = route.getIndexFromCircle(initialPosition); i >= 0 && stepToTake < 0; i--) {
                newPositions.add(route.getRoute().get(i));
                if (!route.getOccupied()[i]) {
                    stepToTake++;
                }
            }
            for (int i = route.getRoute().size() - 1; stepToTake < 0; i--) {
                newPositions.add(route.getRoute().get(i));
                if (!route.getOccupied()[i]) {
                    stepToTake++;
                }
            }
        }
        int initialIndex = getRoute().getIndexFromCircle(initialPosition);
        getRoute().getOccupied()[initialIndex] = false;
        int finalIndex = getRoute().getIndexFromCircle(newPositions.getLast());
        getRoute().getOccupied()[finalIndex] = true;

        AtomicInteger i = new AtomicInteger();
        i.set(0);
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), actionEvent -> {
            rocket.moveRocket(newPositions.get(i.get()), newPositions.get(i.get() + 1));
            i.getAndIncrement();
        }));
        timeline.setCycleCount(newPositions.size() - 1);
        timeline.play();
        AtomicInteger time = new AtomicInteger((newPositions.size() - 1));

        timeline=new Timeline(new KeyFrame(Duration.seconds(1), event->{
            time.getAndDecrement();
            if(time.get() ==0 ){
                notifyMoveEnded();
            }
        }));
        timeline.setCycleCount(newPositions.size() + 1);
        timeline.play();
    }


    /**
     * Gets the rocket using the nickname given
     * @param currentPlayerNickname the nickname of the player for which it's needed to find the corresponding Rocket
     * @return rocket on which there's a label that has as text the nickname given
     * */

    public Rocket getCorrespondingRocket(String currentPlayerNickname) {
        for (Rocket rocket : rockets) {
            if (currentPlayerNickname.equals(rocket.getLabel().getText())) {
                return rocket;
            }
        }
        return null;
    }

    /**
     * Getter of Scene
     * @return the variable scene of this flyBoardBuilder
     * */

    public Scene getScene() {
        return scene;
    }

    /**
     * Initializes the finalDeckView, the AdventureCardView used during the travelPhase
     * */

    public void setFinalDeck() {
        finalDeckView = new AdventureCardView(paneFlyBoard, 450, 0, 90, gui);
    }


    /**
     *Gets the pane using the given index
     * @param index
     * */

    public Pane getPane(int index) {
        if (index == 0)
            return pane0;
        else if (index == 1)
            return pane1;
        else if (index == 2)
            return pane2;
        else
            return pane3;
    }

    /**
     * Creates the rockets for on flyBoard and on the shipBoardBuilders
     * */

    public void CreateRockets() {
        rockets = new ArrayList<>();
        
        for (int i = 0; i < players.size(); i++) {
            ShipBoardBuilder shipboardBuilder = shipBoardBuilderMap.get(players.get(i));
            shipboardBuilder.readyToFly();
            getPane(i).getChildren().add(shipboardBuilder);
            int finalI = i;
            getPane(i).addEventFilter(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
                @Override
                public void handle(MouseEvent mouseEvent) {
                    if (MouseButton.PRIMARY.equals(mouseEvent.getButton()) && (mouseEvent.getClickCount() == 2)) {
                        showPlayerInfo(players.get(finalI));
                    }
                }
            });
            shipboardBuilder.setMaxWidth(getPane(i).getPrefWidth());
            shipboardBuilder.setMaxHeight(getPane(i).getPrefHeight());
            shipboardBuilder.setLayoutX(0);
            shipboardBuilder.setLayoutY(0);
            rockets.add(new Rocket(players.get(i).getNickname(), getColor(players.get(i).getColor()), paneFlyBoard, route.getInitialPositions().get(i), this));
            Rectangle rocket = new Rectangle(40, 40);
            setRocketColor(rocket, getColor(players.get(i).getColor()));
            getPane(i).getChildren().add(rocket);
            shipboardBuilder.refreshBoardView(players.get(i).getShipboard());
        }

        gui.getCurrentPlayerNickname().addListener((observable, oldValue, newValue) -> {

            if (oldValue != null) unselectRocket();

            for (Rocket rocket : rockets) {
                if (rocket.getLabel().getText().equals(newValue)) {
                    rocket.selectRocket();
                }
            }
        });
    }

    /**
     * Stops the selecting animation for the rocket
     * */

    public void unselectRocket() {
        for (Rocket rocket : rockets) {
            if (rocket.isActiveSelection()) {
                rocket.unselectRocket();
                break;
            }
        }
    }

    /**
     * Adds to the rocket the corresponding styleClass with the wanted color
     * @param rocket a Rectangle without any fill
     * @param color
     * */

    private void setRocketColor(Rectangle rocket, Color color) {
        if (color == Color.RED)
            rocket.getStyleClass().add("rocketRed");
        else if (color == Color.YELLOW)
            rocket.getStyleClass().add("rocketYellow");
        else if (color == Color.GREEN)
            rocket.getStyleClass().add("rocketGreen");
        else if (color == Color.BLUE)
            rocket.getStyleClass().add("rocketBlue");
        else
            throw new RuntimeException();
    }

    /**
     * Initializes the endGameButton
     * */

    private void setEndGameButton() {
        endGameButton = new Button("End Game");
        endGameButton.setPrefSize(100, 50);
        endGameButton.setLayoutX(800);
        endGameButton.setLayoutY(50);
        endGameButton.setViewOrder(-10);
        endGameButton.setOnAction(event -> {
            DialogPane dialogPane = new DialogPane();
            dialogPane.setLayoutX(550);
            dialogPane.setLayoutY(50);
            dialogPane.setHeaderText("END GAME REQUEST");
            dialogPane.setContentText("Do you really want to end this game?");
            dialogPane.getButtonTypes().add(ButtonType.YES);
            dialogPane.getButtonTypes().add(ButtonType.NO);

            Button yes = (Button) dialogPane.lookupButton(ButtonType.YES);
            yes.setOnAction(actionEvent -> {
                paneFlyBoard.getChildren().remove(endGameButton);
                paneFlyBoard.getChildren().remove(dialogPane);
                gui.quitFlying();
            });

            Button no = (Button) dialogPane.lookupButton(ButtonType.NO);
            no.setOnAction(actionEvent -> {
                paneFlyBoard.getChildren().remove(dialogPane);
                paneFlyBoard.getChildren().add(endGameButton);
            });
            paneFlyBoard.getChildren().add(dialogPane);
            paneFlyBoard.getChildren().remove(endGameButton);
        });
        paneFlyBoard.getChildren().add(endGameButton);
    }


    /**
     * Shows all information related to the given player
     * @param player which want to see the information
     * */
    public void showPlayerInfo(Player player) {
        Shipboard shipboard = player.getShipboard();
        DialogPane dialogPane = new DialogPane();
        dialogPane.setLayoutX(paneFlyBoard.widthProperty().get() / 2 - 100);
        dialogPane.setLayoutY(paneFlyBoard.heightProperty().get() / 2 - 200);
        dialogPane.setHeaderText("SHOW SHIP BOARD");
        int[] availableSpaces = shipboard.getNumStorage();
        String powerAlien;
        if (shipboard.isAlienPresent(AlienType.Power))
            powerAlien = "Yes";
        else
            powerAlien = "No";

        String speedAlien;
        if (shipboard.isAlienPresent(AlienType.Speed))
            speedAlien = "Yes";
        else
            speedAlien = "No";

        dialogPane.setContentText(
                "Nickname: " + player.getNickname() +
                        "\n[Energy]:" + player.getShipboard().getRemainingBatteryAmount() +
                        "\n[Astronauts]:" + player.getShipboard().getTotalAstronauts() +
                        "\n\n[Power]: " +
                        "\nUp --> " + player.getShipboard().getBasePowerByOrientation(Orientation.West) + " - "
                        + player.getShipboard().getMaxPowerByOrientation(Orientation.West) +
                        "\nLeft --> " + player.getShipboard().getBasePowerByOrientation(Orientation.East) + " - "
                        + player.getShipboard().getMaxPowerByOrientation(Orientation.East) +
                        "\nRight --> " + player.getShipboard().getBasePowerByOrientation(Orientation.North) + " - "
                        + player.getShipboard().getMaxPowerByOrientation(Orientation.North) +
                        "\nDown --> " + player.getShipboard().getBasePowerByOrientation(Orientation.South) + " - "
                        + player.getShipboard().getMaxPowerByOrientation(Orientation.South) +
                        "\nTotal --> " + player.getShipboard().getTotalBasePower() + " - " + player.getShipboard().getTotalMaxPower() +
                        "\n\n[Speed]: " + player.getShipboard().getBaseSpeed() + " - " + player.getShipboard().getMaxSpeed() +
                        "\n[Power alien]: " + powerAlien +
                        "\n[Speed alien]: " + speedAlien +
                        "\n\n[Available storage spaces]: " +
                        "\nRed --> " + availableSpaces[0] +
                        "\nOthers --> " + availableSpaces[1] +
                        "\n[Laps]: " + player.getLaps() +
                        "\n[Position]: " + player.getPosition() +
                        "\n[Score]: " + player.getScore() +
                        "\n[Cosmic credits]: " + player.getCosmicCredits());
        dialogPane.getButtonTypes().add(ButtonType.OK);
        dialogPane.setMinSize(200, 450);
        Button ok = (Button) dialogPane.lookupButton(ButtonType.OK);
        ok.setOnAction(actionEvent -> {
            paneFlyBoard.getChildren().remove(dialogPane);
        });
        paneFlyBoard.getChildren().add(dialogPane);
    }


    /**
     * Assigns the given players to the this.players keeping the initial player's order and refreshes for all players
     * their shipBoardBuilder
     * @param players
     * */

    public void setPlayers(ArrayList<Player> players) {
        for(int i =0; i < this.players.size(); i++)
        {
            for(Player p : players){
                if(this.players.get(i).getNickname().equals(p.getNickname()))
                    this.players.set(i, p);
            }
        }
        for (Player player : players) {
            ShipBoardBuilder shipBoardBuilder = shipBoardBuilderMap.get(player);
            shipBoardBuilder.updateShipboardModel(player.getShipboard());
            shipBoardBuilder.refreshBoardView(player.getShipboard());
        }
    }

    /**
     * Getter of route
     * @return route of this flyBoardBuilder
     * */
    public Route getRoute() {
        return route;
    }

    /**
     * Sets the lock for the moving rocket
     * */
    public void notifyMoveStarted() {
        synchronized (moveLock) {
            canMove = false;
        }
    }


    /**
     * Reset the lock for the moving rocket
     * */
    public void notifyMoveEnded() {
        synchronized (moveLock) {
            canMove = true;
            moveLock.notifyAll();
        }
    }


    /**
     * Waits till the moving rocket is ended
     * */
    public void waitForMovePermission() {
        synchronized (moveLock) {
            while (!canMove) {
                try {
                    moveLock.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Interruption while waiting for server response", e);
                }
            }
        }
        notifyMoveStarted();
    }

    /**
     * Shows the message given on the panel
     * @param message the information that want to show on panel
     * */

    public void showMessage(String message) {
        if (pushEnabled) {
            messageQueue.offer(message);
        } else {
            Platform.runLater(() -> addMessageToPanel(message));
        }

        if(message.contains("SCOREBOARD")) Platform.runLater(() -> showScoreBoard(message));
    }

    public void showScoreBoard(String message) {
        DialogPane dialogPane = new DialogPane();
        dialogPane.setMinWidth(400);
        dialogPane.setMinHeight(300);
        dialogPane.setLayoutX(paneFlyBoard.getWidth()/2-200);
        dialogPane.setLayoutY(paneFlyBoard.getHeight()/2-300);
        dialogPane.setBackground(new Background(new BackgroundFill(Color.WHITE, null, null)));
        Text textHeader = new Text("Results!");
        textHeader.setFont(Font.font("Times New Roman", 40));
        textHeader.setFill(Color.PURPLE);
        dialogPane.setHeader(textHeader);
        Text text = new Text(message);
        text.setFont(Font.font("Times New Roman", 40));
        text.setFill(Color.PURPLE);
        dialogPane.setContent(text);
        paneFlyBoard.getChildren().add(dialogPane);
    }


    private void startPush() {
        pushEnabled = true;
        pushTimer = new Timeline(new KeyFrame(Duration.seconds(0.3), e -> {
            String msg = messageQueue.poll();
            if (msg != null) Platform.runLater(() -> addMessageToPanel(msg));
        }));
        pushTimer.setCycleCount(Animation.INDEFINITE);
        pushTimer.play();
    }

    /**
     * Sets the click on action for clearMessageButton
     * */

    private void setupInfoPanel() {
        if (clearMessagesButton != null) {
            clearMessagesButton.setOnAction(e -> clearAllMessages());
        }
    }

    /**
     * Adds the given message to the Panel
     * */

    private void addMessageToPanel(String message) {
        if (messagesContainer == null) {
            if (pushEnabled) {
                messageQueue.offer(message);
            } else {
                Timeline retryTimer = new Timeline(new KeyFrame(Duration.millis(100), e -> addMessageToPanel(message)));
                retryTimer.setCycleCount(1);
                retryTimer.play();
            }
            return;
        }
        
        String timestamp = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        String messageWithTime = "[" + timestamp + "] " + message;
        
        Label messageLabel = new Label(messageWithTime);
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(190);
        messageLabel.setStyle(
            "-fx-background-color: #ffffff; " +
            "-fx-border-color: #e0e0e0; " +
            "-fx-border-width: 1; " +
            "-fx-border-radius: 5; " +
            "-fx-background-radius: 5; " +
            "-fx-padding: 8; " +
            "-fx-font-size: 14px;"
        );
        
        messagesContainer.getChildren().add(messageLabel);
        
        // Auto-scroll to bottom
        if (messagesScrollPane != null) {
            Platform.runLater(() -> {
                messagesScrollPane.setVvalue(1.0);
            });
        }
    }

    /**
     * Clears all messages in the panel, but preserves active input container
     * */

    private void clearAllMessages() {
        if (messagesContainer != null) {
            // Preserve input container if active
            VBox tempInputContainer = null;
            if (isInputActive && inputContainer != null) {
                tempInputContainer = inputContainer;
                messagesContainer.getChildren().remove(inputContainer);
            }
            
            // Clear all messages
            messagesContainer.getChildren().clear();
            
            // Restore input container if it was active
            if (tempInputContainer != null) {
                messagesContainer.getChildren().addFirst(tempInputContainer);
            }
        }
    }


    /**
     *Shows choices for the drawn card
     * */
    public void acceptCardView(){
        if(finalDeckView != null){
            Platform.runLater(() -> {
                finalDeckView.acceptChoice();
            });
        }
    }

    /**
     * Activate input panel (deprecated - use graphical version with maxValue)
     * @deprecated Use activateGraphicalInputPanel(message, maxValue) instead
     */
    @Deprecated
    public void activateInputPanel(String message) {
        Platform.runLater(() -> {
            finalDeckView.getPlayerInput(message);
        });
    }

    /**
     * Activate choice panel (deprecated - use graphical version with maxValue)
     * @deprecated Use activateGraphicalChoicePanel(message, maxValue) instead
     */
    @Deprecated
    public void activateChoicePanel(String message) {
        Platform.runLater(() -> {
            finalDeckView.getPlayerChoice(message);
        });
    }
    
    /**
     * Remove current input
     */
    private void removeCurrentInput() {
        if (inputContainer != null && messagesContainer.getChildren().contains(inputContainer)) {
            messagesContainer.getChildren().remove(inputContainer);
        }
        isInputActive = false;
        inputContainer = null;
    }
    


    /**
     * Activate smart selector panel - auto-selects best UI based on value range
     * @param message Message to display
     * @param maxValue Maximum selectable value (≤10 uses buttons, >10 uses slider)
     * @param isInput true for input, false for choice
     * @param isNumIndex true for numeric values (0 to maxValue), false for Yes/No choice
     */
    public void activateGraphicalSelector(String message, int maxValue, boolean isInput, boolean isNumIndex) {
        Platform.runLater(() -> {
            showGraphicalSelectorInPanel(message, maxValue, isInput, isNumIndex);
        });
    }

    /**
     * Activate input panel - main method
     * @param message Message to display
     * @param maxValue Maximum selectable value (e.g., number of double engines, cannons, etc.)
     * @param isNumIndex true for numeric values (0 to maxValue), false for Yes/No choice
     */
    public void activateGraphicalInputPanel(String message, int maxValue, boolean isNumIndex) {
        activateGraphicalSelector(message, maxValue, true, isNumIndex);
    }

    /**
     * Activate choice panel - main method  
     * @param message Message to display
     * @param maxValue Maximum choice value
     * @param isNumIndex true for numeric values (0 to maxValue), false for Yes/No choice
     */
    public void activateGraphicalChoicePanel(String message, int maxValue, boolean isNumIndex) {
        activateGraphicalSelector(message, maxValue, false, isNumIndex);
    }


    /**
     * Display smart UI selector - auto-adapts to slider mode
     * @param message Message to display
     * @param maxValue Maximum selectable value (e.g., number of double engines, cannons, etc.)
     * @param isInput   if the value selected is an input to give
     * @param isNumIndex true for numeric values (0 to maxValue), false for Yes/No choice
     */
    private void showGraphicalSelectorInPanel(String message, int maxValue, boolean isInput, boolean isNumIndex) {
        if (isInputActive) removeCurrentInput();
        isInputActive = true;
        
        // Create container and components using UIStyleHelper
        inputContainer = UIStyleHelper.createSelectorContainer(isInput ? "Select Amount" : "Make Choice");
        VBox messageBox = UIStyleHelper.createMessageBox(message);
        
        AtomicInteger currentValue = new AtomicInteger(0);
        
        if (isNumIndex) {
            // Numeric index mode: show numbers from 0 to maxValue
            Label valueLabel = UIStyleHelper.createValueLabel();
            
            // Create selector based on range
            javafx.scene.Node selector;
            if(Objects.equals(gui.getCurrentCard().getName(), "Planets")){
                selector = UIStyleHelper.createSliderSelector(-1, maxValue, currentValue, valueLabel);
            }else
                selector = UIStyleHelper.createSliderSelector(maxValue, currentValue, valueLabel);

            // Create confirm-only button
            HBox buttonBox = UIStyleHelper.createConfirmOnlyButton(
                () -> {
                    int answer = currentValue.get();
                    if (isInput) gui.sendPlayerInput(answer);
                    else gui.sendPlayerChoice(answer);
                    removeCurrentInput();
                }
            );
            
            // Assemble interface
            inputContainer.getChildren().addAll(messageBox, valueLabel, selector, buttonBox);
            
        } else {
            // Yes/No mode: show Yes (1) and No (0) buttons
            Label valueLabel = UIStyleHelper.createYesNoValueLabel();
            
            // Create Yes/No selector
            HBox yesNoSelector = UIStyleHelper.createYesNoSelector(currentValue, valueLabel);
            
            // Create confirm-only button
            HBox buttonBox = UIStyleHelper.createConfirmOnlyButton(() -> {
                int answer = currentValue.get();
                if (isInput) gui.sendPlayerInput(answer);
                else gui.sendPlayerChoice(answer);
                String choice = answer == 1 ? "Yes" : "No";
                removeCurrentInput();
            });
            
            // Assemble interface
            inputContainer.getChildren().addAll(messageBox, valueLabel, yesNoSelector, buttonBox);
        }
        
        messagesContainer.getChildren().addFirst(inputContainer);
        
        Platform.runLater(() -> {
            messagesScrollPane.setVvalue(0.0);
            UIStyleHelper.applyFadeInAnimation(inputContainer);
        });
    }

    public Button getEndGameButton(){
        return endGameButton;
    }

    public void setEnded() {
        finalDeckView.setEnded(true);
    }
}