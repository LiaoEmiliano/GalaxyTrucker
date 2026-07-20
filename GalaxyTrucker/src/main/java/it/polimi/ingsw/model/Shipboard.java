package it.polimi.ingsw.model;

import it.polimi.ingsw.model.components.*;
import it.polimi.ingsw.visitors.ComponentTypeCheckVisitor;
import it.polimi.ingsw.visitors.ShipStatsVisitor;
import it.polimi.ingsw.visitors.SpecialComponentVisitor;
import it.polimi.ingsw.enums.AlienType;
import it.polimi.ingsw.enums.ConnectionType;
import it.polimi.ingsw.enums.Orientation;

import java.io.Serial;
import java.io.Serializable;
import java.util.*;

public class Shipboard implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    public static final int ROWS = 5;
    public static final int COLS = 7;
    private final Component[] reservedComponents;
    private Component[][] space;
    private int totalAstronauts;
    private int batteries;
    private boolean[] protections;  //Pink is in the position 0, Golden is in the position 1, check Enum AlienType
    private static final int START_ROW = 2;
    private static final int START_COL = 3;
    private boolean firstComponentLaunched = false;
    private int level;
    private int[] previousComponentPositions = {2, 3};

    //Constructor
    public Shipboard(int level, Component cabin) {
        reservedComponents = new Component[2];
        space = new Component[ROWS][COLS];
        totalAstronauts = 0;
        protections = new boolean[4];
        batteries = 0;
        this.level = level;
        initialize(level, cabin);
        reservedComponents[0] = new Empty();
        reservedComponents[1] = new Empty();
    }

    public Shipboard(Shipboard other, List<int[]> group) {
        this.reservedComponents = new Component[2];
        reservedComponents[0] = new Empty();
        reservedComponents[1] = new Empty();
        this.space = new Component[ROWS][COLS];
        initialize(other.level, other.getComponent(2, 3));
        this.level = other.level;
        this.space[2][3] = new Empty();
        for (int[] coordinates : group) {
            int row = coordinates[0];
            int col = coordinates[1];
            this.space[row][col] = other.space[row][col];
        }
    }


    /**
     * Update the presence of alien
     */


    public boolean[] checkAlienPermits() {
        ArrayList<Cabin> cabins = getCabins();
        boolean[] alienPermits = new boolean[]{false, false};

        for (Cabin cabin : cabins) {
            int row = cabin.getRow();
            int col = cabin.getCol();

            cabin.updateAlienPermit(AlienType.Power, false);
            cabin.updateAlienPermit(AlienType.Speed, false);

            for (Orientation orientation : Orientation.values()) {
                int new_row = row + orientation.rowOffset;
                int new_col = col + orientation.colOffset;
                if (new_row >= 0 && new_row < ROWS && new_col >= 0 && new_col < COLS) {
                    ComponentTypeCheckVisitor visitor = new ComponentTypeCheckVisitor(LifeSuppSys.class);
                    space[new_row][new_col].accept(visitor);
                    if (visitor.isMatch()) {
                        cabin.updateAlienPermit(visitor.getAlienType(), true);
                        alienPermits[visitor.getAlienType().value] = true;
                    }
                }
            }

            cabin.updateAlienPresence();
        }

        return alienPermits;
    }

    /**
     * Set the value in alienPresence before the travelPhase
     */
    public void prepareToTravel() {
        ArrayList<Cabin> cabins = getCabins();
        for (Cabin cabin : cabins) {
            cabin.initialize();
            if (cabin.getAlienType() != AlienType.None) {
                getSpecialComponents().isAlienPresent(cabin.getAlienType());
                //   this.alienPresence[cabin.getAlienType().value] = true;
            }
        }
    }

    // Copy function
    public Shipboard(Shipboard other) {
        this.totalAstronauts = other.totalAstronauts;
        this.batteries = other.batteries;
        this.firstComponentLaunched = other.firstComponentLaunched;
        this.protections = other.protections;
        // this.alienPresence = other.alienPresence;
        this.level = other.level;

        Component[] newReservedComponents = new Component[2];
        for (int i = 0; i < other.reservedComponents.length; i++) {
            newReservedComponents[i] = other.reservedComponents[i];
        }

        this.reservedComponents = newReservedComponents;
        this.space = new Component[other.space.length][];
        for (int i = 0; i < other.space.length; i++) {
            this.space[i] = new Component[other.space[i].length];
            for (int j = 0; j < other.space[i].length; j++) {
                this.space[i][j] = other.space[i][j];
            }
        }
    }

    private void initialize(int level, Component cabin) {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                space[i][j] = new Empty();
            }
        }

        if (level == 0) {
            for (int i = 0; i < ROWS; i++) {
                space[i][0] = new UndefinedSpace();
                space[i][6] = new UndefinedSpace();
            }
            for (int i = 0; i < 2; i++) {
                space[i][1] = new UndefinedSpace();
                space[i][5] = new UndefinedSpace();
            }
            space[0][2] = new UndefinedSpace();
            space[0][4] = new UndefinedSpace();
            space[4][3] = new UndefinedSpace();
        }

        if (level == 2) {
            for (int j = 0; j < 2; j++) {
                for (int i = 0; i < 2 - j; i++) {
                    space[i][j] = new UndefinedSpace();
                }
            }

            space[0][5] = new UndefinedSpace();
            space[0][6] = new UndefinedSpace();
            space[1][6] = new UndefinedSpace();
            space[0][3] = new UndefinedSpace();
            space[4][3] = new UndefinedSpace();
        }

        space[START_ROW][START_COL] = cabin;
    }

    /**
     * Launch the component to the selected space, checking whether it's possible or not,
     * if it's possible, it automatically connects the component to launch to the adjacent
     * components.
     *
     * @param toLaunch the component to launch to the shipboard
     * @param row      the row of the space where launch the component
     * @param col      the col of the space where launch the component
     * @return whether it's launched successfully or not
     * @author Simone Pan
     */
    public boolean launchComponent(Component toLaunch, int row, int col) {
        if (level == 0) {
            boolean specialPresence = false;
            boolean canLaunch = false;


            if (!space[row][col].isEmpty()) {
                return false;
            }

            for (Orientation orientation : Orientation.values()) {
                Component adjacentComponent = getAdjacentSpace(row, col, orientation);

                if (!adjacentComponent.isEmpty() && !adjacentComponent.isUndefinedSpace()) {
                    if (toLaunch.getConnectionType(orientation) == ConnectionType.Special) {
                        return false;
                    }
                    if (adjacentComponent.getConnectionType(orientation.getMirrorOrientation()) == ConnectionType.Special) {
                        return false;
                    }
                    if (toLaunch.getConnectionType(orientation) == ConnectionType.None) {
                        continue;
                    }
                    if (adjacentComponent.getConnectionType(orientation.getMirrorOrientation()) == ConnectionType.None) {
                        continue;
                    }
                    if(adjacentComponent.getConnectionType(orientation.getMirrorOrientation()) == ConnectionType.Universal) {
                        canLaunch = true;
                        continue;
                    }
                    if(toLaunch.getConnectionType(orientation) == ConnectionType.Universal){
                        canLaunch = true;
                        continue;
                    }
                    if (toLaunch.getConnectionType(orientation) != adjacentComponent.getConnectionType(orientation.getMirrorOrientation())) {
                        return false;
                    }else{
                        canLaunch = true;
                        break;
                    }
                }

            }

            if(canLaunch) {
                getPreviousComponent().setRemovable(false);
                space[row][col] = toLaunch;
                toLaunch.setRow(row);
                toLaunch.setCol(col);

                this.firstComponentLaunched = true;
                previousComponentPositions = new int[]{row, col};
                toLaunch.setLaunched(true);
                return true;
            }else{
                return false;
            }

        } else {
            if (space[row][col].isEmpty()) {
                for (Orientation orientation : Orientation.values()) {
                    Component adjacentComp = getAdjacentSpace(row, col, orientation);
                    if (!adjacentComp.isEmpty() && !adjacentComp.isUndefinedSpace()) {
                        if (adjacentComp.getConnectionType(orientation.getMirrorOrientation()) == ConnectionType.Special) {
                            return false;
                        }
                        if (toLaunch.getConnectionType(orientation) == ConnectionType.Special) {
                            return false;
                        }
                    }
                }

                getPreviousComponent().setRemovable(false);

                space[row][col] = toLaunch;
                toLaunch.setRow(row);
                toLaunch.setCol(col);

                this.firstComponentLaunched = true;
                previousComponentPositions = new int[]{row, col};
                toLaunch.setLaunched(true);
                return true;
            } else
                return false;
        }
    }

    private Component getAdjacentSpace(int row, int col, Orientation orientation) {
        if (row + orientation.rowOffset < 0 || row + orientation.rowOffset > 4 || col + orientation.colOffset > 6 || col + orientation.colOffset < 0)
            return new UndefinedSpace();
        return space[row + orientation.rowOffset][col + orientation.colOffset];
    }


    /**
     * Replace the component in the indicated space with an empty
     */

    public void loseComponent(int row, int col) {
        space[row][col] = new Empty();
    }

    /**
     * Finds all distinct groups of connected components on the board based on valid physical connections.
     *
     * @return A List where each element is a List of coordinates (int[]{row, col}) representing one connected group.
     * Returns an empty list if there are no non-empty components.
     */
    public List<List<int[]>> getConnectedGroups() {
        List<List<int[]>> groups = new ArrayList<>();
        boolean[][] visited = new boolean[ROWS][COLS];

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (!space[r][c].isUndefinedSpace() && !space[r][c].isEmpty() && !visited[r][c]) {
                    List<int[]> currentGroup = new ArrayList<>();
                    Queue<int[]> queue = new LinkedList<>();

                    queue.offer(new int[]{r, c});
                    visited[r][c] = true;

                    while (!queue.isEmpty()) {
                        int[] currentCoords = queue.poll();
                        currentGroup.add(currentCoords); // Add current component to the group
                        int curr_r = currentCoords[0];
                        int curr_c = currentCoords[1];
                        Component currentComp = space[curr_r][curr_c];

                        // Explore neighbors using Orientation offsets
                        for (Orientation orientation : Orientation.values()) { // Iterate through enum values
                            int next_r = curr_r + orientation.rowOffset; // Use offset from enum
                            int next_c = curr_c + orientation.colOffset; // Use offset from enum

                            // Check bounds, if neighbor exists, is not empty, and not visited
                            if (next_r >= 0 && next_r < ROWS && next_c >= 0 && next_c < COLS &&
                                    !space[next_r][next_c].isUndefinedSpace() && !space[next_r][next_c].isEmpty() &&
                                    !visited[next_r][next_c]) {

                                Component neighborComp = space[next_r][next_c];
                                // Orientation to neighbor is the current 'orientation' variable
                                // Check for valid physical connection before adding to queue
                                if (checkPhysicalConnection(currentComp, neighborComp, orientation)) {
                                    visited[next_r][next_c] = true;
                                    queue.offer(new int[]{next_r, next_c});
                                }
                            }
                        }
                    }
                    groups.add(currentGroup); // Add the completed group to the list of groups
                }
            }
        }
        return groups;
    }

    /**
     * Helper method to check if two adjacent components have compatible connections facing each other.
     */
    private boolean checkPhysicalConnection(Component comp1, Component comp2, Orientation orientationFrom1To2) {
        if (comp1.isUndefinedSpace() || comp2.isUndefinedSpace() || orientationFrom1To2 == null || comp1.isEmpty() || comp2.isEmpty()) {
            return false;
        }
        Orientation orientationFrom2To1 = orientationFrom1To2.getMirrorOrientation();
        if (orientationFrom2To1 == null) return false; // Should not happen

        ConnectionType type1 = comp1.getConnectionType(orientationFrom1To2);
        ConnectionType type2 = comp2.getConnectionType(orientationFrom2To1);

        // Rule 1: If either side has no connection, they are not connected.
        if (type1 == ConnectionType.None || type2 == ConnectionType.None) {
            return false;
        }
        // Rule 2: If one is Universal, the other must not be None.
        if ((type1 == ConnectionType.Universal && type2 != ConnectionType.None) ||
                (type2 == ConnectionType.Universal && type1 != ConnectionType.None)) {
            return true;
        }
        // Rule 3: If neither is Universal, they must match exactly.
        if (type1 != ConnectionType.Universal && type2 != ConnectionType.Universal && type1 == type2) {
            return true;
        }
        // Otherwise, they are not connected.
        return false;
    }

    /**
     * Reserve the given component
     *
     * @param component the component that need to be reserved
     * @return a boolean that show if the process ended with success
     */

    public boolean reserveComponent(Component component) {
        // Reserve the selected component
        for (int i = 0; i < this.reservedComponents.length; i++) {
            if (reservedComponents[i].isEmpty()) {
                reservedComponents[i] = component;
                if (getPreviousComponent().equals(component)) {
                    emptyPreviousComponent();
                }
                component.setReserved(true);
                component.setLaunched(false);
                return true;
            }
        }

        return false;
    }

    /**
     * Use the amount of energy indicated by batteryConsumption
     *
     * @param batteryConsumption the amount of energy that need to be consumed
     */

    public void consumeBattery(int batteryConsumption) {
        ArrayList<Battery> batteries = getBatteries();
        for (Battery battery : batteries) {
            if (battery.getRemainingBatteryAmount() >= batteryConsumption) {
                battery.consumeBattery(batteryConsumption);
            } else {
                batteryConsumption -= battery.getRemainingBatteryAmount();
                battery.setRemainingBatteryAmount(0);
            }
        }
    }


    /**
     * Getter of Batteries
     */
    public ArrayList<Battery> getBatteries() {
        return getSpecialComponents().getBatteries();
    }

    /**
     * Show the presence of a cannon in the given colon and orientation
     *
     * @param col       index of colon
     * @param fromWhere the orientation considered
     * @return a boolean that shows the presence of cannon
     */

    public boolean cannonPresenceByCol(int col, Orientation fromWhere) {
        switch (fromWhere) {
            case North -> {
                for (int i = 0; i < ROWS; i++) {
                    ComponentTypeCheckVisitor typeCheckVisitor = new ComponentTypeCheckVisitor(Cannon.class);
                    space[i][col].accept(typeCheckVisitor);
                    if (typeCheckVisitor.isMatch() && space[i][col].getOrientation() == fromWhere) {
                        return true;
                    }
                }
            }
            case South -> {
                for (int i = -1; i < 2; i++) {
                    for (int j = 0; j < ROWS; j++) {
                        ComponentTypeCheckVisitor typeCheckVisitor = new ComponentTypeCheckVisitor(Cannon.class);
                        space[j][col + i].accept(typeCheckVisitor);
                        if (typeCheckVisitor.isMatch() && space[i][col].getOrientation() == fromWhere) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    /**
     * Show the presence of a double cannon in the given colon and orientation
     *
     * @param col       index of colon
     * @param fromWhere the orientation considered
     * @return a boolean that shows the presence of double cannon
     */
    public boolean doubleCannonPresenceByCol(int col, Orientation fromWhere) {
        switch (fromWhere) {
            case North -> {
                for (int i = 0; i < ROWS; i++) {
                    ComponentTypeCheckVisitor typeCheckVisitor = new ComponentTypeCheckVisitor(DoubleCannon.class);
                    space[i][col].accept(typeCheckVisitor);
                    if (typeCheckVisitor.isMatch() && space[i][col].getOrientation() == fromWhere) {
                        return true;
                    }
                }
            }
            case South -> {
                for (int i = -1; i < 2; i++) {
                    if (col + i < 0 || col + i >= COLS) continue;
                    for (int j = 0; j < ROWS; j++) {
                        ComponentTypeCheckVisitor typeCheckVisitor = new ComponentTypeCheckVisitor(DoubleCannon.class);
                        space[j][col + i].accept(typeCheckVisitor);
                        if (typeCheckVisitor.isMatch() && space[j][col + i].getOrientation() == fromWhere) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    /**
     * Show the presence of a cannon in the given row and orientation
     *
     * @param row       index of row
     * @param fromWhere the orientation considered
     * @return a boolean that shows the presence of cannon
     */

    public boolean cannonPresenceByRow(int row, Orientation fromWhere) {
        for (int i = -1; i < 2; i++) {
            if (row + i < 0 || row + i >= ROWS) continue;
            for (int j = 0; j < COLS; j++) {
                ComponentTypeCheckVisitor typeCheckVisitor = new ComponentTypeCheckVisitor(Cannon.class);
                space[row + i][j].accept(typeCheckVisitor);
                if (typeCheckVisitor.isMatch() && space[row + i][j].getOrientation() == fromWhere) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Show the presence of a double cannon in the given row and orientation
     *
     * @param row       index of colon
     * @param fromWhere the orientation considered
     * @return a boolean that shows the presence of double cannon
     */

    public boolean doubleCannonPresenceByRow(int row, Orientation fromWhere) {
        for (int i = -1; i < 2; i++) {
            if (row + i < 0 || row + i >= ROWS) continue;
            for (int j = 0; j < COLS; j++) {
                ComponentTypeCheckVisitor typeCheckVisitor = new ComponentTypeCheckVisitor(DoubleCannon.class);
                space[row + i][j].accept(typeCheckVisitor);
                if (typeCheckVisitor.isMatch() && space[row + i][j].getOrientation() == fromWhere) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Calculates and get the affected component
     *
     * @param index     the index for colon/row
     * @param fromWhere the orientation considered
     * @return the affected component
     */

    public Component getAffectedComponent(int index, Orientation fromWhere) {
        return switch (fromWhere) {
            case North -> {
                for (int i = 0; i < ROWS; i++) {
                    if (!space[i][index].isEmpty() && !space[i][index].isUndefinedSpace()) {
                        yield space[i][index];
                    }
                }
                yield new Empty();
            }
            case South -> {
                for (int i = ROWS - 1; i >= 0; i--) {
                    if (!space[i][index].isEmpty() && !space[i][index].isUndefinedSpace()) {
                        yield space[i][index];
                    }
                }
                yield new Empty();
            }
            case West -> {
                for (int i = 0; i < COLS; i++) {
                    if (!space[index][i].isEmpty() && !space[index][i].isUndefinedSpace()) {
                        yield space[index][i];
                    }
                }
                yield new Empty();
            }
            case East -> {
                for (int i = COLS - 1; i >= 0; i--) {
                    if (!space[index][i].isEmpty() && !space[index][i].isUndefinedSpace()) {
                        yield space[index][i];
                    }
                }
                yield new Empty();
            }
            default -> new Empty();
        };
    }

    public Component[] getReservedComponents() {
        return reservedComponents;
    }


    /**
     * Get the reserved component by the given position
     *
     * @param pos the index of the component
     * @return component in the considered position
     */

    public Component getReservedComponentByPos(int pos) {
        return reservedComponents[pos];
    }

    /**
     * Get component by the given row index and the colon index
     *
     * @param row the row index
     * @param col the colon index
     * @return a component with row and col as indexes in space, if the parameters are not valid
     * it would an Empty
     */

    public Component getComponent(int row, int col) {
        if (row >= 0 && row < space.length && col >= 0 && col < space[0].length)
            return space[row][col];
        else
            return new Empty();
    }

    /**
     * Get the double engines' number
     *
     * @return the number of double engine
     */

    public int getNumDoubleEngines() {
        return getShipStats().getNumDoubleEngines();
    }


    /**
     * Verify if the amount declared is possible to activate
     *
     * @param toActivate the amount of double engine that wants to activate
     * @return a boolean that shows if the activation of that amount is possible or not
     */
    public boolean enoughDoubleEngines(int toActivate) {
        return getNumDoubleEngines() >= toActivate;
    }

    /**
     * Calculates the speed of shipboard without counting double engines
     *
     * @return an integer for the base speed
     */

    public int getBaseSpeed() {
        int baseSpeed = getShipStats().getBaseSpeed();

        if (getSpecialComponents().isAlienPresent(AlienType.Speed) && baseSpeed > 0) {
            baseSpeed -= AlienType.ALIEN_SPEED;
        }
        return baseSpeed;
    }


    /**
     * Calculate the speed with activation of the given amount of double engine
     *
     * @param toActivate the amount of double engine to activate
     * @return an integer for speed gained with activation
     */
    public int getActivatedSpeed(int toActivate) {
        int activatedSpeed = getShipStats().getActivatedSpeed(toActivate);
        if (getSpecialComponents().isAlienPresent(AlienType.Speed) && activatedSpeed > 0) {
            activatedSpeed += AlienType.ALIEN_SPEED;
        }
        return activatedSpeed;
    }


    /**
     * Get the number of double cannons in the given orientation
     *
     * @param orientation the considered orientation for the calculation
     * @return the number of double cannons in the given orientation
     */
    public int getNumDoubleCannonsByOrientation(Orientation orientation) {
        return getShipStats().getNumDoubleCannonsByOrientation(orientation);
    }

    /**
     * Get the number of double cannons in the all orientation
     *
     * @return the number of double cannons in the all orientation
     */

    public int getTotalNumDoubleCannon() {
        return getShipStats().getNumDoubleCannons();
    }

    /**
     * Get the number of base power in the given orientation
     *
     * @param orientation the considered orientation for the calculation
     * @return the number of base power in the given orientation
     */

    public double getBasePowerByOrientation(Orientation orientation) {
        double basePower = getShipStats().getBasePowerByOrientation(orientation);
        if (getSpecialComponents().isAlienPresent(AlienType.Power) && basePower > 0) {
            basePower += AlienType.ALIEN_POWER;
        }
        return basePower;
    }

    /**
     * Show the presence of an alien of given type
     *
     * @param alienType the type of alien that want to know if there is any on shipboard
     * @return a boolean that shows if the alien of given type is present on the shipboard or not
     */

    public boolean isAlienPresent(AlienType alienType) {
        checkAlienPermits();
        return getSpecialComponents().isAlienPresent(alienType);
    }

    /**
     * Calculate the total base power of the shipboard
     *
     * @return total of base power
     */
    public double getTotalBasePower() {
        double totalBasePower = getShipStats().getBasePower();
        if (totalBasePower > 0 && isAlienPresent(AlienType.Power)) {
            totalBasePower += AlienType.ALIEN_POWER;
        }
        return totalBasePower;
    }

    /**
     * Calculates the gained power with activation
     *
     * @param toActivate the amount of double cannon to activate
     * @return the additional power got with activation
     */

    public double getActivatedPower(int toActivate) {
        double totalPower = getShipStats().getActivatedPower(toActivate);


        if (totalPower > 0 && getSpecialComponents().isAlienPresent(AlienType.Power)) {
            totalPower += AlienType.ALIEN_POWER;
        }

        return totalPower;
    }

    /**
     * Calculates the max power in the given orientation
     *
     * @param orientation the considered orientation
     * @return the maximal power reachable in the given orientation
     */

    public double getMaxPowerByOrientation(Orientation orientation) {
        double maxPower = getShipStats().getMaxPowerByOrientation(orientation);

//        if (maxPower > 0 && alienPresence[AlienType.Power.value]) {
//            maxPower += AlienType.ALIEN_POWER;
//        }
        if (maxPower > 0 && getSpecialComponents().isAlienPresent(AlienType.Power)) {
            maxPower += AlienType.ALIEN_POWER;
        }
        return maxPower;
    }

    public Component[][] getSpace() {
        return space;
    }

    /**
     * Verify the possibility of an activation that costs the amount of energy given
     *
     * @param amount the quantity of energy that wants to spend
     * @return a boolean that shows if the situation request is possible or not
     */

    public boolean enoughBatteries(int amount) {
        return getRemainingBatteryAmount() >= amount;
    }


    /**
     * Calculates the total number of astronauts in shipboard
     *
     * @return the total number of astronauts in shipboard
     */
    public int getTotalAstronauts() {
        ArrayList<Cabin> cabins = getCabins();
        int totalAstronauts = 0;
        for (Cabin cabin : cabins) {
            totalAstronauts += cabin.getNumAstronauts();
        }
        return totalAstronauts;
    }

    public void setTotalAstronauts(int totalAstronauts) {
        this.totalAstronauts = totalAstronauts;
    }

    /**
     * Calculates the amount of exposed connection in the shipboard
     *
     * @return the quantity of exposed connection
     */

    public int getExposedConnectionsQuantity() {
        int exposedConnectionQuantity = 0;

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (space[row][col].isEmpty() || space[row][col].isUndefinedSpace()) {
                    for (Orientation orientation : Orientation.values()) {
                        Component adjacentComponent = getAdjacentSpace(row, col, orientation);

                        if (!adjacentComponent.isEmpty() && !adjacentComponent.isUndefinedSpace()) {
                            Orientation mirrorOrientation = orientation.getMirrorOrientation();
                            ConnectionType connectionType = adjacentComponent.getConnectionType(mirrorOrientation);
                            if (connectionType != ConnectionType.None && connectionType != ConnectionType.Special) {
                                exposedConnectionQuantity++;
                            }
                        }
                    }
                }
            }
        }
        return exposedConnectionQuantity;
    }

    public int getRemainingBatteryAmount() {
        return getShipStats().getRemainingBatteryAmount();
    }

    public boolean isFirstComponentLaunched() {
        return firstComponentLaunched;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    /**
     * Calculates the maximal total speed reachable
     *
     * @return the maximal total speed reachable
     */

    public int getMaxSpeed() {
        int maxSpeed = getShipStats().getMaxSpeed();

//        if (maxSpeed > 0 && alienPresence[AlienType.Speed.value]) {
//            maxSpeed += AlienType.ALIEN_SPEED;
//        }
        if (maxSpeed > 0 && getSpecialComponents().isAlienPresent(AlienType.Speed)) {
            maxSpeed += AlienType.ALIEN_SPEED;
        }
        return maxSpeed;
    }

    /**
     * Make the visitor visit all the shipboard
     *
     * @return the visitor
     */
    public ShipStatsVisitor getShipStats() {
        ShipStatsVisitor visitor = new ShipStatsVisitor();
        for (Component[] components : space) {
            for (Component component : components) {
                component.accept(visitor);
            }
        }
        return visitor;
    }


    /**
     * Calculates the maximal total power reachable
     *
     * @return the maximal total power reachable
     */

    public double getTotalMaxPower() {
        double maxPower = getShipStats().getMaxPower();
//        if (alienPresence[AlienType.Power.value] && maxPower > 0) {
//            maxPower += AlienType.ALIEN_POWER;
//        }
        if (getSpecialComponents().isAlienPresent(AlienType.Power) && maxPower > 0) {
            maxPower += AlienType.ALIEN_POWER;
        }

        return maxPower;
    }

    /**
     * Calculate the number of available storage in the shipboard
     *
     * @return an array of dimension 2, first cell indicates the available space in
     * red storage and the second cell for other storages
     */

    public int[] getNumStorage() {
        int[] availableSpaces = new int[2];
        ShipStatsVisitor visitor = getShipStats();
        availableSpaces[0] = visitor.getAvailableRedGoodSpace();
        availableSpaces[1] = visitor.getAvailableOtherGoodSpace();
        return availableSpaces;
    }

    /**
     * Verify if there are more or equal number of double cannon than the answer
     *
     * @param answer the amount of double cannons that want to check the presence
     * @return a boolean that shows if the number of double cannon in input is lower than
     * the total or not
     */

    public boolean enoughDoubleCannons(int answer) {
        return getTotalNumDoubleCannon() >= answer;
    }

    /**
     * Shows if there are any shields in the considered orientation
     *
     * @param orientation the considered orientation
     * @return a boolean that says if the shield is present or not
     */

    public boolean isShieldPresent(Orientation orientation) {
        return getSpecialComponents().isShieldPresent(orientation);
    }

    public ArrayList<Cabin> getCabins() {
        return getSpecialComponents().getCabins();
    }

    public SpecialComponentVisitor getSpecialComponents() {
        SpecialComponentVisitor visitor = new SpecialComponentVisitor();
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                space[i][j].accept(visitor);
            }
        }
        return visitor;
    }

    public ArrayList<Storage> getOtherStorages() {
        return getSpecialComponents().getOtherStorages();
    }

    public ArrayList<Storage> getRedStorages() {
        return getSpecialComponents().getRedStorages();
    }


    /**
     * Calculates and return the total goods in the shipboard
     *
     * @return an arraylist of good that contains all goods on board
     */
    public ArrayList<Good> getAllGoodsOnBoard() {
        return getSpecialComponents().getAllGoods();
    }

    /**
     * Calculate and return the cabins connected together with other cabin
     *
     * @return an arraylist of cabins that gives the all cabins that satisfies the
     * condition given, being connected to one or more other cabins
     */
    public ArrayList<Cabin> getCabinConnectedTogether() {
        ArrayList<Cabin> result = new ArrayList<>();
        ArrayList<Cabin> cabins = this.getCabins();

        if (cabins.size() < 2) {
            return result;
        }
        for (int i = 0; i < cabins.size(); i++) {
            Cabin c = cabins.get(i);
            if (c.getNumAstronauts() == 0) {
                continue;
            }
            for (int j = i + 1; j < cabins.size(); j++) {
                Cabin c2 = cabins.get(j);
                if (c2.getNumAstronauts() == 0 && !c2.isAlienPresent()) {
                    continue;
                }
                int rowDiff = Math.abs(c.getRow() - c2.getRow());
                int colDiff = Math.abs(c.getCol() - c2.getCol());
                if (rowDiff == 1 && colDiff == 0) {
                    if (!result.contains(c)) {
                        result.add(c);
                    }
                    if (!result.contains(c2)) {
                        result.add(c2);
                    }
                } else if (rowDiff == 0 && colDiff == 1) {
                    if (!result.contains(c)) {
                        result.add(c);
                    }
                    if (!result.contains(c2)) {
                        result.add(c2);
                    }
                }
            }
        }
        return result;
    }

    public int[] getPreviousComponentPositions() {
        return previousComponentPositions;
    }

    public void setPreviousComponentPositions(int[] previousComponentPositions) {
        this.previousComponentPositions = previousComponentPositions;
    }

    public Component getPreviousComponent() {
        int row = previousComponentPositions[0];
        int col = previousComponentPositions[1];
        if (row != -1) {
            return space[row][col];
        } else
            return new Empty();
    }

    public void emptyPreviousComponent() {
        int row = previousComponentPositions[0];
        int col = previousComponentPositions[1];
        space[row][col] = new Empty();
    }

    public ArrayList<Storage> getAllStorages() {
        ArrayList<Storage> storages = getOtherStorages();
        storages.addAll(getRedStorages());
        return storages;
    }

    public int getNumHuman() {
        return getSpecialComponents().getNumHunman();
    }

    @Override
    public Shipboard clone() {
        try {
            Shipboard clone = (Shipboard) super.clone();
            return clone;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }

    public boolean isEmpty() {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                if (!space[i][j].isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }
}
