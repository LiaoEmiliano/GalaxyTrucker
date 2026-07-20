package it.polimi.ingsw.view.gui;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Stage;


public class GuiApplication extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        GUI gui = new GUI();
        SceneManager sceneManager = new SceneManager(primaryStage,gui);
        gui.setSceneManager(sceneManager);
        sceneManager.switchToConnectLobby();
        primaryStage.show();
        
        centerStageOnScreen(primaryStage);
        sceneManager.markInitialLaunchCompleted();
    }
    
    /**
     * Center the stage on screen
     */
    private void centerStageOnScreen(Stage stage) {
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        
        double centerX = screenBounds.getMinX() + (screenBounds.getWidth() - stage.getWidth()) / 2;
        double centerY = screenBounds.getMinY() + (screenBounds.getHeight() - stage.getHeight()) / 2;
        
        stage.setX(centerX);
        stage.setY(centerY);
    }


}
