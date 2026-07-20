package it.polimi.ingsw.view.gui;

import it.polimi.ingsw.model.Good;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.view.gui.builder.FlyBoardBuilder;
import it.polimi.ingsw.view.gui.builder.ShipBoardBuilder;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;

public class SceneManager {
    private Stage primaryStage;
    private GUI gui;
    private Scene constructionScene;
    private Scene checkPhaseScene;
    private Scene chooseLobbyScene;
    private Scene connectLobbyScene;
    private Scene joinLobbyScene;
    private Scene createLobbyScene;
    private Scene FlyBoardScene;
    private Scene prepareAction;
    private Scene storageMenageScene;
    private boolean isInitialLaunch = true;

    /**
     * Constructs a new SceneManager
     *
     * @param stage The primary Stage of the JavaFX application.
     * @param gui   The main GUI instance, which acts as a bridge to the game logic.
     */

    public SceneManager(Stage stage,GUI gui) {
        this.primaryStage = stage;
        this.gui = gui;
        gui.setSceneManager(this);
        stage.setResizable(false);
    }

    /**
     * Switches the primary stage's scene to the "Fly Board" scene.
     *
     * @throws IOException If there is an error during the creation of the Fly Board scene (e.g., FXML loading).
     */

    public void switchToStorageManagement(ArrayList<Good> goods) {
        storageMenageScene = createStorageManageScene(goods);
        primaryStage.setScene(storageMenageScene);
        centerStageOnScreen();
    }

    private Scene createStorageManageScene(ArrayList<Good> goods) {
        StorageView storageView = gui.createStorageView2(goods);
        return new Scene(storageView,1200,600);
    }

    public void switchToCabinManagement(int remainingToLose) {
        Scene cabinManageScene = createCabinManageScene(remainingToLose);
        primaryStage.setScene(cabinManageScene);
        centerStageOnScreen();
    }

    private Scene createCabinManageScene(int remainingToLose) {
        CabinView cabinView = gui.createCabinView(remainingToLose);
        return new Scene(cabinView, 1280, 620);
    }


    public void switchToFlyBoard() throws IOException {
        if(FlyBoardScene == null) {
            FlyBoardScene= createFlyBoardScene();
        }
        primaryStage.setScene(FlyBoardScene);
        primaryStage.sizeToScene();
        centerStageOnScreen();
    }

    /**
     * Center the stage on screen
     */
    private void centerStageOnScreen() {
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        
        double stageWidth = primaryStage.getWidth();
        double stageHeight = primaryStage.getHeight();
        
        if (stageWidth <= 0) stageWidth = 1080;
        if (stageHeight <= 0) stageHeight = 720;
        
        double centerX = screenBounds.getMinX() + (screenBounds.getWidth() - stageWidth) / 2;
        double centerY = screenBounds.getMinY() + (screenBounds.getHeight() - stageHeight) / 2;
        
        primaryStage.setX(centerX);
        primaryStage.setY(centerY);
    }
    
    /**
     * Mark initial launch completed, subsequent scene switches will auto-center
     */
    public void markInitialLaunchCompleted() {
        this.isInitialLaunch = false;
    }

    /**
     * Switches the primary stage's scene to the "Create Lobby" scene.
     */

    public void switchToCreateLobby(){
        if (createLobbyScene == null)
            createLobbyScene = createStartScene();
        primaryStage.setScene(createLobbyScene);
        centerStageOnScreen();
    }

    /**
     * Switches the primary stage's scene to the "Choose Lobby" scene.
     */

    public void switchToChooseLobby(){
        if(chooseLobbyScene == null)
            chooseLobbyScene =createInitialGameScene();
        primaryStage.setScene(chooseLobbyScene);
        centerStageOnScreen();
    }

    /**
     * Switches the primary stage's scene to the "Connect Lobby" scene.
     */

    public void switchToConnectLobby(){
        if(connectLobbyScene == null)
            connectLobbyScene =createConnectLobby();
        primaryStage.setScene(connectLobbyScene);
        if (!isInitialLaunch) {
            centerStageOnScreen();
        }
    }

