package it.polimi.ingsw.model;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import it.polimi.ingsw.App;
import it.polimi.ingsw.model.components.*;
import it.polimi.ingsw.enums.AlienType;
import it.polimi.ingsw.enums.ConnectionType;
import it.polimi.ingsw.enums.GoodColour;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Component set contains all available components during construction phase.
 */
public class ComponentSet implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    private ArrayList<Component> hiddenComponents;
    private ArrayList<Component> revealedComponents;
    private static ArrayList<Component> STARTING_CABINS = new ArrayList<>() {
        {
            for (int i = 0; i < 4; i++) {
                StartingCabin cabin = new StartingCabin(new ConnectionType[]{ConnectionType.Universal, ConnectionType.Universal, ConnectionType.Universal, ConnectionType.Universal});
                add(cabin);
            }
        }
    };

    private static final String PATH = "/componentSet.json";

    /**
     * Constructor of ComponentSet
     */
    public ComponentSet() {
        this.hiddenComponents = new ArrayList<>();
        this.revealedComponents = new ArrayList<>();
    }

    /**
     * Returns list of startCabins
     */
    public static ArrayList<Component> getStartingCabins() {
        return STARTING_CABINS;
    }

    /**
     * Initialize all components reading from a JSON file
     */
    public void init(int level) {
        Gson gson = new Gson();
        try {
            InputStream inputStream = App.class.getResourceAsStream("/componentSet.json");
            assert inputStream != null;
            InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
            BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
            JsonObject jsonObject = gson.fromJson(bufferedReader, JsonObject.class);
            JsonArray componentsArray = jsonObject.get("components").getAsJsonArray();
            JsonArray connectionsArray;

            for (int i = 0; i < componentsArray.size() - 1; i++) {
                JsonObject singleJObject = componentsArray.get(i).getAsJsonObject();
                connectionsArray = singleJObject.get("connections").getAsJsonArray();
                ConnectionType[] connections = new ConnectionType[4];

                if(level == 0 && singleJObject.get("type").getAsString().equals("LifeSuppSys")){
                    continue;
                }

                for (int j = 0; j < connections.length; j++) {
                    connections[j] = ConnectionType.valueOf(connectionsArray.get(j).getAsString());
                }

                switch (singleJObject.get("type").getAsString()) {
                    case "Battery":
                        hiddenComponents.add(new Battery(singleJObject.get("remainingPower").getAsInt(), connections));
                        break;
                    case "Cabin":
                        hiddenComponents.add(new Cabin(connections));
                        break;
                    case "Cannon":
                        if (singleJObject.get("basePower").getAsInt() == 1) {
                            hiddenComponents.add(new Cannon("Cannon", singleJObject.get("basePower").getAsInt(), connections, singleJObject.get("BatteryConsumption").getAsInt()));
                        } else {
                            hiddenComponents.add(new DoubleCannon(singleJObject.get("basePower").getAsInt(), connections, singleJObject.get("BatteryConsumption").getAsInt()));
                        }
                        break;
                    case "Engine":
                        if (singleJObject.get("baseSpeed").getAsInt() == 1) {
                            hiddenComponents.add(new Engine("Engine", singleJObject.get("baseSpeed").getAsInt(), connections, singleJObject.get("BatteryConsumption").getAsInt()));
                        } else {
                            hiddenComponents.add(new DoubleEngine(singleJObject.get("baseSpeed").getAsInt(), connections, singleJObject.get("BatteryConsumption").getAsInt()));
                        }
                        break;
                    case "LifeSuppSys":
                        hiddenComponents.add(new LifeSuppSys(AlienType.valueOf(singleJObject.get("color").getAsString()), connections));
                        break;

                    case "StartingCabin":
                        hiddenComponents.add(new Empty());
                        break;
                    case "Shield":
                        hiddenComponents.add(new Shield(connections));
                        break;
                    case "Storage":
                        hiddenComponents.add(new Storage(GoodColour.fromValue((singleJObject.get("color").getAsInt())), singleJObject.get("availableSpace").getAsInt(), connections));
                        break;
                    case "Tube":
                        hiddenComponents.add(new Tube(connections));
                        break;
                }
                hiddenComponents.getLast().setFrontPath("/components/GT-new_tiles_16_for web" + (i + 1) + ".jpg");
                hiddenComponents.getLast().setBackPath("/components/GT-new_tiles_16_for web157.jpg");

            }

            hiddenComponents.removeIf(c -> c.getName().equals("Empty"));
            if (level == 0) hiddenComponents.removeIf(c -> c.getName().equals("LifeSuppSys"));

        } catch (Exception e) {
            System.out.println("Error in reading componentSet.json");
            assert false;
        }
    }

    /**
     * Change the order of the components in the set
     */
    public void shuffle() {
        Collections.shuffle(this.hiddenComponents);
    }

    /**
     * Draw the first Card of the Set
     */
    public Component drawComponent() {
        if (hiddenComponents.isEmpty())
            return new Empty();
        else
            return hiddenComponents.removeFirst();
    }

    /**
     * Taking back a drawn component
     */
    public boolean returnComponent(Component componentReturned) {
        if (componentReturned.isEmpty()) return false;
        else this.revealedComponents.add(componentReturned);
        return true;
    }

    /**
     * If a component matches then return
     * Else return an empty component
     */
    public Component findRevealedComponent(int uid) {
        for (int i = 0; i < revealedComponents.size(); i++) {
            if (revealedComponents.get(i).getUid() == uid) {
                return revealedComponents.remove(i);
            }
        }

        return new Empty();
    }

    /**
     * Returns the list of revealed components
     */
    public ArrayList<Component> getRevealedComponents() {
        return revealedComponents;
    }

    /**
     * Returns the list of hidden components
     */
    public ArrayList<Component> getHiddenComponents() {
        return hiddenComponents;
    }


    public static void renewStartingCabins() {
        StartingCabin.renewPath();
        STARTING_CABINS = new ArrayList<>() {
            {
                for (int i = 0; i < 4; i++) {
                    StartingCabin cabin = new StartingCabin(new ConnectionType[]{ConnectionType.Universal, ConnectionType.Universal, ConnectionType.Universal, ConnectionType.Universal});
                    add(cabin);
                }
            }
        };
    }

}
