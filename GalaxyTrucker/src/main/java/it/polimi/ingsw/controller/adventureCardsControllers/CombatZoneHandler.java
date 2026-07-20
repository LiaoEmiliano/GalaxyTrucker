package it.polimi.ingsw.controller.adventureCardsControllers;

import it.polimi.ingsw.message.*;
import it.polimi.ingsw.model.CannonFire;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.model.adventurecards.CombatZone;
import it.polimi.ingsw.model.components.Storage;
import it.polimi.ingsw.enums.Orientation;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * CombatZoneHandler handle input and output for the card CombatZone
 */
public class CombatZoneHandler extends CardHandler {
    @Serial
    private static final long serialVersionUID = 1L;
    private final CombatZone combatZone;
    private String currentCheck;
    private Client currentClient;
    private Player currentPlayer;
    private String currentPenalty;
    private final Map<Player, Double> powerAnswer;
    private final Map<Player, Integer> speedAnswer;
    private CannonFire currentAttack;
    private int playerIndex = 0;

    /**
     * Constructor of CombatZoneHandler
     */
    public CombatZoneHandler(CombatZone combatZone) {
        this.combatZone = combatZone;
        this.powerAnswer = new HashMap<>();
        this.speedAnswer = new HashMap<>();
    }

    @Override
    public void handleCard(ArrayList<Client> clients, ArrayList<Player> players) {
        setClients(clients);
        setPlayers(players);
        currentClient = clients.getFirst();
        currentPlayer = players.getFirst();
        currentCheck = combatZone.getChecks().removeFirst();
        if(players.size() == 1) {
            String msgForOthers = "Not enough players in combat zone!";
            for(Client client : clients) {
                try {
                    client.update(new MsgForOthers(msgForOthers, ""));
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
            }
            super.setEndProcess(true);
        }else {
            try {
                askForInput();
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Ask the player an input for current checked field
     */
    private void askForInput() throws RemoteException {
        switch (currentCheck) {
            case "Power" -> askForPower();
            case "Speed" -> askForSpeed();
            case "Astronauts" -> {
                resolvePenalty();
            }
        }
    }

    /**
     * Handle the player's answer
     */
    @Override
    public void managePlayerAnswer(Player player, int answer) throws RemoteException {
        switch (currentCheck) {
            case "Power" -> managePowerAnswer(answer);
            case "Speed" -> manageSpeedAnswer(answer);
        }
    }

    /**
     * Called when the check field is the power of players' shipBoards.
     * Check if the currentPlayer has doubleCannon and the number of remaining batteries, then
     * ask the player how many double cannon want to activate.
     */
    private void askForPower() throws RemoteException {
        StringBuilder inputRequestBuilder = new StringBuilder("Other players' power:\n");
        for (Player player : powerAnswer.keySet()) {
            inputRequestBuilder.append("[").append(player.getNickname()).append("] --> ").append(powerAnswer.get(player)).append("\n");
        }
        String inputRequest = inputRequestBuilder.toString();
        currentClient.update(new CardProcessInfo(inputRequest));

        String msgToOthers = "Waiting for the player [" + currentPlayer.getNickname() + "]'s answer";
        sendMsgToOthers(msgToOthers, currentPlayer);

        int numDoubleCannons = currentPlayer.getShipboard().getTotalNumDoubleCannon();
        int numRemainingBatteries = currentPlayer.getShipboard().getRemainingBatteryAmount();
        if (numDoubleCannons > 0) {
            if (numRemainingBatteries > 0) {
                inputRequest = "You have:\n "
                        + "[Double cannons] --> [" + currentPlayer.getShipboard().getTotalNumDoubleCannon() + "]\n"
                        + "[Batteries] --> [" + currentPlayer.getShipboard().getRemainingBatteryAmount() + "]\n"
                        + "Each of the first [" + currentPlayer.getShipboard().getNumDoubleCannonsByOrientation(Orientation.North)
                        + "] double cannons each grants [1] power, each additional cannon grants [0.5] power."
                        + "[Base power] --> [" + currentPlayer.getShipboard().getTotalBasePower() + "]\n"
                        + "[Max power] --> [" + currentPlayer.getShipboard().getTotalMaxPower() + "]\n"
                        + "How many double cannon do you want to activate(negative number will be set to 0)?";
                this.combatZone.setInputRequest(inputRequest);
                this.combatZone.setCardResult("");
                try {
                    if (numDoubleCannons > numRemainingBatteries) {
                        numDoubleCannons = numRemainingBatteries;
                    }
                    currentClient.update(new PlayerFirstRequest(this.combatZone, inputRequest, numDoubleCannons, true));
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
            } else {
                this.combatZone.setCardResult("You have no remaining batteries, your [Power] is: ["
                        + currentPlayer.getShipboard().getTotalBasePower() + "]");
                currentClient.update(new CardProcessInfo(combatZone.getCardResult()));
                powerAnswer.put(currentPlayer, currentPlayer.getShipboard().getTotalBasePower());
                askNextPlayer();
            }
        } else {
            this.combatZone.setCardResult("You have no double cannons, your [Power] is: ["
                    + currentPlayer.getShipboard().getTotalBasePower() + "]");
            currentClient.update(new CardProcessInfo(combatZone.getCardResult()));
            powerAnswer.put(currentPlayer, currentPlayer.getShipboard().getTotalBasePower());
            askNextPlayer();
        }
    }

    /**
     * Called when the check field is the speed of players' shipBoards.
     * Check if the currentPlayer has doubleEngine and the number of remaining batteries, then
     * ask the player how many doubleEngine want to activate.
     */
    private void askForSpeed() throws RemoteException {
        StringBuilder inputRequestBuilder = new StringBuilder("Other players' power:\n");
        for (Player player : speedAnswer.keySet()) {
            inputRequestBuilder.append("[").append(player.getNickname()).append("] --> ").append(speedAnswer.get(player)).append("\n");
        }
        String inputRequest = inputRequestBuilder.toString();

        String msgToOthers = "Waiting for the player [" + currentPlayer.getNickname() + "]'s answer";
        sendMsgToOthers(msgToOthers, currentPlayer);

        int numDoubleEngines = currentPlayer.getShipboard().getNumDoubleEngines();
        int numRemainingBatteries = currentPlayer.getShipboard().getRemainingBatteryAmount();
        if (numDoubleEngines > 0) {
            if (numRemainingBatteries > 0) {
                inputRequest += "You have:\n "
                        + "[Double engines] --> [" + currentPlayer.getShipboard().getNumDoubleEngines() + "]\n"
                        + "[Batteries] --> [" + currentPlayer.getShipboard().getRemainingBatteryAmount() + "]\n"
                        + "[Base speed] --> [" + currentPlayer.getShipboard().getBaseSpeed() + "]\n"
                        + "[Max speed] --> [" + currentPlayer.getShipboard().getMaxSpeed() + "]\n"
                        + "Each of the double engine will grants you [1] speed.\n"
                        + "How many double engine do you want to activate(negative number will be set to 0)?";
                this.combatZone.setInputRequest(inputRequest);
                this.combatZone.setCardResult("");
                try {
                    if (numDoubleEngines > numRemainingBatteries) {
                        numDoubleEngines = numRemainingBatteries;
                    }
                    currentClient.update(new PlayerFirstRequest(this.combatZone, inputRequest, numDoubleEngines, true));
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
            } else {
                this.combatZone.setCardResult("You have no remaining batteries, your [Speed] is: ["
                        + currentPlayer.getShipboard().getBaseSpeed() + "]");
                currentClient.update(new CardProcessInfo(combatZone.getCardResult()));
                speedAnswer.put(currentPlayer, currentPlayer.getShipboard().getBaseSpeed());
                askNextPlayer();
            }
        } else {
            this.combatZone.setCardResult("You have no double engines, your [Speed] is: ["
                    + currentPlayer.getShipboard().getBaseSpeed() + "]");
            currentClient.update(new CardProcessInfo(combatZone.getCardResult()));
            speedAnswer.put(currentPlayer, currentPlayer.getShipboard().getBaseSpeed());
            askNextPlayer();
        }
    }

    private void askNextPlayer() throws RemoteException {
        playerIndex++;
        if (playerIndex >= players.size()) {
            resolvePenalty();
        } else {
            currentPlayer = players.get(playerIndex);
            currentClient = clientList.get(playerIndex);

            combatZone.setCardResult("It's your turn!");
            currentClient.update(new CardProcessInfo(combatZone.getCardResult()));

            askForInput();
        }
    }

    /**
     * Handle the player's choice
     */
    @Override
    public void managePlayerChoice(Player player, int answer) throws RemoteException {
        if (currentPenalty.equals("CannonFire")) {
            currentAttack.resolve(player, answer);
            currentClient.update(new CardProcessInfo(currentAttack.getResult()));
            resolveCannonAttacks();
        }
    }

    /**
     * check if the player has enough double cannons
     */
    private boolean checkEnoughCannons(int toActivate) {
        return currentPlayer.getShipboard().enoughDoubleCannons(toActivate);
    }

    /**
     * check if the player has enough batteries
     */
    private boolean checkEnoughBatteries(int toActivate) {
        return currentPlayer.getShipboard().enoughBatteries(toActivate);
    }


    /**
     * Find the player with the lowest ship power and apply a penalty
     */
    private void managePowerAnswer(int answer) throws RemoteException {
        boolean enoughBatteries = false;

        if (checkEnoughCannons(answer)) {
            if (checkEnoughBatteries(answer)) {
                enoughBatteries = true;
                currentPlayer.getShipboard().consumeBattery(answer);
            } else {
                this.combatZone.setCardResult("Your batteries are not enough!\nChoose another number!");
            }
        } else {
            this.combatZone.setCardResult("Your double cannons are not enough!\nChoose another number!");
        }

        if(answer < 0){
            answer = 0;
        }

        if (enoughBatteries) {
            powerAnswer.put(currentPlayer, currentPlayer.getShipboard().getActivatedPower(answer));
            currentPlayer.getShipboard().consumeBattery(answer);
            askNextPlayer();
        } else {
            currentClient.update(new CardProcessInfo(this.combatZone.getCardResult()));
            askForInput();
        }
    }

    /**
     * Find the player with the lowest ship speed and apply a penalty
     */
    private void manageSpeedAnswer(int answer) throws RemoteException {
        boolean enoughBatteries = false;

        if (checkEnoughEngines(answer)) {
            if (checkEnoughBatteries(answer)) {
                enoughBatteries = true;
                currentPlayer.getShipboard().consumeBattery(answer);
            } else {
                this.combatZone.setCardResult("Your batteries are not enough!\nChoose another number!");
            }
        } else {
            this.combatZone.setCardResult("Your double engines are not enough!\nChoose another number!");
        }

        if(answer < 0){
            answer = 0;
        }

        if (enoughBatteries) {
            speedAnswer.put(currentPlayer, currentPlayer.getShipboard().getActivatedSpeed(answer));
            askNextPlayer();
        } else {
            currentClient.update(new CardProcessInfo(this.combatZone.getCardResult()));
            askForInput();
        }
    }

    /**
     * Resolve the penalty.
     * FlyDays: the player will lose some flyDays
     * Astronauts: the player will lose some astronauts
     * Goods: the player will lose some goods
     * CannonFires: the player is target from cannonFires
     */
    private void resolvePenalty() throws RemoteException {
        if (combatZone.getPenalties().isEmpty()) {
            setEndProcess(true);
            return;
        } else {
            currentPenalty = combatZone.getPenalties().removeFirst();
        }

        int punished = findDefeatedPlayer();
        currentPlayer = players.get(punished);
        currentClient = clientList.get(punished);

        String msgForOthers = "The player [" + currentPlayer.getNickname() + "] is being punished for ["
                + currentPenalty + "]!";
        sendMsgToOthers(msgForOthers, currentPlayer);

        switch (currentPenalty) {
            case "FlyDays" -> {
                int flydays = combatZone.getFlyDays();

                controller.movePlayer(currentPlayer, flydays);
                updatePositions(currentPlayer, combatZone.getFlyDays());

                for(Client c : clientList) {
                    c.update(new UpdateCurrentPlayer(currentPlayer.getNickname()));
                }
                combatZone.setCardResult("You have lost [" + (-combatZone.getFlyDays()) + "] fly days!");
                currentClient.update(new CardProcessInfo(this.combatZone.getCardResult()));

                msgForOthers = "The player [" + currentPlayer.getNickname() + "] has lost [" + (-combatZone.getFlyDays()) + "] fly days";
                sendMsgToOthers(msgForOthers, currentPlayer);

                nextCheck();
            }
            case "Astronauts" -> {
                currentClient.update(new ManageCabins(combatZone.getLostMembers(), currentPlayer));
                msgForOthers = "He has to lose [" + combatZone.getLostMembers() + "] members!";
                sendMsgToOthers(msgForOthers, currentPlayer);
            }
            case "CannonFire" -> {
                resolveCannonAttacks();
            }
            case "Goods" -> {
                ArrayList<Storage> storages = currentPlayer.getShipboard().getAllStorages();
                int remainingToLose = combatZone.getLostGoods();
                int totValue = 0;
                if (!storages.isEmpty()) {
                    for (Storage storage : storages) {
                        if (remainingToLose > 0) {
                            if(!storage.getContents().isEmpty()){
                                totValue += storage.getContents().getFirst().getValue();
                                totValue += storage.removeFirstGood().value;
                                remainingToLose--;
                            }
                        }
                    }
                    combatZone.setCardResult("You have lost ["
                            + (combatZone.getLostGoods() - remainingToLose) + "] goods with tot [" + totValue + "] value!");

                    msgForOthers = "He has lost ["
                            + (combatZone.getLostGoods() - remainingToLose) + "] goods with tot [" + totValue + "] value";
                    sendMsgToOthers(msgForOthers, currentPlayer);
                }else{
                    combatZone.setCardResult("You have no goods to lose!");

                    msgForOthers = "He has nothing to lose!";
                    sendMsgToOthers(msgForOthers, currentPlayer);
                }
                currentClient.update(new CardProcessInfo(this.combatZone.getCardResult()));
                nextCheck();
            }
        }
    }

    private int findDefeatedPlayer() {
        switch (currentCheck) {
            case "Power" -> {
                double minPower = Double.MAX_VALUE;
                playerIndex = 0;
                for (int i = 0; i < players.size(); i++) {
                    double power = powerAnswer.get(players.get(i));
                    if (power < minPower) {
                        minPower = power;
                        playerIndex = i;
                    }
                }
                return playerIndex;
            }

            case "Speed" -> {
                int minSpeed = Integer.MAX_VALUE;
                playerIndex = 0;
                for (int i = 0; i < players.size(); i++) {
                    int speed = speedAnswer.get(players.get(i));
                    if (speed < minSpeed) {
                        minSpeed = speed;
                        playerIndex = i;
                    }
                }
                return playerIndex;
            }

            case "Astronauts" -> {
                int minAstronauts = Integer.MAX_VALUE;
                playerIndex = 0;
                for (int i = 0; i < players.size(); i++) {
                    int astronauts = players.get(i).getShipboard().getTotalAstronauts();
                    if (astronauts < minAstronauts) {
                        minAstronauts = astronauts;
                        playerIndex = i;
                    }
                }
            }
        }
        return playerIndex;
    }

    private void nextCheck() throws RemoteException {
        if (combatZone.getChecks().isEmpty()) {
            super.setEndProcess(true);
        } else {
            currentCheck = combatZone.getChecks().removeFirst();
            playerIndex = 0;
            askForInput();
        }

    }

    /**
     * check if the player has enough double engines
     */
    private boolean checkEnoughEngines(int answer) {
        return this.currentPlayer.getShipboard().getNumDoubleEngines() >= answer;
    }

    /**
     * check if a cannonFire missed the shipBoard
     */
    public boolean checkMissed() {
        boolean missed = false;
        int row = currentAttack.getRow();
        int col = currentAttack.getCol();
        if (this.combatZone.getLevel() == 0) {
            if (row != -1 && (row < 5 || row > 9)) {
                missed = true;
            } else if (col != -1 && (col < 5 || col > 9)) {
                missed = true;
            }
        } else {
            if (row != -1 && (row < 5 || row > 9)) {
                missed = true;
            } else if (col != -1 && (col < 4 || col > 10)) {
                missed = true;
            }
        }
        return missed;
    }

    /**
     * Resolve cannonFires and communicate the result
     */
    private void resolveCannonAttacks() throws RemoteException {
        if (combatZone.getAttacks().isEmpty()) {
            nextCheck();
        } else {
            currentAttack = combatZone.getAttacks().removeFirst();

            String toShow = buildCannonFireMessage();
            currentClient.update(new CardProcessInfo(toShow));

            boolean missed = checkMissed();
            if (missed) {
                this.combatZone.setCardResult("The enemy has missed the attack!");
                currentClient.update(new CardProcessInfo(this.combatZone.getCardResult()));
                resolveCannonAttacks();
            } else {
                if (!currentAttack.isHeavy()) {
                    if (currentPlayer.getShipboard().isShieldPresent(currentAttack.getFromWhere()) && currentPlayer.getShipboard().enoughBatteries(1)) {
                        askForShield();
                    } else {
                        currentAttack.resolve(currentPlayer);
                        currentClient.update(new CardProcessInfo(currentAttack.getResult()));
                        resolveCannonAttacks();
                    }
                } else {
                    currentAttack.resolve(currentPlayer);
                    currentClient.update(new CardProcessInfo(currentAttack.getResult()));
                    resolveCannonAttacks();
                }
            }
        }
    }

    /**
     * Build output message
     */
    private String buildCannonFireMessage() {
        String toShow = "A cannon fire is incoming from " + currentAttack.getFromWhere().toString();
        switch (currentAttack.getFromWhere()) {
            case North, South -> toShow += " in colum " + (currentAttack.getCol() - CannonFire.COL_OFFSET);
            case East, West -> toShow += " in row " + (currentAttack.getRow() - CannonFire.ROW_OFFSET);
        }
        return toShow;
    }

    /**
     * Ask if the player want to activate a shield
     */
    private void askForShield() throws RemoteException {
        String s = """
                Do you want to activate a shield?
                [0] --> Do nothing
                [1] --> Defend yourself""";
        String msgForGui = "Do you want to activate a shield?";
        currentClient.update(new PlayerOptionRequest(s, msgForGui, 1, false));
    }

    @Override
    public void setEndProcess(boolean endProcess) {
        try {
            nextCheck();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }
}