    /**
     * Switches the primary stage's scene to the "Join Lobby" scene.
     */

    public void switchToJoinLobby(){
        if(joinLobbyScene == null)
            joinLobbyScene =createJoinLobbyScene();
        primaryStage.setScene(joinLobbyScene);
        centerStageOnScreen();
    }

    /**
     * Creates and returns the Fly Board scene
     *
     * @return new Scene for the Fly Board.
     * @throws IOException If there is an error during FXML loading or scene creation.
     */

    private Scene createFlyBoardScene() throws IOException {
        ArrayList<Player> players=gui.getPlayers();
        Map<Player, ShipBoardBuilder> shipBoardBuilderMap=gui.getShipboards();
        for(Player player : players) {
            shipBoardBuilderMap.get(player).refreshBoardView(player.getShipboard());
        }
        FlyBoardBuilder flyBoardBuilder = new FlyBoardBuilder(gui, players, shipBoardBuilderMap);
        if(gui.getLevel()==0)
            flyBoardBuilder.initLevelZero();
        else
            flyBoardBuilder.initLevelTwo();
        return flyBoardBuilder.getScene();
    }

    /**
     * Creates and returns the Join Lobby scene
     *
     * @return new Scene for the Join lobby instance.
     */

    private Scene createJoinLobbyScene() {
        JoinView view=new JoinView();
        view.setGui(gui);
        return new Scene(view, 1080, 720);
    }

    /**
     * Creates and returns the Connect Lobby scene
     *
     * @return new Scene for the Connect lobby instance.
     */

    private Scene createConnectLobby(){
        ConnectView createConnectView = new ConnectView();
        createConnectView.setGui(gui);
        return new Scene(createConnectView, 1080, 720);
    }

    /**
     * Creates and returns the Choose Lobby scene
     *
     * @return new Scene for the Choose lobby instance.
     */

    private Scene createInitialGameScene(){
        ChooseLobbyView view=new ChooseLobbyView();
        view.setGui(gui);
        return new Scene(view, 1080, 720);
    }

    /**
     * Creates and returns the Create Lobby scene
     *
     * @return new Scene for the Create lobby instance.
     */

    private Scene createStartScene() {
        CreateLobbyView view = new CreateLobbyView();
        view.setGui(gui);
        return new Scene(view, 1080, 720);
    }

    /**
     * Creates and returns the Construction phase scene
     *
     * @return new Scene for the Construction phase instance.
     */

    private Scene createConstructionScene() {
        ConstructionPhaseView phase = gui.getOrCreateConstructionView();
        Scene scene = new Scene(phase, 1080, 786);
        return scene;
    }

    /**
     * Creates and returns the Prepare action phase scene
     *
     * @return new Scene for the Prepare action phase instance.
     */

    private Scene createPutAlien() {
        PrepareActionPhase phase=gui.prepareActionPhase();
        Scene scene = new Scene(phase, 1080, 720);
        return scene;
    }

    /**
     * Switches the primary stage's scene to the "Prepare Action phase" scene.
     */

    public void switchToPrepareActionPhase(){
        if(prepareAction ==null){
            prepareAction = createPutAlien();
        }
        primaryStage.setScene(prepareAction);
        centerStageOnScreen();
        primaryStage.show();
    }

    /**
     * Creates and returns the check phase scene
     *
     * @return new Scene for the check phase instance.
     */

    private Scene createCheckPhase(){
        CheckPhase phase = gui.createCheckPhase();
        Scene scene=new Scene(phase,1080,720);
        return scene;
    }

    /**
     * Switches the primary stage's scene to the "Check Lobby" scene.
     */

    public void switchToCheckPhase(){
        checkPhaseScene = createCheckPhase();
        primaryStage.setScene(checkPhaseScene);
        centerStageOnScreen();
        primaryStage.show();
    }

    /**
     * Switches the primary stage's scene to the "Construction phase" scene.
     */

    public void switchToConstruction() {
        if (constructionScene == null)
            constructionScene = createConstructionScene();
        primaryStage.setScene(constructionScene);
        centerStageOnScreen();
        primaryStage.show();
    }
}
