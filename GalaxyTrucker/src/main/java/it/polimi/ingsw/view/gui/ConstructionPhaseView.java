package it.polimi.ingsw.view.gui;


import it.polimi.ingsw.model.Deck;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.model.adventurecards.AdventureCard;
import it.polimi.ingsw.model.components.Component;
import it.polimi.ingsw.view.gui.builder.ShipBoardBuilder;
import it.polimi.ingsw.view.gui.componentGui.SupportView;
import javafx.animation.RotateTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

import java.io.IOException;
import java.util.*;


public class ConstructionPhaseView extends GridPane {
    @FXML private GridPane Card;
    @FXML private GridPane shipBoard1;
    @FXML private GridPane shipBoard2;
    @FXML private GridPane shipBoard3;
    @FXML private GridPane shipBoard4;
    @FXML private Pane Support;
    private Button chooseDeck1,chooseDeck2,chooseDeck3;
    private ArrayList<GridPane> shipBoards=new ArrayList<>();
    private Map<Player, ShipBoardBuilder> playershipBoardBuilderMap =new HashMap<>();
    private GUI gui;
    private int numShipBoards;
    private SupportView supportView;
    private ArrayList<Deck> decks =new ArrayList<>();
    private List<List<Pane>> cardPanesGrid = new ArrayList<>();
    private List<List<AdventureCard>> revealedCards = new ArrayList<>();
    private boolean[] revealed=new boolean[3];

    /**
     * Constructor of Construction phase
     */
    public ConstructionPhaseView() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/constructionPhase.fxml"));
        fxmlLoader.setRoot(this);
        fxmlLoader.setControllerFactory(type->this);
        try {
            fxmlLoader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        initializeShipBoards();
    }

    public void setGui(GUI gui) {
        this.gui = gui;
    }

    public void setSupport(SupportView supportView){
        Support.getChildren().clear();
        Support.getChildren().add(supportView);
        Support.requestLayout();
        supportView.prefWidthProperty().bind(Support.widthProperty());
        supportView.prefHeightProperty().bind(Support.heightProperty());
        this.supportView=supportView;
    }

    private void initializeShipBoards() {
        shipBoards.add(shipBoard1);
        shipBoards.add(shipBoard2);
        shipBoards.add(shipBoard3);
        shipBoards.add(shipBoard4);
    }

    /**
     * Initial current player and loads his shipboard in shipboard4
     * @param shipBoardBuilder model to be loaded in shipboard 4
     * @param player who represent current player
     */

    public void initializeCurrentPlayer(ShipBoardBuilder shipBoardBuilder, Player player) {
        shipBoard4.getChildren().add(shipBoardBuilder);
        System.out.println(shipBoard4+ " loaded ");
        playershipBoardBuilderMap.put(player,shipBoardBuilder);
        System.out.println("la dimensione "+ shipBoard4.getHeight() +" "+shipBoard4.getWidth());
    }

    /**
     * Adds other player and initials his shipboard
     * @param shipBoardBuilder model to be loaded
     * @param player represent the other player
     */
    public void addShipboard(ShipBoardBuilder shipBoardBuilder, Player player) {
        if (numShipBoards < shipBoards.size()) {
            GridPane targetBoard = shipBoards.get(numShipBoards);
            targetBoard.getChildren().clear();
            targetBoard.getChildren().add(shipBoardBuilder);
            playershipBoardBuilderMap.put(player,shipBoardBuilder);
            System.out.println("Added shipBoardBuilder to " + targetBoard.getId() + ". Children count: " + targetBoard.getChildren().size());
            numShipBoards++;
        }
    }

    /**
     * Adds a style class to any remaining empty shipboard display areas
     */

    public void addImage(){
        int size=gui.getPlayers().size();
        while (size< shipBoards.size()){
            GridPane targetBoard = shipBoards.get(size);
            if(gui.getLevel()==2){
                targetBoard.getStyleClass().add("shipBoard1");
            }
            else{
                targetBoard.getStyleClass().add("shipBoard2");
            }
            size++;
        }
    }

    /**
     * Refreshes the visual representation of a player's shipboard.
     * @param shipBoardBuilder The ShipBoardBuilder instance that will be refreshed
     * @param player           The Player whose shipboard needs to be refreshed.
     */

    public void refreshShipboards(ShipBoardBuilder shipBoardBuilder, Player player) {
        if(player==null){return;}
        Platform.runLater(() -> {
            ShipBoardBuilder builder = playershipBoardBuilderMap.get(player);
            if (builder != null) {
                builder.updateShipboardBuilderView(player);
            } else {
                System.err.println("Errore: shipBoardBuilder non trovato per il player " + player.getNickname());
            }
        });
    }

    /**
     * Refresh the visual representation of component pool
     * @param components The list of component to be inserted in component pool
     */

    public void updateRevealedComponents(List<Component> components) {
        supportView.updateRevealedComponents(components);
    }

