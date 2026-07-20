package it.polimi.ingsw.view.gui;

import it.polimi.ingsw.enums.*;
import it.polimi.ingsw.message.*;
import it.polimi.ingsw.model.*;
import it.polimi.ingsw.model.adventurecards.AdventureCard;
import it.polimi.ingsw.model.components.Component;
import it.polimi.ingsw.model.components.Empty;
import it.polimi.ingsw.network.client.*;
import it.polimi.ingsw.network.server.Server;
import it.polimi.ingsw.view.UI;
import it.polimi.ingsw.view.gui.builder.FlyBoardBuilder;
import it.polimi.ingsw.view.gui.builder.ShipBoardBuilder;
import it.polimi.ingsw.view.gui.componentGui.ComponentPool;
import it.polimi.ingsw.view.gui.componentGui.ComponentView;
import it.polimi.ingsw.view.gui.componentGui.SupportView;
import it.polimi.ingsw.view.tui.TUI;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.scene.control.Alert;

import java.io.IOException;
import java.io.Serial;
import java.io.Serializable;
import java.net.Socket;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class GUI implements UI, Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private ServerHandler serverHandler;
    private Server mServer;
    private Client client;
    private int port;
    private Server server;
    private String serverIp;
    private int connectionType;
    private String nickname;
    private boolean validNickname = false;
    private ArrayList<String> lobbyListener = new ArrayList<>();
    private ArrayList<String> nameused = new ArrayList<>();
    private ClientMessageVisitor clientMessageVisitor;
    private Player myPlayer;
    private ComponentSet componentSet;
    private int gamePhase;
    private int count;
    private StringBuffer responseLock = new StringBuffer();
    private boolean responseReceived = false;
    private Map<Player, ShipBoardBuilder> shipboardBuilders = new HashMap<>();
    private ConstructionPhaseView constructionPhase;
    private SceneManager sceneManager;
    private SupportView supportView;
    private CheckPhase checkPhase;
    private ComponentPool componentPool;
    private ArrayList<Component> revealedComponents = new ArrayList<>();
    private List<List<int[]>> listShipBoardChoose;
    private int level;
    private ArrayList<Deck> decks = new ArrayList<>();
    private PrepareActionPhase prepareActionPhase;
    private FlyBoardBuilder flyBoardBuilder;
    private ArrayList<String> nicknames = new ArrayList<>();
    private ShipBoardBuilder myShipBoardBuilder;
    private ObjectProperty<AdventureCard> currentCard = new SimpleObjectProperty<>();
    private volatile StringProperty travelPhaseToDo = new SimpleStringProperty();
    private ArrayList<Player> players = new ArrayList<>();
    private StringProperty currentPlayerNickname = new SimpleStringProperty();
    private StringProperty travelPhaseMessage = new SimpleStringProperty();
    private boolean availableLobby = false;

    private volatile boolean isRunning = true;
    private transient Thread pingThread;
    private transient Thread serverReceiveThread;

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public StringProperty getCurrentPlayerNickname() {
        return currentPlayerNickname;
    }

    public void setCurrentPlayerNickname(String nickname) {
        Platform.runLater(() -> this.currentPlayerNickname.set(nickname));
    }

    /**
     * Switches to Cabin management view
     *
     * @param remainingToLose
     */
    public void switchToCabinManagement(int remainingToLose) {
        Platform.runLater(() -> {
            sceneManager.switchToCabinManagement(remainingToLose);
            shipboardBuilders.get(myPlayer).setInteractive(true);
            shipboardBuilders.get(myPlayer).lockShipboard();
        });
    }

    /**
     * Handle a connection request by user
     *
     * @param ip             IP address of server
     * @param connectionType the connection type(1 for RMI 2 for socket)
     */
    public void handleConnectionRequest(String ip, int connectionType) {
        this.serverIp = ip;
        this.connectionType = connectionType;
        start();
        switchToChooseLobby();
    }

    public void setLevel(int level) {
        this.level = level;
    }


    @Override
    public void moveRocket(int stepToTake, String playerToMove) {
        flyBoardBuilder.waitForMovePermission();
        flyBoardBuilder.movePosition(stepToTake, flyBoardBuilder.getCorrespondingRocket(playerToMove));
    }

    /**
     * Switches to storage management View
     *
     * @param goods model which to be loaded
     */

    @Override
    public void manageGoodsAction(ArrayList<Good> goods) {
        Platform.runLater(() -> {
            shipboardBuilders.get(myPlayer).lockShipboard();
            shipboardBuilders.get(myPlayer).setInteractive(true);
            sceneManager.switchToStorageManagement(goods);
        });
    }

    @Override
    public void showOthersTravelInfo(ArrayList<Player> otherPlayers) {

    }

    /**
     * Switches to Cabin management view
     *
     * @param remainingToLose astronaut or alien to be lost
     */

    @Override
    public void manageCabinsAction(int remainingToLose) {
        switchToCabinManagement(remainingToLose);
    }

    /**
     * Needs to accept player's choice
     *
     * @param choice player choice
     * @throws RemoteException if a communication error occurs
     */

    @Override
    public void cardAcceptAction(String choice) throws RemoteException {
        flyBoardBuilder.acceptCardView();
    }

    @Override
    public void endGame() {

    }

    @Override
    public void waitingForEnding() throws RemoteException {

    }

    /**
     * Sends player choice to server
     *
     * @param choice Player choice
     */

    public void sendAcceptCard(String choice) {
        try {
            server.manageMessage(client, new AcceptCard(myPlayer.getNickname(), choice));
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    public int getLevel() {
        return myPlayer.getShipboard().getLevel();
    }

    /**
     * Permits player to join Lobby
     *
     * @param lobbyChoice The choice for lobby, -1 for creates a new lobby
     * @param myNickname  Player's name that joins in lobby
     * @param numPlayers  Player's number of a special lobby
     */

    public void enterLobby(int lobbyChoice, String myNickname, int numPlayers) {
        nickname = myNickname;
        if (connectionType == 1) {
            // RMI
            try {
                if (lobbyChoice == -1) {
                    CreateLobby msg = new CreateLobby(numPlayers, myNickname, level);
                    msg.setUiType("GUI");
                    resetResponse();
                    server.manageMessage(client, msg);
                    waitForResponse();
                    server.manageMessage(client, new NewPlayer());
                } else if (lobbyChoice != -2) {
                    server.manageMessage(client, new NewPlayer());
                }
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        } else {
            try {
                if (lobbyChoice == -1) {
                    CreateLobby msg = new CreateLobby(numPlayers, myNickname, level);
                    msg.setUiType("GUI");

                    resetResponse();
                    serverHandler.manageMessage(client, msg);
                    waitForResponse();

                    waitForResponse();
                    System.out.println("dopo createMsg");
                    ConnectionHandler connectionHandler = null;
                    try {
                        boolean portSet = false;
                        while (!portSet) {
                            System.out.print("");
                            if (this.port > 0) portSet = true;
                        }
                        System.out.println("trying to connect to port " + this.port);
                        boolean flag = true;
                        while (flag) {
                            Socket lobbySocket = new Socket(serverIp, this.port);

                            connectionHandler = new ConnectionHandler(lobbySocket);
                            flag = false;
                        }
                    } catch (RemoteException e) {
                        throw new RuntimeException(e);
                    }

                    ConnectionHandler finalConnectionHandler = connectionHandler;
                    new Thread(() -> {
                        while (isRunning && finalConnectionHandler != null) {
                            try {
                                finalConnectionHandler.receive(client);
                            } catch (RemoteException e) {
                                if (e.getCause() instanceof java.net.SocketException) {
                                    System.out.println("[Client] Game server connection lost (server closed)");
                                } else {
                                    System.out.println("[Client] Connection to game server lost: " + e.getMessage());
                                }
                                // Connection broken, exit loop
                                break;
                            } catch (Exception e) {
                                System.err.println("[Client Error] Unexpected error in receive loop: " + e.getMessage());
                                e.printStackTrace();
                                break;
                            }
                        }
                        System.out.println("[Client] ConnectionHandler receive loop terminated");
                    }).start();

                    this.server = connectionHandler;

                    connectionHandler.manageMessage(client, new NewPlayer());
                } else {
                    ConnectionHandler connectionHandler = null;
                    try {
                        System.out.println("trying to connect to port " + port);
                        while (true) {
                            if (port == 0) System.out.println("waiting port setting: " + port);
                            if (port > 0) {
                                System.out.println("Existing: " + port);
                                break;
                            }
                        }

                        Socket lobbySocket = new Socket(serverIp, this.port);
                        connectionHandler = new ConnectionHandler(lobbySocket);

                    } catch (RemoteException e) {
                        throw new RuntimeException(e);
                    }

                    ConnectionHandler finalMainServerHandler = connectionHandler;
                    new Thread(() -> {
                        while (isRunning && finalMainServerHandler != null) {
                            try {
                                finalMainServerHandler.receive(client);
                            } catch (RemoteException e) {
                                if (e.getCause() instanceof java.net.SocketException) {
                                    System.out.println("[Client] Main server connection lost (server closed)");
                                } else {
                                    System.out.println("[Client] Main server connection lost: " + e.getMessage());
                                }
                                break;
                            } catch (Exception e) {
                                System.err.println("[Client Error] Unexpected error in main server receive loop: " + e.getMessage());
                                break;
                            }
                        }
                        System.out.println("[Client] Main server receive loop terminated");
                    }).start();

                    this.server = connectionHandler;
                    connectionHandler.manageMessage(client, new NewPlayer());
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        }
    }

    /**
     * Checks name if is used
     *
     * @param numLobby Lobby where player joins
     * @param nickname Name used in this lobby
     */

    public void checkLobbyAvailability(int numLobby, String nickname) {
        try {
            resetResponse();
            JoinLobby msg = new JoinLobby(numLobby, nickname);
            msg.setUiType("GUI");
            if (connectionType == 2) {
                serverHandler.manageMessage(client, msg);
            } else {
                server.manageMessage(client, msg);
            }

            waitForResponse();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Initialized the connection to the game server
     */

    @Override
    public void start() {
        if (connectionType == 1) {
            //RMI
            try {
                Registry registry = LocateRegistry.getRegistry(serverIp, 1234);
                server = (Server) registry.lookup("GalaxyTrucker");
                mServer = server;
                MessageBus messageBus = new MessageBus();
                this.client = new ClientImplementation(messageBus);
                this.clientMessageVisitor = new ClientMessageVisitor(this, messageBus, (ClientImplementation) this.client);

                pingThread = new Thread(() -> {
                    while (isRunning) {
                        try {
                            ping();
                            Thread.sleep(1000);
                        } catch (RemoteException ex) {
                            System.out.println("Cannot receive from server. Stopping...");
                            break;
                        } catch (InterruptedException ex) {
                            System.out.println("Ping thread interrupted.");
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                });
                pingThread.setDaemon(true);
                pingThread.start();
                System.out.println("Server connected");
                server.manageMessage(client, new ServerInfo());
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            //SOCKET
            try {
                try {
                    Socket serv = new Socket(serverIp, 8888);

                    serverHandler = new ServerHandler(serv);
                    mServer = serverHandler;
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
                MessageBus messageBus = new MessageBus();
                this.client = new ClientImplementation(messageBus);
                this.clientMessageVisitor = new ClientMessageVisitor(this, messageBus, (ClientImplementation) this.client);
                serverReceiveThread = new Thread(() -> {
                    while (isRunning && serverHandler != null) {
                        try {
                            serverHandler.receive(client);
                            Thread.sleep(100);
                        } catch (RemoteException e) {
                            System.out.println("Server connection lost: " + e.getMessage());
                            break;
                        } catch (InterruptedException e) {
                            System.out.println("Server receive thread interrupted.");
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                });
                serverReceiveThread.setDaemon(true);
                serverReceiveThread.start();

                serverHandler.manageMessage(client, new ServerInfo());
            } catch (Exception e) {
                System.out.println("Socket error " + e);
            }
        }

    }

    /**
     * Receives message if player use RMI
     *
     * @throws RemoteException if a communication error occurs during RMI calls
     */
    public void ping() throws RemoteException {
        server.receive(client);
    }

    /**
     * Switches to FlyBoard Scene
     */
    public void switchToFlyBoard() {
        Platform.runLater(() -> {
            try {
                sceneManager.switchToFlyBoard();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Switches to Choose lobby Scene
     */
    public void switchToChooseLobby() {
        Platform.runLater(() -> {
            sceneManager.switchToChooseLobby();
        });
    }

    /**
     * Sends a message to server for getting lobby info
     */
    public void updateLobby() {
        try {
            if(this.connectionType == 2){
                resetResponse();
                serverHandler.manageMessage(client, new ServerInfo());
                waitForResponse();
            }else{
                resetResponse();
                server.manageMessage(client, new ServerInfo());
                waitForResponse();
            }
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Gets list lobby available
     *
     * @return list lobby
     */
    public ArrayList<String> listLobby() {
        return lobbyListener;
    }

    /**
     * Switches to Create Lobby Scene
     */
    public void switchToCreate() {
        Platform.runLater(() -> {
            sceneManager.switchToCreateLobby();
        });
    }

    /**
     * Switches to Join Lobby scene
     */
    public void switchToJoin() {
        Platform.runLater(() -> {
            sceneManager.switchToJoinLobby();
        });
    }

    /**
     * Gets Player's name
     *
     * @return current player's name
     */
    @Override
    public String getMyNickname() {
        return nickname;
    }

    /**
     * Shows lobby list
     *
     * @param lobbies represent available lobby
     */
    @Override
    public void showLobbies(ArrayList<String> lobbies) {
        System.out.println("List of Lobbies");
        for (int i = 0; i < lobbies.size(); i++) {
            System.out.println(lobbies.get(i));
        }
        if (lobbyListener != null)
            lobbyListener.clear();
        if (!lobbies.isEmpty())
            lobbyListener.addAll(lobbies);

    }

    /**
     * Shows current lobby info
     *
     * @param nicknames  all player's name of current lobby
     * @param maxPlayers number of player can be to connect to a specific lobby
     */
    @Override
    public void showLobbyInfo(ArrayList<String> nicknames, int maxPlayers) {

        String ret = "Lobby " + nicknames.size() + "/" + maxPlayers + "\n";
        for (int i = 0; i < nicknames.size(); i++) {
            ret = ret.concat("-" + nicknames.get(i) + "\n");
        }
        System.out.println(ret);
        nameused.clear();
        if (nameused.isEmpty()) {
            nameused.addAll(nicknames);
        }
    }

    /**
     * Sets the status of current player nickname validate
     *
     * @param validNickname 1 if nickname is valid, -1 otherwise
     */
    @Override
    public void setNicknameok(boolean validNickname) {
        this.validNickname = validNickname;
    }

    /**
     * Sets the status of a specific lobby
     *
     * @param available 1 if lobby is available, -1 otherwise
     */

    @Override
    public void setLobbyAvailable(boolean available) {
        this.availableLobby = available;
    }

    /**
     * Checks validate of nickname
     *
     * @return true if name is valid,false otherwise
     */

    public boolean isValidNickname() {
        return validNickname;
    }

    /**
     * Sets the server instance that gui will communicate with
     *
     * @param server the server proxy
     * @throws RemoteException if a communication error occurs
     */

    @Override
    public void setServer(Server server) throws RemoteException {
        this.server = server;
    }

    /**
     * Sets port number
     *
     * @param port the port number
     */

    @Override
    public void setPort(int port) {
        this.port = port;
    }


    /**
     * Sets game phase number
     *
     * @param gamePhase the game number
     */

    @Override
    public void setGamePhase(int gamePhase) {
        this.gamePhase = gamePhase;
    }

    public int getGamePhase() {
        return gamePhase;
    }

    @Override
    public void setMaxHourglassSteps(int maxHourglassSteps) {

    }

    /**
     * Displays server message
     *
     * @param message the text to be displayed
     */

    @Override
    public void showMessage(String message) {
        System.out.println(message);
        if (this.gamePhase >= 2 && flyBoardBuilder != null) {
            flyBoardBuilder.showMessage(message);
        }
    }

    @Override
    public void ended() {
        flyBoardBuilder.setEnded();
    }

    @Override
    public void showComponent(Component component) {
        System.out.println(component);
    }

    @Override
    public void showShipboard(Shipboard shipboard) {

    }

    /**
     * Shows and creates shipboard's view of others and updates their shipboard's view after creation
     *
     * @param otherPlayers  Arraylist that contains players info
     * @param currentPlayer Current player
     */

    @Override
    public void showOthersShipboards(ArrayList<Player> otherPlayers, Player currentPlayer) {
        Platform.runLater(() -> {
            for (Player otherPlayer : otherPlayers) {
                {
                    if (otherPlayer != null) {
                        if (shipboardBuilders.get(otherPlayer) == null) {
                            ShipBoardBuilder other = new ShipBoardBuilder(otherPlayer.getShipboard(), supportView, this, componentPool, getLevel());
                            other.setInteractive(false);
                            shipboardBuilders.put(otherPlayer, other);
                            constructionPhase.addShipboard(other, otherPlayer);
                            players.add(otherPlayer);
                        } else {
                            ShipBoardBuilder other = shipboardBuilders.get(otherPlayer);

                            other.updateShipboardModel(otherPlayer.getShipboard());
                            constructionPhase.refreshShipboards(other, otherPlayer);

                            if (flyBoardBuilder != null) {
                                other.updateShipboardModel(otherPlayer.getShipboard());
                                flyBoardBuilder.refreshShipBoard(otherPlayer);
                            }
                        }
                        shipboardBuilders.get(otherPlayer).updateShipboardBuilderView(otherPlayer);
                    } else {
                        System.err.println("Received null Player object in showOthersShipboards.");
                    }
                }
            }

            ShipBoardBuilder mine = shipboardBuilders.get(currentPlayer);
            if(mine != null){
                if (currentPlayer != null) {
                    mine.updateShipboardModel(currentPlayer.getShipboard());
                    constructionPhase.refreshShipboards(mine, currentPlayer);

                    if (flyBoardBuilder != null) {
                        mine.updateShipboardModel(currentPlayer.getShipboard());
                        flyBoardBuilder.refreshShipBoard(currentPlayer);
                    }

                    notifyServerResponse();
                }
            }
        });
    }

    /**
     * Continuously requests updated shipboard info other player
     */

    public synchronized void requestOthersShipboardInfo() {
        Thread thread = new Thread(() -> {
            while (true) {
                try {
                    server.manageMessage(client, new ShipboardInfo(myPlayer.getNickname()));
                    TimeUnit.MILLISECONDS.sleep(5000);
                } catch (RemoteException | InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        });
        thread.start();
    }

    @Override
    public void revertHourglass() {
        if (this.level != 0) {
            supportView.flipHourglass();
        }
    }


    @Override
    public void travelPhaseActionChoice() {

    }

    /**
     * Revert Hour glass in construction phase,sending a message to server
     * Alerts players the remaining time
     */

    public void revertGlass() {
        try {
            resetResponse();
            server.manageMessage(client, new RevertHourglass(this.myPlayer.getNickname(), false));
            waitForResponse();
        } catch (RemoteException e) {
            showError("Error", "Failed to draw component: " + e.getMessage());
        }
    }


    /**
     * Takes component form reserve and launches it on shipboard
     * if successfully launched, Gui will update player shipboard and component pool, return in reserve otherwise
     *
     * @param choice position where player takes component
     * @param row    row where player wants launches component
     * @param col    column where player wants launches component
     * @return true if successfully launched, false otherwise
     */
    public boolean takeByReserve(int choice, int row, int col) {
        try {
            resetResponse();
            server.manageMessage(client, new UpdateMyPlayer(myPlayer, Action.fromValue(choice), row, col));
            waitForResponse();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }

        if (myPlayer.getReservedComponent(choice).isEmpty()) {
            componentPool.updateComponentPool(myPlayer);
            shipboardBuilders.get(myPlayer).refreshBoardView(myPlayer.getShipboard());
            return true;
        } else
            return false;
    }

    public void putSelectedComponent(Component selectedComponent) {
        supportView.setSelectedUid(selectedComponent);
    }

    /**
     * Reserves the component, moving it from hand
     *
     * @param component model will be reserved
     * @return true if successfully reserved, false otherwise
     */
    public boolean reserveComponent(Component component) {
        try {
            resetResponse();
            server.manageMessage(client, new UpdateMyPlayer(myPlayer, Action.Reserve));
            waitForResponse();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }

        if (myPlayer.getComponentInHand().isEmpty()) {
            componentPool.updateComponentPool(myPlayer);
            supportView.putOnShipBoard(component);
            shipboardBuilders.get(myPlayer).refreshBoardView(myPlayer.getShipboard());
            return true;
        } else {
            System.out.println("space occupied");
            return false;
        }
    }

    public void returnToReserveBox() {
        try {
            resetResponse();
            server.manageMessage(client, new UpdateMyPlayer(myPlayer, Action.Cancel));
            waitForResponse();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }

        componentPool.updateComponentPool(myPlayer);
        shipboardBuilders.get(myPlayer).updateShipboardBuilderView(myPlayer);
        shipboardBuilders.get(myPlayer).refreshBoardView(myPlayer.getShipboard());
    }

    /**
     * Updates component pool where contains all revealed components
     */
    public void updateRevealedComponents(ArrayList<Component> components) {
        componentPool.updateComponentPool(components);
        constructionPhase.updateRevealedComponents(components);
    }

    /**
     * Requests all components sending a message to server
     */

    public void requiredHiddenComponent() {
        try {
            resetResponse();
            server.manageMessage(client, new requiredAllComponent());
            waitForResponse();
        } catch (RemoteException e) {
            showError("Error", "Failed to draw component: " + e.getMessage());
        }
    }

    /**
     * Gets all revealed components
     *
     * @param components all revealed components
     */

    @Override
    public void showRevealedComponents(ArrayList<Component> components) {
        Platform.runLater(() -> {
            updateRevealedComponents(components);
        });
    }

    @Override
    public void showDeckInfo(ArrayList<Deck> decks, int deckId) {
        this.decks = decks;
    }

    @Override
    public void showGroups(List<List<int[]>> groups) throws RemoteException {

    }

    /**
     * Initials and creates check phase
     *
     * @param groups all valid components combination on shipboard
     * @throws RemoteException if a communication error occurs
     */

    @Override
    public void checkPhaseAction(List<List<int[]>> groups) throws RemoteException {

        if (this.gamePhase != 2) {
            Component component = myPlayer.getPreviousComponent();
            component.setRemovable(false);
            componentPool.updateComponentPool(myPlayer);
        }

        shipboardBuilders.get(myPlayer).lockShipboard();
        checkPhase = new CheckPhase(this, groups, supportView, componentPool);
        this.listShipBoardChoose = groups;

        Platform.runLater(() -> {
            sceneManager.switchToCheckPhase();
        });
    }

    /**
     * Handles player's choice during check phase
     *
     * @param groups all valid components combination on shipboard
     * @param choice the index of the chosen group
     */

    public void handleCheckPhase(List<List<int[]>> groups, int choice) {
        System.out.println("inizia check " + choice);

        shipboardBuilders.get(myPlayer).unlockShipboard();
        try {
            resetResponse();
            server.manageMessage(client, new CheckShipboardPhase(RequestState.SELECTED, myPlayer.getNickname(), listShipBoardChoose.get(choice)));
            waitForResponse();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
        System.out.println("[Your final shipboard]");

        myPlayer.getShipboard().checkAlienPermits();

        synchronizeMyPlayer();
        if (this.gamePhase != 2) {
            try {
                resetResponse();
                server.manageMessage(client, new PrepareToTravel(myPlayer.getNickname(), RequestState.REQUESTED));
                waitForResponse();
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        } else {
            switchToFlyBoard();
        }
        System.out.println("fine check" + myPlayer.getNickname());
    }


    @Override
    public void setCount(int count) {
        this.count = count;
    }

    @Override
    public void setComponentInHand(Component component) {
        this.myPlayer.setComponentInHand(component);
    }

    /**
     * Empties component on player hand
     */

    @Override
    public void emptyComponentInHand() {
        Platform.runLater(() -> setComponentInHand(new Empty()));
    }

    public ConstructionPhaseView getOrCreateConstructionView() {
        return this.constructionPhase;
    }

    public StorageView createStorageView2(ArrayList<Good> goods) {
        return new StorageView(myPlayer.getShipboard(), this, componentPool, supportView, goods);
    }

    public CabinView createCabinView(int remainingToLose) {
        return new CabinView(myPlayer.getShipboard(), this, componentPool, supportView, remainingToLose);
    }

    public CheckPhase createCheckPhase() {
        return this.checkPhase;
    }

    public PrepareActionPhase prepareActionPhase() {
        return this.prepareActionPhase;
    }

    /**
     * Creates and switches to construction phase
     *
     * @param player current player
     */

    @Override
    public void constructionPhase(Player player) {
        getDecks(4);
        this.constructionPhase = new ConstructionPhaseView();
        this.constructionPhase.setGui(this);

        this.myPlayer = player;

        Platform.runLater(() -> {
            sceneManager.switchToConstruction();
            initializeConstructionPhase(player);
            players.add(myPlayer);
//            getOtherPlayersInfo();
            constructionPhase.addImage();
        });
        requestOthersShipboardInfo();
    }

    public ArrayList<Player> getPlayers() {
        return this.players;
    }

    /**
     * Launches current component on shipboard, updates component pool and refreshes shipboard's view
     *
     * @param row    row to be launched component
     * @param column column to be launched component
     * @return true if successfully launched, false otherwise
     */
    public boolean launchComponent(int row, int column) {
        try {
            resetResponse();
            server.manageMessage(client, new UpdateMyPlayer(myPlayer, Action.Launch, row, column));
            waitForResponse();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }

        if (myPlayer.getComponentInHand().isEmpty()) {
            componentPool.updateComponentPool(myPlayer);
            shipboardBuilders.get(myPlayer).updateShipboardBuilderView(myPlayer);
            shipboardBuilders.get(myPlayer).refreshBoardView(myPlayer.getShipboard());
            return true;
        }
        return false;
    }

    public Component getComponentInHand() {
        return this.myPlayer.getComponentInHand();
    }


    public static StringBuilder getComponentBuilder(Component component, StringBuilder result) {
        final int CELL_WIDTH = 17;
        final String HORIZONTAL_BORDER = "+" + "-".repeat(CELL_WIDTH - 2) + "+";
        result.append(HORIZONTAL_BORDER).append("\n");
        // Get all connection values at once
        int northValue = component.getConnectionType(Orientation.North).value;
        int westValue = component.getConnectionType(Orientation.West).value;
        int eastValue = component.getConnectionType(Orientation.East).value;
        int southValue = component.getConnectionType(Orientation.South).value;

        // Helper method to center a value in a cell row
        appendCenteredValue(result, northValue, CELL_WIDTH);

        // Middle row with west value, name, and east value
        String name = component.getName();
        int westStrLen = String.valueOf(westValue).length();
        int eastStrLen = String.valueOf(eastValue).length();
        int availableSpace = CELL_WIDTH - 2 - westStrLen - eastStrLen - 2;

        if (name.length() > availableSpace) {
            name = name.substring(0, availableSpace);
        }

        int namePadding = (availableSpace - name.length()) / 2;
        result.append("|").append(westValue).append(" ")
                .append(" ".repeat(namePadding))
                .append(name)
                .append(" ".repeat(availableSpace - name.length() - namePadding))
                .append(" ").append(eastValue).append("|\n");

        // Bottom value and border
        appendCenteredValue(result, southValue, CELL_WIDTH);
        result.append(HORIZONTAL_BORDER);

        return result;
    }


    /**
     * Helper method to append a centered value in a bordered cell row
     */
    private static void appendCenteredValue(StringBuilder result, int value, int cellWidth) {
        String valueStr = String.valueOf(value);
        int padding = (cellWidth - 2 - valueStr.length()) / 2;

        result.append("|")
                .append(" ".repeat(padding))
                .append(value)
                .append(" ".repeat(cellWidth - 2 - valueStr.length() - padding))
                .append("|\n");
    }

    public StringBuilder buildComponentInfo(Component component) {
        StringBuilder result = new StringBuilder();
        result.append("[uid:").append(component.getUid()).append("] ").append("\n");

        return getComponentBuilder(component, result);
    }

    /**
     * Returns current component in component pool and updates it
     */

    public void returnComponent() {
        System.out.println("ritorno del componente " + myPlayer.getComponentInHand());
        try {
            if (!myPlayer.getComponentInHand().getName().equals("Empty")) {
                System.out.println("component " + myPlayer.getComponentInHand());
                System.out.println("--------------------------------------------");
                ReturnComponent returnComponent = new ReturnComponent(myPlayer);
                returnComponent.setBroadcastMessage(buildComponentInfo(myPlayer.getComponentInHand()).toString());
                resetResponse();
                server.manageMessage(client, new ReturnComponent(myPlayer));
                waitForResponse();
                componentPool.updateComponentPool(myPlayer);
                shipboardBuilders.get(myPlayer).refreshBoardView(myPlayer.getShipboard());
            } else {
                System.out.println("No component in hand");
            }
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }


    public void setSceneManager(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    /**
     * Initials construction phase,defining all instances necessary for shipboard
     *
     * @param player current player
     */

    private void initializeConstructionPhase(Player player) {
        requiredHiddenComponent();
        componentPool = new ComponentPool(componentSet);
        componentPool.setGui(this);
        supportView = new SupportView(this, componentPool);
        constructionPhase.setSupport(supportView);
        constructionPhase.setDecks(decks);
        constructionPhase.createCard();
        if (this.level != 0) {
            supportView.placeHourglass();
        }
        ShipBoardBuilder shipBoardBuilder = new ShipBoardBuilder(player.getShipboard(), supportView, this, componentPool, getLevel());
        shipBoardBuilder.setInteractive(true);
        shipBoardBuilder.refreshBoardView(myPlayer.getShipboard());
        constructionPhase.initializeCurrentPlayer(shipBoardBuilder, myPlayer);
        shipboardBuilders.put(player, shipBoardBuilder);
    }

    /**
     * Rotates current component(in hand)
     *
     * @param component model to be rotated
     */
    public void rotateComponentInHand(Component component) {
        try {
            resetResponse();
            server.manageMessage(client, new UpdateMyPlayer(myPlayer, Action.Rotate, -1, -1));
            waitForResponse();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
        componentPool.updateComponentPool(myPlayer);
        shipboardBuilders.get(myPlayer).refreshBoardView(myPlayer.getShipboard());
    }

    /**
     * Rotates reserved component
     *
     * @param component model to be rotated
     */
    public void rotateReservedComponent(Component component) {
        int pos;
        for (pos = 0; pos < 2; pos++) {
            if (component.equals(myPlayer.getReservedComponent(pos))) {
                break;
            }
        }

        try {
            resetResponse();
            server.manageMessage(client, new UpdateMyPlayer(myPlayer, Action.Rotate, pos, -1));
            waitForResponse();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
        componentPool.updateComponentPool(myPlayer);
        shipboardBuilders.get(myPlayer).refreshBoardView(myPlayer.getShipboard());
    }

    /**
     * Returns component that was previously launched on player hand
     */
    public void returnToHand() {
        try {
            resetResponse();
            server.manageMessage(client, new UpdateMyPlayer(myPlayer, Action.Cancel));
            waitForResponse();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }

        shipboardBuilders.get(myPlayer).updateShipboardWithReset(myPlayer);
        componentPool.updateComponentPool(myPlayer);
        ComponentView view = componentPool.getComponentViewList().get(getComponentInHand());
        supportView.updateHand(view);
        shipboardBuilders.get(myPlayer).refreshBoardView(myPlayer.getShipboard());
    }

    /**
     * Draws a component from component set, sending a message to server and synchronized player
     */

    public void drawComponent() {
        try {
            if (getComponentInHand().isEmpty()) {
                resetResponse();
                server.manageMessage(client, new DrawComponent(this.myPlayer.getNickname()));
                waitForResponse();

                componentPool.addToComponentPool(getComponentInHand());
                componentPool.updateComponentPool(myPlayer);
                shipboardBuilders.get(myPlayer).updateShipboardBuilderView(myPlayer);
            }
        } catch (RemoteException e) {
            showError("Error", "Failed to draw component: " + e.getMessage());
        }
    }

    /**
     * Draws a revealed component from component pool sending a message to server
     *
     * @param choice the index of the revealed component to take
     */

    public void getRevealedComponent(int choice) {
        try {
            resetResponse();
            server.manageMessage(client, new GetRevealedComponent(choice, this.myPlayer.getNickname()));
            waitForResponse();

            if (!getComponentInHand().isEmpty()) {
                componentPool.addToComponentPool(getComponentInHand());
                componentPool.updateComponentPool(myPlayer);
                shipboardBuilders.get(myPlayer).updateShipboardBuilderView(myPlayer);
            }
        } catch (RemoteException e) {
            showError("Error", "Failed to view revealed components: " + e.getMessage());
        }
    }

    /**
     * End construction phase sending a message to server
     */

    public void handleEndConstruction() {
        try {
            resetResponse();
            server.manageMessage(client, new EndPhase(myPlayer.getNickname()));
            waitForResponse();
        } catch (RemoteException e) {
            showError("error end", e.getMessage());
        }
    }

    /**
     * Shows error message to user
     *
     * @param title   message title
     * @param message the main content
     */

    public void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Resets the responseReceived to false
     */

    public void resetResponse() {
        synchronized (responseLock) {
            responseReceived = false;
        }
    }

    /**
     * Resets the responseReceived to true
     */

    @Override
    public void notifyServerResponse() {
        synchronized (responseLock) {
            responseReceived = true;
            responseLock.notifyAll();
        }
    }

    @Override
    public void showCardEffect() {
        System.out.println(currentCard.get().getCardResult());
    }

    /**
     * Blocks current thread until server response is received
     */

    public void waitForResponse() {
        synchronized (responseLock) {
            while (!responseReceived) {
                try {
                    responseLock.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Interruption while waiting for server response", e);
                }
            }
        }
    }

    public Player getMyPlayer() {
        return myPlayer;
    }

    @Override
    public void setMyPlayer(Player player) {
        this.myPlayer = player;
    }

    /**
     * Synchronizes current player's state, sending a message to server
     */
    public void synchronizeMyPlayer() {
        try {
            resetResponse();
            server.manageMessage(client, new UpdateMyPlayer(this.myPlayer));
            waitForResponse();
            System.out.println("synchronized shipboard");
            shipboardBuilders.get(myPlayer).updateShipboardModel(myPlayer.getShipboard());
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public void manageComponentAction() {

    }

    /**
     * Creates and switches to travel phase
     */

    @Override
    public void travelPhase() {
        Platform.runLater(() -> {
            System.out.println("arrivato gua travel phase");
//            storageView = new StorageView(myPlayer.getShipboard(),this,componentPool,supportView);
            switchToFlyBoard();
        });
    }

    @Override
    public void setTravelPhaseToDo(String travelPhaseToDo) {

    }


    @Override
    public void setTravelPhaseMessage(String message) {
        Platform.runLater(() -> {
            this.travelPhaseMessage.set(message);
        });
    }

    public String getTravelPhaseMessage() {
        return travelPhaseMessage.get();
    }

    public StringProperty getTravelPhaseMessageProperty() {
        return travelPhaseMessage;
    }

    @Override
    public void setCurrentCard(AdventureCard card, String currentPlayerNickname) {
        Platform.runLater(() -> {
            this.currentCard.set(card);
            this.currentPlayerNickname.set(currentPlayerNickname);
        });
    }

    /**
     * Initials and switches to prepare Action phase
     *
     * @param coordinates possible coordinates where player can put Alien
     * @throws RemoteException if a communication error occurs
     */
    @Override
    public void prepareAction(Map<AlienType, ArrayList<int[]>> coordinates) throws RemoteException {
        prepareActionPhase = new PrepareActionPhase(coordinates, this, supportView, componentPool);
        Platform.runLater(() -> sceneManager.switchToPrepareActionPhase());
    }
    /**
     * Handles player choice during prepare Action phase
     *
     * @param choices the index
     */

    public void choiceForAlien(Map<AlienType, int[]> choices) {

        try {
            resetResponse();
            server.manageMessage(client, new PrepareToTravel(myPlayer.getNickname(), choices));
            waitForResponse();
            System.out.println("Please wait other players finish their preparation!");

            resetResponse();
            server.manageMessage(client, new EndPhase(myPlayer.getNickname(), GamePhaseEnded.CheckPhaseEnded, "The player [" + myPlayer.getNickname() + "] is ready to travel!"));
            waitForResponse();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void setLocalComponentSet(ComponentSet componentSet) {
        this.componentSet = componentSet;
    }

    public Server getServer() {
        return server;
    }

    public String getNickname() {
        return nickname;
    }

    /**
     * Handle player choice of a specific adventure card's deck during construction phase
     * Sending a message to server
     *
     * @param deckId the index of the chosen deck
     */

    public void chooseDeck(int deckId) {
        try {
            resetResponse();
            System.out.println("ha scelto deck " + deckId);
            server.manageMessage(client, new DeckInfo(deckId));
            waitForResponse();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Requests information about adventure card's deck,sending a message to server
     *
     * @param deckId the index for the deck information requested
     * @return adventure card's decks
     */

    public ArrayList<Deck> getDecks(int deckId) {
        try {
            resetResponse();
            server.manageMessage(client, new DeckInfo(deckId));
            waitForResponse();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
        return decks;
    }

    /**
     * Draws a card, sending a message to server
     */

    public void drawCard() {
        try {
            resetResponse();
            server.manageMessage(client, new DrawCard(getNickname()));
            waitForResponse();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void setPlayers(ArrayList<Player> players) {
        this.players = players;

        Platform.runLater(() -> {
            if (flyBoardBuilder != null) {
                flyBoardBuilder.setPlayers(players);
            }
        });
    }

    public void setFlyBoardBuilder(FlyBoardBuilder flyBoardBuilder) {
        this.flyBoardBuilder = flyBoardBuilder;
    }


    public void setMyShipBoardBuilder(ShipBoardBuilder shipboardBuilder) {
        this.myShipBoardBuilder = shipboardBuilder;
    }

    public AdventureCard getCurrentCard() {
        return currentCard.get();
    }

    public Map<Player, ShipBoardBuilder> getShipboards() {
        return shipboardBuilders;
    }

    @Override
    public void getPlayerOptionAnswer(String s, String msgForGUI, int maxIndex, boolean isNumIndex) {
        flyBoardBuilder.activateGraphicalChoicePanel(msgForGUI, maxIndex, isNumIndex);
    }

    @Override
    public void getPlayerFirstAnswer(String msgForGUI, int maxIndex, boolean isNumIndex) {
        flyBoardBuilder.activateGraphicalInputPanel(msgForGUI, maxIndex, isNumIndex);
    }

    @Override
    public void getPlayerInput(String message, int maxIndex) {

    }

    /**
     * Sends the player's numerical input as a response to a 'PlayerFirstRequest' message from the server
     *
     * @param answer integer that represents player's decision
     */

    public void sendPlayerInput(int answer) {
        Thread networkThread = new Thread(() -> {
            try {
                if (!isRunning || server == null || client == null) {
                    System.out.println("Cannot send player input: GUI is shutting down or not connected");
                    return;
                }

                resetResponse();
                server.manageMessage(client, new PlayerFirstAnswer(myPlayer, answer));
                waitForResponse();
            } catch (RemoteException e) {
                System.err.println("Network error in sendPlayerInput: " + e.getMessage());
                handleNetworkError("Failed to send player input", e);
            } catch (Exception e) {
                System.err.println("Unexpected error in sendPlayerInput: " + e.getMessage());
                e.printStackTrace();
            }
        });
        networkThread.setDaemon(true);
        networkThread.setName("PlayerInput-" + answer);
        networkThread.start();
    }

    /**
     * Sends the player's numerical input as a response to a 'PlayerOptionRequest' message from the server
     *
     * @param answer integer that represents player's decision
     */

    public void sendPlayerChoice(int answer) {
        Thread networkThread = new Thread(() -> {
            try {
                if (!isRunning || server == null || client == null) {
                    System.out.println("Cannot send player choice: GUI is shutting down or not connected");
                    return;
                }

                resetResponse();
                server.manageMessage(client, new PlayerOptionAnswer(myPlayer, answer));
                waitForResponse();
            } catch (RemoteException e) {
                System.err.println("Network error in sendPlayerChoice: " + e.getMessage());
                handleNetworkError("Failed to send player choice", e);
            } catch (Exception e) {
                System.err.println("Unexpected error in sendPlayerChoice: " + e.getMessage());
                e.printStackTrace();
            }
        });
        networkThread.setDaemon(true);
        networkThread.setName("PlayerChoice-" + answer);
        networkThread.start();
    }

    /**
     * Handle network errors gracefully
     */
    private void handleNetworkError(String operation, Exception e) {
        String errorMessage = e.getMessage();

        // Check if it's a connection abort (client disconnect)
        if (errorMessage != null && (
                errorMessage.contains("你的主机中的软件中止了一个已建立的连接") ||
                        errorMessage.contains("Connection reset") ||
                        errorMessage.contains("Connection aborted") ||
                        errorMessage.contains("Socket closed"))) {

            System.out.println("Connection lost - likely client/server disconnect");

            // Don't show error dialog for connection disconnects during shutdown
            if (isRunning) {
                Platform.runLater(() -> {
                    showError("Connection Lost",
                            "Lost connection to server. The game may have ended or the server is unavailable.\n\n" +
                                    "Please check your connection and restart the game if needed.");
                });
            }
        } else {
            // Other network errors
            Platform.runLater(() -> {
                showError("Network Error", operation + ": " + errorMessage);
            });
        }
    }

    public FlyBoardBuilder getFlyBoardBuilder() {
        return flyBoardBuilder;
    }

    public ReadOnlyObjectProperty<AdventureCard> getCurrentCardProperty() {
        return currentCard;
    }

    /**
     * Indicates the end of the management phase for goods.
     *
     * @param goodsMap coordinates of storage where goods to be loaded
     */

    public void finishGoodManage(Map<Integer, ArrayList<Integer>> goodsMap) {
        try {
            server.manageMessage(client, new ManageGoods(myPlayer, goodsMap));
            shipboardBuilders.get(myPlayer).unlockShipboard();
            shipboardBuilders.get(myPlayer).setInteractive(false);
            switchToFlyBoard();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Indicates the end of the management phase for astronauts.
     *
     * @param choiceMap where keys represent coordinate of cabin
     */

    public void finishCabinManage(Map<Integer, Integer> choiceMap) {
        try {
            server.manageMessage(client, new ManageCabins(myPlayer.getNickname(), choiceMap));
            shipboardBuilders.get(myPlayer).unlockShipboard();
            shipboardBuilders.get(myPlayer).setInteractive(false);
            switchToFlyBoard();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    public void quitFlying() {
        try {
            resetResponse();
            server.manageMessage(client, new LeaveFlight(myPlayer.getNickname()));
            waitForResponse();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }
}