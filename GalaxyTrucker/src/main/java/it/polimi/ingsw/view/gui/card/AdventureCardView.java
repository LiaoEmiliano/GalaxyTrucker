package it.polimi.ingsw.view.gui.card;

import it.polimi.ingsw.model.adventurecards.AdventureCard;
import it.polimi.ingsw.view.gui.GUI;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.ImagePattern;
import javafx.scene.paint.Paint;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.shape.Rectangle;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import javafx.scene.image.Image;


import static javafx.scene.paint.Color.*;

import javafx.scene.layout.*;
import javafx.geometry.Pos;
import javafx.animation.FadeTransition;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.util.Duration;

public class AdventureCardView{

    private final int cardWidth=120;
    private final int cardHeight=180;
    private Rectangle cardVisual;
    private Pane pane;
    private Paint back;
    private String[] backPaths = {"/adventurecards/GT-cards_I_IT_0121.jpg","","/adventurecards/GT-cards_II_IT_0121.jpg"};
    private GUI gui;
    private ArrayList<Rectangle> currentCardImage;
    private Queue<Runnable> messageQueue = new LinkedList<>();
    private boolean isMessageShowing = false;
    private boolean ended = false;

    public boolean isEnded() {
        return ended;
    }

    public AdventureCardView(Pane pane, int cardX, int cardY, int cardRotation, GUI gui) {
        this.pane = pane;
        this.gui=gui;
        currentCardImage = new ArrayList<>();
        setInitialCard(cardX,cardY, cardRotation);
        setMouseHandlerFlyingPhase();
        gui.getCurrentCardProperty().addListener((observable, oldValue, newValue) -> {
            if(oldValue==null||!oldValue.getFrontPath().equals(newValue.getFrontPath()))
                if(newValue != null)
                    showCard(newValue);
        });

        gui.getTravelPhaseMessageProperty().addListener((observable, oldValue, newValue) -> {
            showTravelPhaseMessage();
        });
    }

    public void setEnded(boolean ended) {
        this.ended = ended;
    }



