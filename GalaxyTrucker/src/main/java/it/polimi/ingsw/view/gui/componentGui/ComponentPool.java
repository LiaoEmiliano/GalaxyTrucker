package it.polimi.ingsw.view.gui.componentGui;

import it.polimi.ingsw.model.ComponentSet;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.model.components.Component;
import it.polimi.ingsw.view.gui.GUI;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ComponentPool {
    private final Map<Component,ComponentView> componentViewList=new HashMap<>();
    private final ObjectProperty<Component> selectedComponent=new SimpleObjectProperty<>();
    private ArrayList<ComponentView> startCabin=new ArrayList<>();
    private GUI gui;

    public ComponentPool(ComponentSet componentSet) {
        Platform.runLater(()->{
            for(Component component : componentSet.getHiddenComponents()) {
                ComponentView view = new ComponentView(component,selectedComponent,gui);
                componentViewList.put(component,view);
            }

            for(Component component : ComponentSet.getStartingCabins()) {
                ComponentView view = new ComponentView(component,selectedComponent,gui);
                componentViewList.put(component,view);
                startCabin.add(view);
            }
        });

    }

    public void setGui(GUI gui) {
        this.gui = gui;
    }

    public Map<Component, ComponentView> getComponentViewList() {
        return componentViewList;
    }

    /**
     * add new component in component pool if it is not present in pool
     * @param component add new component in component pool
     */

    public void addToComponentPool(Component component) {
        if(!componentViewList.containsKey(component)){
            ComponentView view = new ComponentView(component,selectedComponent,gui);
            componentViewList.put(component,view);
        }
    }

    public void updateComponentPool(ArrayList<Component> components) {
        for(Component component : components) {
            ComponentView view = componentViewList.get(component);
            if(view != null) {
                view.setComponent(component);
            }
        }
    }

    /**
     * updates component's view associated to the component model
     * @param player update components model for each component view
     */
    public void updateComponentPool(Player player) {
        Component[][] space = player.getShipboard().getSpace();
        for(Component[] components : space) {
            for(Component c : components) {
                ComponentView view = componentViewList.get(c);
                if(view != null) {
                    view.setComponent(c);
                }
            }
        }

        for(Component component : player.getShipboard().getReservedComponents()){
            ComponentView view = componentViewList.get(component);
            if(view != null) {
                view.setComponent(component);
            }
        }
    }

    public void removeFromComponentPool(Component component) {
        ComponentView view = componentViewList.get(component);
        if(view != null){
            componentViewList.remove(component);
        }
    }

}
