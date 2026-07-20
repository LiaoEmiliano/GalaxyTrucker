package it.polimi.ingsw.view.gui.componentGui;

import it.polimi.ingsw.model.components.Component;
import it.polimi.ingsw.view.gui.GUI;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.ImageView;
import javafx.scene.input.*;
import javafx.scene.layout.Pane;
import javafx.scene.image.Image;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

public class ComponentView extends Pane {

    private final ObjectProperty<Component> component;
    private ImageView imageView=new ImageView();
    private final double duration=200;
    private final RotateTransition rotateTransition=new RotateTransition(Duration.millis(duration), this);
    private ObjectProperty<Component> poolSelectedComponentProperty;
    private GUI gui;

    /**
     * Constructs a new ComponentView
     *
     * @param component                      component to be represented by this view.
     * @param poolSelectedComponentProperty  tracks the currently selected component in the pool.
     * @param gui                            main instance.
     */

    public ComponentView(Component component, ObjectProperty<Component> poolSelectedComponentProperty, GUI gui) {
        this.component = new SimpleObjectProperty<>();
        this.component.set(component);
        this.poolSelectedComponentProperty = poolSelectedComponentProperty;
        initComponent(component);
        setupHandler();
        this.gui=gui;
        this.setOnMouseClicked(this::onClickAction);
        //Todo set on drag dropped
    }

    /**
     * sets up drag-and-drop of a component's view
     */

    private void setupHandler() {
        setOnDragDetected(event -> {
            if (component.get().isLaunched()) {
                event.consume();
                return;
            }
            Dragboard dragboard = startDragAndDrop(TransferMode.MOVE);
            ClipboardContent content = new ClipboardContent();
            content.put(SupportView.COMPONENT_DATA_FORMAT, component.get());
            if (this.poolSelectedComponentProperty != null) {
                this.poolSelectedComponentProperty.set(component.get());
            }
            gui.putSelectedComponent(component.get());
            dragboard.setContent(content);
            SnapshotParameters parameters = new SnapshotParameters();
            dragboard.setDragView(this.snapshot(parameters, null), event.getX(), event.getY());
            event.consume();

        });

        setOnDragDone(event -> {
            if (this.poolSelectedComponentProperty != null) {
                this.poolSelectedComponentProperty.set(null);
            }
            event.consume();
        });

    }

    public ObjectProperty<Component> componentProperty() {
        return component;
    }

    /**
     * add image to component's view
     * @param component model to initialize the image
     */

    public void initComponent(Component component) {
        Platform.runLater(() -> {
            imageView.fitHeightProperty().bind(this.heightProperty());
            imageView.fitWidthProperty().bind(this.widthProperty());
            imageView.setPreserveRatio(true);
            imageView.setSmooth(true);
        });
        this.getChildren().add(imageView);
        String path = component.getFrontPath();
        Image image = new Image(path);
        imageView.setImage(image);
    }


    public Component getComponent() {
        return component.get();
    }

    public void setComponent(Component component) {
        this.component.set(component);
    }

    /**
     * handles click actions on the component view
     */

    public void onClickAction(MouseEvent event) {
        if(event.getButton()== MouseButton.SECONDARY && event.getClickCount()==1 && !component.get().isLaunched()) {
            if(rotateTransition.getStatus()== Animation.Status.RUNNING) return ;
            if(component.get().isReserved()){
                gui.rotateReservedComponent(component.get());
            }else {
                gui.rotateComponentInHand(component.get());
            }
            rotateTransition.setAxis(Rotate.Z_AXIS);
            double current=this.getRotate();
            rotateTransition.setFromAngle(current);
            rotateTransition.setToAngle(current-90);
            rotateTransition.setInterpolator(Interpolator.LINEAR);
            rotateTransition.play();
        }else if(event.getButton() == MouseButton.PRIMARY && event.getClickCount()==2 && component.get().isLaunched() && component.get().isRemovable() && !component.get().isReserved()){
            component.get().setLaunched(false);
            gui.returnToHand();
        }else if(event.getButton() == MouseButton.PRIMARY && event.getClickCount()==2 && component.get().isLaunched() && component.get().isRemovable() && component.get().isReserved()){
            component.get().setLaunched(false);
            gui.returnToReserveBox();
        }
    }

    /**
     * Bind the componentView safely to the new container
     * @param container target container
     */
    public void bindComponentViewToContainer(Pane container) {
        this.prefWidthProperty().unbind();
        this.prefHeightProperty().unbind();

        this.prefWidthProperty().bind(container.widthProperty());
        this.prefHeightProperty().bind(container.heightProperty());
    }

    /**
     * updates rotation visual of a component view
     * @param comp model to update
     */

    public void updateVisualRotation(Component comp) {
        if (comp == null) return;
        int targetAngle = switch (comp.getOrientation()) {
            case North -> 0;
            case East -> 90;
            case South -> 180;
            case West -> 270;
        };
        this.setRotate(targetAngle);
    }

    public void setReserved(boolean reserved) {
        component.get().setReserved(reserved);
    }

}