    /**
     * Shows the travelPhaseMessage when a card is resolved
     * */
    private void showTravelPhaseMessage() {
        if(gui.getCurrentCard()==null) return;
        if(gui.getTravelPhaseMessage().equals(gui.getCurrentCard().getName()+" resolved!")){
            AtomicInteger time = new AtomicInteger(0);
            Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
                time.getAndIncrement();
                if (time.get() == 3) {
                    if(!pane.getChildren().contains(cardVisual))
                        pane.getChildren().add(cardVisual);
                    gui.getFlyBoardBuilder().unselectRocket();
                    pane.getChildren().remove(currentCardImage.getLast());
                    if(!pane.getChildren().contains(gui.getFlyBoardBuilder().getEndGameButton()))
                        pane.getChildren().add(gui.getFlyBoardBuilder().getEndGameButton());

                    DialogPane dialogPane = new DialogPane();
                    dialogPane.setContentText(gui.getCurrentCard().getName()+" resolved!");
                    dialogPane.setMinWidth(200);
                    dialogPane.setMinHeight(100);
                    dialogPane.setLayoutX(pane.getWidth()/2-100);
                    dialogPane.setLayoutY(pane.getHeight()/2);
                    dialogPane.getButtonTypes().addAll(ButtonType.OK);
                    Button okButton = (Button) dialogPane.lookupButton(ButtonType.OK);
                    okButton.setOnAction(event1 -> {
                        pane.getChildren().remove(dialogPane);
                    });
                    pane.getChildren().add(dialogPane);
                }
            }));

            timeline.setCycleCount(4);
            timeline.play();
        }
    }

    /**
     * Initializes a rectangle that shows the back of a card of current level
     * */

    public void setInitialCard(int cardX, int cardY, int cardRotation) {
        cardVisual = new Rectangle(cardWidth, cardHeight);
        cardVisual.setStroke(PURPLE);
        back = new ImagePattern(new Image(Objects.requireNonNull(getClass().getResourceAsStream(backPaths[gui.getLevel()]))));
        cardVisual.setFill(back);
        cardVisual.setLayoutY(cardY);
        cardVisual.setLayoutX(cardX);
        cardVisual.setRotate(cardRotation);
        pane.getChildren().add(cardVisual);
    }

    private void setMouseHandlerFlyingPhase() {
        cardVisual.addEventFilter(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>(){
            @Override
            public void handle(MouseEvent mouseEvent) {
                if(MouseButton.PRIMARY.equals(mouseEvent.getButton()) && !ended) {
                    gui.drawCard();
                }
            }
        });
    }

    private void showCard(AdventureCard adventureCard) {
        Rectangle Image = new Rectangle(cardWidth*2, cardHeight*2);
        ImagePattern imagePattern =new ImagePattern(new Image(Objects.requireNonNull(getClass().getResourceAsStream(adventureCard.getFrontPath()))));
        Image.setFill(imagePattern);
        Image.setLayoutX(pane.getWidth()/2-cardWidth);
        Image.setLayoutY(200);
        Image.toFront();
        currentCardImage.add(Image);
        pane.getChildren().remove(cardVisual);
        pane.getChildren().add(Image);
        pane.getChildren().remove(gui.getFlyBoardBuilder().getEndGameButton());
    }

    /**
     *Shows choices for the drawn card
     * */

    public void acceptChoice(){
        Label label = new Label("Click continue to begin the effect!");
        label.setPrefSize(300,50);
        label.setLayoutY(100);
        label.setLayoutX(pane.getWidth()/2-150);
        label.setFont(Font.font("Times New Roman", FontWeight.BOLD, 20));
        label.setTextFill(PINK);

        Button acceptButton = new Button("Continue");
        acceptButton.setPrefSize(100,50);
        acceptButton.setLayoutY(200 + cardHeight*2 + 30);
        acceptButton.setLayoutX(pane.getWidth()/2 - 50);
        acceptButton.setOnAction(e -> {
            gui.sendAcceptCard("Y");
            pane.getChildren().remove(acceptButton);
            pane.getChildren().remove(label);
            acceptButton.setDisable(true);
        });

        pane.getChildren().add(acceptButton);
        pane.getChildren().add(label);
    }

    private boolean onlyDigits(String str){
        for(int i=0; i<str.length(); i++){
            if(!Character.isDigit(str.charAt(i)))
                return false;
        }
        return true;
    }



    /**
     * Creates input panel (deprecated - use graphical version with maxValue)
     * @deprecated Use activateGraphicalInputPanel(message, maxValue) instead
     */

    public void getPlayerInput(String message) {
        Platform.runLater(() -> {
            createInteractiveInputPanel(message, true);
        });
    }


    /**
     * Activate choice panel (deprecated - use graphical version with maxValue)
     * @deprecated Use activateGraphicalChoicePanel(message, maxValue) instead
     */

    public void getPlayerChoice(String message) {
        Platform.runLater(() -> {
            createInteractiveInputPanel(message, false);
        });
    }

    /**
     * Create interactive input panel
     * @param message Message to display
     * @param isInput true for input, false for choice
     */
    private void createInteractiveInputPanel(String message, boolean isInput) {
        removeExistingInputPanel();
        
        // Create main container
        VBox inputContainer = new VBox(15);
        inputContainer.setLayoutX(pane.getWidth() / 2 - 200);
        inputContainer.setLayoutY(pane.getHeight() / 2 - 150);
        inputContainer.setPrefWidth(400);
        inputContainer.setMaxWidth(400);
        inputContainer.setAlignment(Pos.CENTER);
        inputContainer.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #ffffff, #f8f9fa); " +
            "-fx-border-color: #4a90e2; " +
            "-fx-border-width: 2; " +
            "-fx-border-radius: 15; " +
            "-fx-background-radius: 15; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 3); " +
            "-fx-padding: 20;"
        );
        inputContainer.setId("interactiveInputPanel");
        
        // Card title
        Label titleLabel = new Label(gui.getCurrentCard().getName());
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        titleLabel.setTextFill(web("#2c3e50"));
        titleLabel.setStyle("-fx-background-color: #ecf0f1; -fx-padding: 8 16; -fx-background-radius: 8;");
        
        // Message content area
        VBox messageBox = new VBox(8);
        messageBox.setAlignment(Pos.CENTER_LEFT);
        messageBox.setStyle(
            "-fx-background-color: #f1f3f4; " +
            "-fx-padding: 15; " +
            "-fx-background-radius: 8; " +
            "-fx-border-color: #e0e0e0; " +
            "-fx-border-width: 1; " +
            "-fx-border-radius: 8;"
        );
        
        // Handle multi-line messages
        String[] lines = message.split("\n");
        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                Label lineLabel = new Label(line);
                lineLabel.setWrapText(true);
                lineLabel.setMaxWidth(350);
                lineLabel.setFont(Font.font("Arial", 13));
                lineLabel.setTextFill(web("#34495e"));
                messageBox.getChildren().add(lineLabel);
            }
        }
        
        // Input area
        HBox inputBox = new HBox(10);
        inputBox.setAlignment(Pos.CENTER);
        
        TextField inputField = new TextField();
        inputField.setPromptText(isInput ? "Enter number..." : "Enter choice...");
        inputField.setPrefWidth(200);
        inputField.setStyle(
            "-fx-font-size: 14px; " +
            "-fx-padding: 8 12; " +
            "-fx-border-color: #bdc3c7; " +
            "-fx-border-width: 1; " +
            "-fx-border-radius: 6; " +
            "-fx-background-radius: 6; " +
            "-fx-background-color: white;"
        );
        
        // Confirm button
        Button confirmButton = new Button("Confirm");
        confirmButton.setPrefWidth(80);
        confirmButton.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #5cb85c, #449d44); " +
            "-fx-text-fill: white; " +
            "-fx-font-weight: bold; " +
            "-fx-padding: 8 16; " +
            "-fx-border-radius: 6; " +
            "-fx-background-radius: 6; " +
            "-fx-cursor: hand;"
        );
        
        // Cancel button
        Button cancelButton = new Button("Cancel");
        cancelButton.setPrefWidth(80);
        cancelButton.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #d9534f, #c9302c); " +
            "-fx-text-fill: white; " +
            "-fx-font-weight: bold; " +
            "-fx-padding: 8 16; " +
            "-fx-border-radius: 6; " +
            "-fx-background-radius: 6; " +
            "-fx-cursor: hand;"
        );
        
        // Error label
        Label errorLabel = new Label();
        errorLabel.setTextFill(web("#e74c3c"));
        errorLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        errorLabel.setVisible(false);
        
        // Event handling
        Runnable submitAction = () -> {
            String input = inputField.getText().trim();
            if (input.isEmpty()) {
                showError(errorLabel, "Please enter valid content");
                return;
            }
            
            if (!onlyDigits(input)) {
                showError(errorLabel, "Please enter valid number");
                return;
            }
            
            int answer = Integer.parseInt(input);
            if (answer < 0) {
                showError(errorLabel, "Please enter non-negative number");
                return;
            }
            
            removeInputPanelWithAnimation(inputContainer);
            
            // Send answer
            if (isInput) {
                gui.sendPlayerInput(answer);
            } else {
                gui.sendPlayerChoice(answer);
            }
        };
        
        confirmButton.setOnAction(e -> submitAction.run());
        inputField.setOnAction(e -> submitAction.run());
        
        cancelButton.setOnAction(e -> {
            removeInputPanelWithAnimation(inputContainer);
        });
        
        // Assemble interface
        inputBox.getChildren().addAll(inputField, confirmButton, cancelButton);
        inputContainer.getChildren().addAll(titleLabel, messageBox, inputBox, errorLabel);
        
        // Add to panel and show animation
        pane.getChildren().add(inputContainer);
        showInputPanelWithAnimation(inputContainer);
        
        // Auto-focus on input field
        Platform.runLater(() -> inputField.requestFocus());
    }
    
    /**
     * Show error message
     */
    private void showError(Label errorLabel, String error) {
        errorLabel.setText(error);
        errorLabel.setVisible(true);
        
        // Auto-hide error message
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(3), e -> {
            errorLabel.setVisible(false);
        }));
        timeline.play();
    }
    
    /**
     * Remove existing input panel
     */
    private void removeExistingInputPanel() {
        pane.getChildren().removeIf(node -> "interactiveInputPanel".equals(node.getId()));
    }
    
    /**
     * Show input panel with enter animation
     */
    private void showInputPanelWithAnimation(VBox inputContainer) {
        inputContainer.setOpacity(0);
        inputContainer.setScaleX(0.8);
        inputContainer.setScaleY(0.8);
        
        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), inputContainer);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        
        Timeline scaleAnimation = new Timeline(
            new KeyFrame(Duration.millis(300), e -> {
                inputContainer.setScaleX(1.0);
                inputContainer.setScaleY(1.0);
            })
        );
        
        fadeIn.play();
        scaleAnimation.play();
    }
    
    /**
     * Remove input panel with exit animation
     * @param inputContainer the input panel to remove
     */
    private void removeInputPanelWithAnimation(VBox inputContainer) {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(200), inputContainer);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        fadeOut.setOnFinished(e -> pane.getChildren().remove(inputContainer));
        fadeOut.play();
    }

}