    /**
     * Creates and displays the adventure cards
     */

    public void createCard() {
        Card.getChildren().clear();
        for (int i = 0; i < 3; i++) {
            Deck deck = decks.get(i);
            revealed[i]=false;
            List<Pane> panes = new ArrayList<>();
            List<AdventureCard> currentCards = new ArrayList<>();
            if(gui.getLevel() == 2){
                for (int j = 0; j < 3; j++) {
                    AdventureCard adventureCard = deck.drawCard();
                    Pane cellPane = new Pane();
                    ImageView imageView=new ImageView();
                    imageView.setPreserveRatio(true);
                    imageView.setSmooth(true);
                    imageView.fitHeightProperty().bind(cellPane.heightProperty());
                    imageView.fitWidthProperty().bind(cellPane.widthProperty());
                    Image image=new Image(adventureCard.getBackPath());
                    imageView.setImage(image);
                    cellPane.getChildren().add(imageView);
                    cellPane.getStyleClass().add("component-cell");
                    cellPane.setPrefSize(120,180);
                    Card.add(cellPane, j+1, i);
                    panes.add(cellPane);
                    currentCards.add(adventureCard);
                    int finalRow = i;
                    cellPane.setOnMouseClicked(event -> handler(finalRow)
                    );
                }
            }else if (gui.getLevel() == 0){
                for (int j = 0; j < 2; j++) {
                    AdventureCard adventureCard = deck.drawCard();
                    Pane cellPane = new Pane();
                    ImageView imageView=new ImageView();
                    imageView.setPreserveRatio(true);
                    imageView.setSmooth(true);
                    imageView.fitHeightProperty().bind(cellPane.heightProperty());
                    imageView.fitWidthProperty().bind(cellPane.widthProperty());
                    Image image=new Image(adventureCard.getBackPath());
                    imageView.setImage(image);
                    cellPane.getChildren().add(imageView);
                    cellPane.getStyleClass().add("component-cell");
                    cellPane.setPrefSize(120,180);
                    Card.add(cellPane, j+1, i);
                    panes.add(cellPane);
                    currentCards.add(adventureCard);
                    int finalRow = i;
                    cellPane.setOnMouseClicked(event -> handler(finalRow)
                    );
                }
            }

            cardPanesGrid.add(panes);
            revealedCards.add(currentCards);
        }
        chooseDeck1 = createButton(0);
        chooseDeck2 = createButton(1);
        chooseDeck3 = createButton(2);
        Card.add(chooseDeck1, 0, 0);
        Card.add(chooseDeck2, 0, 1);
        Card.add(chooseDeck3, 0, 2);
    }

    /**
     * Handle the click event on adventure cards
     * @param row index of deck
     */

    private void handler(int row){
        Platform.runLater(() -> {
            int max = revealedCards.get(row).size();
            for (int i = 0; i < max; i++) {
                Pane pane = cardPanesGrid.get(row).get(i);
                RotateTransition rotateTransition = new RotateTransition(Duration.millis(100), pane);
                ImageView imageView = new ImageView();
                imageView.setPreserveRatio(true);
                imageView.setSmooth(true);
                imageView.fitHeightProperty().bind(pane.heightProperty());
                imageView.fitWidthProperty().bind(pane.widthProperty());
                AdventureCard adventureCard = revealedCards.get(row).get(i);
                if(!revealed[i]){
                    rotateTransition.setFromAngle(0);
                    rotateTransition.setToAngle(180);
                    imageView.setImage(new Image(adventureCard.getFrontPath()));
                    revealed[i]=true;
                }else {
                    rotateTransition.setFromAngle(180);
                    rotateTransition.setToAngle(0);
                    imageView.setImage(new Image(adventureCard.getBackPath()));
                    revealed[i]=false;
                }
                rotateTransition.setAxis(Rotate.Y_AXIS);
                rotateTransition.play();
                rotateTransition.setOnFinished(event -> {
                    pane.setRotate(0);
                });
                pane.getChildren().clear();
                pane.getChildren().add(imageView);
                System.out.println("Card at " + row + " " + i + " revealed: " + adventureCard.getName());
                }

        });
    }


    private Button createButton(int index) {
        Button button = new Button();
        button.setText("choose");
        button.setPrefSize(30,40);
        button.setOnMouseClicked(event -> {
            if(event.getClickCount() == 1 && event.getButton()== MouseButton.PRIMARY){
                gui.chooseDeck(index);
                setDisableButton();
            }
        });
        return button;
    }

    private void setDisableButton(){
        chooseDeck1.setDisable(true);
        chooseDeck2.setDisable(true);
        chooseDeck3.setDisable(true);
    }

    public void setDecks(ArrayList<Deck> decks){
        this.decks = decks;
    }


    public Map<Player, ShipBoardBuilder> getPlayershipBoardBuilderMap() {
        return playershipBoardBuilderMap;
    }

}

