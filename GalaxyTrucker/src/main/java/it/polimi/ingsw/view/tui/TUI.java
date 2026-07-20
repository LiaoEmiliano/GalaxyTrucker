package it.polimi.ingsw.view.tui;

import it.polimi.ingsw.enums.*;
import it.polimi.ingsw.message.*;
import it.polimi.ingsw.model.*;
import it.polimi.ingsw.model.adventurecards.*;
import it.polimi.ingsw.model.components.Cabin;
import it.polimi.ingsw.model.components.Component;
import it.polimi.ingsw.model.components.Empty;
import it.polimi.ingsw.model.components.Storage;
import it.polimi.ingsw.network.client.*;
import it.polimi.ingsw.network.server.*;
import it.polimi.ingsw.view.UI;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.*;

public class TUI implements UI, Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private int port;
    private String serverIp;
    private ServerHandler serverHandler;
    private Server server = null;
    private Client client;
    private ClientMessageVisitor clientMessageVisitor;
    private int numLobbies = -1;
    private boolean validNickname = false;
    private boolean availableLobby = false;
    private int gamePhase;
    private String myNickname;
    private final transient StringBuffer responseLock = new StringBuffer();
    private boolean responseReceived = false;
    private Player myPlayer;
    private volatile String travelPhaseToDo = "playerChoice";
    private AdventureCard currentCard = null;
    private String travelPhaseMessage = null;
    private final int[] hourglass = {0, 0};
    private int maxHourglassSteps;
    private int level;
    private int connectionType;
    private final Scanner in = new Scanner(System.in);
    private boolean isRunning = true;

//    private ArrayList<String> nicknames;

    @Override
    public void setCurrentCard(AdventureCard card, String currentPlayerNickname) {
        this.currentCard = card;
    }

    @Override
    public void setTravelPhaseMessage(String m) {
        this.travelPhaseMessage = m;
    }


    @Override
    public void setPlayers(ArrayList<Player> players) {
        for (Player p : players) {
            if (p.getNickname().equals(myNickname)) {
                myPlayer = p;
                break;
            }
        }
    }

    @Override
    public void setCurrentPlayerNickname(String currentPlayerNickname) {

    }

    @Override
    public void start() {
        this.serverIp = serverIpChoice();
        this.connectionType = connectionChoice();

        if (connectionType == 1) {
            //RMI
            rmiConnect();
        } else {
            //SOCKET
            socketConnect();
        }

        try {
            int choiceNum;
            do {
                int numPlayers = -1;
                do {
                    choiceNum = lobbyChoice();
                } while (choiceNum == -2);

                this.myNickname = chooseNickname();

                if (choiceNum == -1) {
                    numPlayers = askNumPlayers();
                    this.level = chooseLevel();
                }

                handleLobby(choiceNum, numPlayers);

                if (choiceNum != -1) {
                    if (!isLobbyAvailable()) {
                        System.out.println("Lobby is full");
                    } else if (!isNicknameValid()) {
                        System.out.println("Nickname is unavailable");
                    }
                }
            } while (!isLobbyAvailable() || !isNicknameValid());

            server.manageMessage(client, new NewPlayer());
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }


    }

    public void requestServerInfo() throws RemoteException {
        if (connectionType == 2) {
            resetResponse();
            serverHandler.manageMessage(client, new ServerInfo());
            waitForResponse();
        } else {
            resetResponse();
            server.manageMessage(client, new ServerInfo());
            waitForResponse();
        }
    }

    public void rmiConnect() {
        try {
            MessageBus messageBus = new MessageBus();
            this.client = new ClientImplementation(messageBus);
            this.clientMessageVisitor = new ClientMessageVisitor(this, messageBus, (ClientImplementation) client);

            Registry registry = LocateRegistry.getRegistry(serverIp, 1234);
            server = (Server) registry.lookup("GalaxyTrucker");

            Thread pingThread = getPingThread();
            pingThread.start();
        } catch (Exception e) {
            System.out.println("Connection to server has been lost");
        }
    }

    private Thread getPingThread() {
        Thread pingThread = new Thread(() -> {
            while (isRunning) {
                try {
                    ping();
                    Thread.sleep(1000);
                } catch (RemoteException ex) {
                    System.out.println("Cannot receive from server. Stopping...");
                    isRunning = false;
                    break;
                } catch (InterruptedException ex) {
                    System.out.println("Ping thread interrupted.");
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        pingThread.setDaemon(true);
        return pingThread;
    }

    public void socketConnect() {
        try {
            try {
                Socket serv = new Socket(serverIp, 8888);

                serverHandler = new ServerHandler(serv);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }

            MessageBus messageBus = new MessageBus();
            this.client = new ClientImplementation(messageBus);
            this.clientMessageVisitor = new ClientMessageVisitor(this, messageBus, (ClientImplementation) client);

            serverHandlerThread();

        } catch (Exception e) {
            System.out.println("Connection to server has been lost");
        }
    }

    public void serverHandlerThread() {
        Thread serverReceiveThread = new Thread(() -> {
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
    }

    public void handleLobby(int choiceNum, int numPlayers) throws IOException {
        if (choiceNum == -1) {
            //CREATE LOBBY
            CreateLobby msg = new CreateLobby(numPlayers, this.myNickname, this.level);
            msg.setUiType("TUI");
            if (this.connectionType == 2) {
                resetResponse();
                serverHandler.manageMessage(client, msg);
                waitForResponse();

                this.server = createConnectionHandler();
            } else {
                resetResponse();
                server.manageMessage(client, msg);
                waitForResponse();
            }
        } else {
            //JOIN LOBBY
            JoinLobby msg = new JoinLobby(choiceNum, this.myNickname);
            msg.setUiType("TUI");

            if (connectionType == 2) {
                resetResponse();
                serverHandler.manageMessage(client, msg);
                waitForResponse();
                if (isNicknameValid() && isLobbyAvailable()) {
                    this.server = createConnectionHandler();
                }
            } else {
                resetResponse();
                this.server.manageMessage(client, msg);
                waitForResponse();
            }
        }
    }

    private ConnectionHandler createConnectionHandler() throws IOException {
        ConnectionHandler connectionHandler = null;
        try {
            boolean flag = true;
            while (flag) {
                if (available(serverIp, port)) {
                    Socket lobbySocket = new Socket(serverIp, port);

                    connectionHandler = new ConnectionHandler(lobbySocket);
                    flag = false;
                }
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
                        break;
                    } catch (Exception e) {
                        System.err.println("[Client Error] Unexpected error in receive loop: " + e.getMessage());
                        break;
                    }
                }
                System.out.println("[Client] ConnectionHandler receive loop terminated");
            }).start();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
        return connectionHandler;
    }

    private int chooseLevel() {
        int level;
        System.out.println("Choose your favourite connection method between [1] , [2]: ");
        System.out.println("[1] --> Newbie travel");
        System.out.println("[2] --> Normal travel");

        do {
            if (in.hasNextInt()) {
                level = in.nextInt();
                in.nextLine();
                if (level == 1) {
                    return 0;
                } else if (level == 2) {
                    return level;
                } else
                    System.out.println("Invalid input, choose between [1 - 2]");
            } else {
                in.nextLine();
                System.out.println("Invalid input, choose between [1 - 2]");
            }
        } while (true);
    }

    public void ping() throws RemoteException {
        server.receive(client);
    }

    /**
     * Makes the user choose the serverIp of the server to connect
     *
     * @return String that is the serverIp of the server to connect
     */
    private String serverIpChoice() {
        String selection = "";

        while (!validIp(selection)) {
            System.out.println("Please insert the serverIp of the server you want to connect or localhost: ");

            selection = in.nextLine();
        }

        return selection;
    }

    /**
     * Check if the input of the user is a valid ip
     *
     * @return boolean that indicates if is a valid ip or not
     */
    private boolean validIp(String ip) {
        if (ip == null) {
            return false;
        }
        if (!ip.equals("localhost")) {
            String[] split = ip.split("\\.");
            if (split.length != 4) {
                return false;
            }

            for (String part : split) {
                try {
                    int num = Integer.parseInt(part);

                    if (num < 0 || num > 255) {
                        return false;
                    }
                } catch (NumberFormatException e) {
                    return false;
                }
            }
        }
        return available(ip, 8888);
    }

    /**
     * Check if the server is available
     *
     * @param host ip of the server
     * @param port number of the port of the server
     * @return boolean true if the server is ready, false if not
     */
    private boolean available(String host, int port) {
        try {
            Socket temp = new Socket();
            temp.connect(new InetSocketAddress(host, port), 5000);
            temp.close();
            return true;
        } catch (IOException e) {
            System.out.println("Connection failed");
            return false;
        }
    }

    public String getMyNickname() {
        return myPlayer.getNickname();
    }

    /**
     * Makes the user choose a connection method
     *
     * @return int that represents a choice between RMI or Socket
     */
    private int connectionChoice() {
        boolean validInput = false;

        int selection = 0;

        do {
            System.out.println("Choose your favourite connection method between [1] , [2]: ");
            System.out.println("[1] --> RMI");
            System.out.println("[2] --> Socket");
            if (in.hasNextInt()) {
                selection = in.nextInt();
                in.nextLine();
                validInput = true;
            } else {
                in.next();
            }

            if (!validInput || (selection != 1 && selection != 2))
                System.out.println("Invalid selection! Try again");
        } while (!validInput || (selection != 1 && selection != 2));

        return selection;
    }

    /**
     * Makes the user choose to join or create a lobby
     *
     * @return int that represents the choice taken
     */
    private int lobbyChoice() throws RemoteException {
        boolean validInput = false;

        int selection = 0;
        do {
            requestServerInfo();
            System.out.println("Do you want to enter a lobby or create one?");
            System.out.println("[Enter lobby's number] --> Existing Lobby");
            System.out.println("[-1] --> New Lobby");
            System.out.println("[-2] --> Refresh lobbies");
            if (in.hasNextInt()) {
                selection = in.nextInt();
                in.nextLine();
                validInput = true;
            } else {
                in.next();
            }

            if ((selection >= this.numLobbies || selection < 0) && selection != -1 && selection != -2 || !validInput)
                System.out.println("Invalid choice, try again!");
            else if (selection == -1) System.out.println("You have chosen: Create a new lobby!");
            else if (selection != -2) System.out.println("You have chosen: Join lobby number " + selection + " !");
        } while (((selection >= this.numLobbies || selection < 0) && selection != -1) || !validInput);

        return selection;
    }

    /**
     * Asks user how many players will play in the new match
     *
     * @return number of players
     */
    private int askNumPlayers() {
        boolean validInput = false;
        int num = 0;
        do {
            System.out.println("How many players will play in the game?");
            if (in.hasNextInt()) {
                num = in.nextInt();
                in.nextLine();
                validInput = true;
            } else {
                in.next();
            }
            if (!validInput || num < 2 || num > 4)
                System.out.println("Invalid number, choose between [2], [3], [4]");
        } while (!validInput || num < 2 || num > 4);
        return num;
    }

    /**
     * Makes user input a nickname
     *
     * @return String that contains the chosen name
     */
    private String chooseNickname() {
        System.out.println("Please enter a nickname of your choice:");
        return in.nextLine();
    }

    private boolean isNicknameValid() {
        return validNickname;
    }

    private boolean isLobbyAvailable() {
        return availableLobby;
    }

    @Override
    public void setLobbyAvailable(boolean available) {
        this.availableLobby = available;
    }

    /**
     * prints list of joinable lobbies
     */
    public void showLobbies(ArrayList<String> lobbies) {
        numLobbies = lobbies.size();

        System.out.println("List of Lobbies");
        for (String lobby : lobbies) {
            System.out.println(lobby);
        }

    }

    @Override
    public void showLobbyInfo(ArrayList<String> nicknames, int maxPlayers) {
        String ret = "Lobby " + nicknames.size() + "/" + maxPlayers + "\n";
        for (String nickname : nicknames) {
            ret = ret.concat("-" + nickname + "\n");
        }
        System.out.println(ret);
    }

    @Override
    public void setNicknameok(boolean validNickname) {
        this.validNickname = validNickname;
    }

    @Override
    public void setServer(Server server) {
        this.server = server;
    }

    @Override
    public void setPort(int port) {
        this.port = port;
    }

    @Override
    public void showMessage(String message) {
        System.out.println(message);
    }

    @Override
    public void ended() {

    }

    public void setGamePhase(int gamePhase) {
        this.gamePhase = gamePhase;
    }

    public void setComponentInHand(Component component) {
        this.myPlayer.setComponentInHand(component);
    }

    public int askActionChoice() {
        boolean validInput = false;
        int choice = 0;
        do {
            System.out.println("Select an action from the following choices:");
            System.out.println("[1] --> Draw a component");
            System.out.println("[2] --> See others' shipboards");
            System.out.println("[3] --> Use reserved components");
            System.out.println("[4] --> View revealed components");
            System.out.println("[5] --> View visible decks");
            System.out.println("[6] --> End your construction phase");
            if (this.level != 0) {
                System.out.println("[7] --> Reverse the hourglass");
                int currentTime = (int) System.currentTimeMillis() / 1000;
                int remainingTime = 180 - (currentTime - hourglass[0]);
                if (remainingTime < 0) {
                    System.out.println("You can revert the hourglass now! "
                            + "Remaining steps: [" + (this.maxHourglassSteps - hourglass[1]) + "]");
                } else {
                    System.out.println("You still have to wait [" + remainingTime + " sec] before reverting the hourglass. "
                            + "Remaining steps: [" + (this.maxHourglassSteps - hourglass[1]) + "]");
                }
            }

            if (in.hasNextInt()) {
                choice = in.nextInt();
                in.nextLine();
                validInput = true;
            } else {
                in.next();
            }
            if (!validInput || choice < 1 || choice > 7 || (choice == 7 && this.level == 0)) {
                if (this.level != 0)
                    System.out.println("Invalid number, choose between [1 - 7]");
                else
                    System.out.println("Invalid number, choose between [1 - 6]");
            }
        } while (!validInput || choice < 1 || choice > 7 || (choice == 7 && this.level == 0));
        return choice;
    }


    public void constructionPhase(Player player) {
        this.myPlayer = player;
        hourglass[0] = (int) System.currentTimeMillis() / 1000;
        while (this.gamePhase == 0) {
            System.out.println("[My shipboard]");
            showShipboard(this.myPlayer.getShipboard());

            int choice = askActionChoice();
            if (this.gamePhase == 0) {
                switch (choice) {
                    case 1:
                        try {
                            resetResponse();
                            server.manageMessage(client, new DrawComponent(this.myPlayer.getNickname()));
                            waitForResponse();

                            manageComponentAction();
                        } catch (RemoteException e) {
                            throw new RuntimeException(e);
                        }
                        break;

                    case 2:
                        try {
                            resetResponse();
                            server.manageMessage(client, new ShipboardInfo(this.myPlayer.getNickname()));
                            waitForResponse();

                        } catch (RemoteException e) {
                            throw new RuntimeException(e);
                        }
                        break;

                    case 3:
                        try {
                            manageReservedComponent();
                        } catch (RemoteException e) {
                            throw new RuntimeException(e);
                        }
                        break;

                    case 4:
                        manageRevealedComponentsAction();
                        break;

                    case 5:
                        manageDeckAction();
                        break;

                    case 6:
                        try {
                            resetResponse();
                            server.manageMessage(client, new EndPhase(this.myPlayer.getNickname()));
                            waitForResponse();
                            this.gamePhase = 1;
                        } catch (RemoteException e) {
                            throw new RuntimeException(e);
                        }
                        break;

                    case 7:
                        try {
                            resetResponse();
                            server.manageMessage(client, new RevertHourglass(this.myPlayer.getNickname(), false));
                            waitForResponse();
                        } catch (RemoteException e) {
                            throw new RuntimeException(e);
                        }
                    default:
                        System.out.println("Waiting to be defined");
                        break;
                }
            }
        }
    }

    public void revertHourglass() {
        this.hourglass[0] = (int) System.currentTimeMillis() / 1000;
        this.hourglass[1]++;
    }


    public void manageReservedComponent() throws RemoteException {
        Shipboard shipboard = this.myPlayer.getShipboard();
        StringBuilder result = new StringBuilder();
        boolean validInput = false;
        int choice = -1;
        do {
            if (shipboard.getReservedComponents() != null && this.gamePhase == 0) {
                result.append("Reserved component:\n");
                result.append("[1] --> ").append(shipboard.getReservedComponents()[0].getName()).append("\n");
                if (!shipboard.getReservedComponents()[0].isEmpty())
                    result.append(buildComponentInfo(shipboard.getReservedComponents()[0])).append("\n");
                result.append("[2] --> ").append(shipboard.getReservedComponents()[1].getName()).append("\n");
                if (!shipboard.getReservedComponents()[1].isEmpty())
                    result.append(buildComponentInfo(shipboard.getReservedComponents()[1])).append("\n");
            }
            System.out.println(result);
            System.out.println("Choose the component to take in hand[-1 to exit]:");
            if (in.hasNextInt()) {
                choice = in.nextInt();
                in.nextLine();
                if (choice == 1 || choice == 2) {
                    choice--;
                    validInput = true;
                } else {
                    System.out.println("Invalid number, choose between [1 - 2]");
                }
            } else {
                System.out.println("Invalid number, choose between [1 - 2]");
            }
        } while (choice != -1 && !validInput && this.gamePhase == 0);
        Component component = new Empty();
        if (this.gamePhase == 0)
            component = shipboard.getReservedComponentByPos(choice);

        if (this.gamePhase == 0 && !component.isEmpty()) {
            try {
                resetResponse();
                server.manageMessage(client, new GetReservedComponent(myNickname, choice));
                waitForResponse();
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }

            if (!this.myPlayer.getComponentInHand().isEmpty()) {
                showComponentInHand();
                manageComponentAction();
            }

        } else {
            System.out.println("This slot is empty!");
        }
    }

    public void manageRevealedComponentsAction() {
        boolean exit = false;

        do {
            int choice;
            try {
                resetResponse();
                server.manageMessage(client, new RevealedComponentsInfo());
                waitForResponse();
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }

            System.out.println("Select a revealed component by [uid] (-1 to exit):");
            choice = in.nextInt();
            in.nextLine();
            if (choice == -1) {
                exit = true;
            } else if (this.gamePhase == 0) {
                try {
                    resetResponse();
                    server.manageMessage(client, new GetRevealedComponent(choice, this.myPlayer.getNickname()));
                    waitForResponse();
                    if (!this.myPlayer.getComponentInHand().isEmpty()) {
                        exit = true;
                        manageComponentAction();
                    }
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
            }
        } while (!exit && this.gamePhase == 0);
    }

    public void manageComponentAction() throws RemoteException {
        boolean validInput = false;
        int choice = 0;
        boolean managed = false;
        while (this.gamePhase == 0 && !managed) {
            while ((choice < 1 || choice > 4 || !validInput) && !this.myPlayer.getComponentInHand().isEmpty()) {
                showShipboard(myPlayer.getShipboard());
                System.out.println("Select an action from the following choices:");
                System.out.println("[1] --> Launch the component");
                System.out.println("[2] --> Rotate the component");
                System.out.println("[3] --> Reserve the component");
                System.out.println("[4] --> Throw away the component");
                if (in.hasNextInt()) {
                    choice = in.nextInt();
                    in.nextLine();
                    validInput = true;
                } else {
                    in.next();
                }
                if (choice < 1 || choice > 4 || !validInput)
                    System.out.println("Invalid number, choose between [1], [2], [3]");
            }

            validInput = false;
            if (this.gamePhase != 0) {
                return;
            }
            switch (choice) {
                case 1:
                    int row = 0;
                    int column = 0;
                    boolean launched;
//                    do {
                    System.out.println("Select the row to launch the component(put -1 to back):");
                    if (in.hasNextInt()) {
                        row = in.nextInt();
                        in.nextLine();
                        if (row == -1) break;
                        if (row >= 0 && row < 5) {
                            validInput = true;
                        }
                    } else {
                        System.out.println("Invalid number, choose a valid row [0 - 4]!");
                    }

                    if (this.gamePhase == 0 && validInput) {
                        validInput = false;
                        do {
                            System.out.println("Select the column to launch the component(put -1 to back):");
                            if (in.hasNextInt()) {
                                column = in.nextInt();
                                in.nextLine();
                                if (column == -1) break;
                                if (column >= 0 && column < 7) {
                                    validInput = true;
                                }
                            } else {
                                System.out.println("Invalid number, choose a valid column [0 - 6]!");
                            }
                        } while (!validInput);
                    }


                    if (this.gamePhase == 0 && validInput) {
                        Shipboard toShow = new Shipboard(myPlayer.getShipboard());
                        launched = toShow.launchComponent(myPlayer.getComponentInHand(), row, column);
                        if (launched) {
                            System.out.println("[My shipboard after launch] ");
                            showShipboard(toShow);
                            String input;
                            do {
                                System.out.println("Do you want to continue? [Y/N]");
                                input = in.next();
                                if (!input.equalsIgnoreCase("y") && !input.equalsIgnoreCase("n")) {
                                    System.out.println("Invalid input, choose between [Y/N]!");
                                }
                            } while (!input.equalsIgnoreCase("y") && !input.equalsIgnoreCase("n"));

                            if (input.equalsIgnoreCase("y")) {
                                managed = true;
                                resetResponse();
                                server.manageMessage(client, new UpdateMyPlayer(myPlayer, Action.Launch, row, column));
                                waitForResponse();
                            }
                        }else{
                            System.out.println("It's not possible to launch this component here!");
                        }
                    }
                    break;

                case 2:
                    System.out.println("[Left] or [right]?");
                    String clockwise = in.next();
                    int rotation = 0;
                    if (clockwise.equalsIgnoreCase("Left")) {
                        rotation = -1;
                    } else if (clockwise.equalsIgnoreCase("Right")) {
                        rotation = 1;
                    }
                    resetResponse();
                    server.manageMessage(client, new UpdateMyPlayer(myPlayer, Action.Rotate, -1, rotation));
                    waitForResponse();
                    break;

                case 3:
                    if (this.gamePhase != 0)
                        return;

                    System.out.println("You have the following components in reserve:");
                    Component[] reservedComponents = this.myPlayer.getShipboard().getReservedComponents();
                    boolean hasAvailable = false;
                    for (int i = 0; i < reservedComponents.length; i++) {
                        System.out.println("[" + (i + 1) + "] --> ");
                        if (reservedComponents[i].isEmpty()) {
                            System.out.println("Empty");
                            hasAvailable = true;
                        } else {
                            showComponent(reservedComponents[i]);
                        }

                    }
                    if (this.gamePhase == 0 && hasAvailable) {
                        System.out.println("Do you want to reserve the component([Yes] or [No])?");
                        String response = in.next();
                        if (response.equalsIgnoreCase("Yes")) {
                            if (this.gamePhase == 0 && this.myPlayer.reserveComponent(getComponentInHand())) {
                                resetResponse();
                                server.manageMessage(client, new UpdateMyPlayer(myPlayer, Action.Reserve, -1, -1));
                                waitForResponse();
                                managed = true;
                            }
                        }
                    } else if(!hasAvailable){
                        System.out.println("Already full!");
                    }
                    break;

                case 4:
                    try {
                        if (this.gamePhase != 0)
                            return;
                        ReturnComponent returnComponent = new ReturnComponent(myPlayer);
                        returnComponent.setBroadcastMessage(buildComponentInfo(myPlayer.getComponentInHand()).toString());
                        resetResponse();
                        server.manageMessage(client, returnComponent);
                        waitForResponse();
                        if (getComponentInHand().isEmpty()) {
                            managed = true;
                        } else {
                            System.out.println("Not returned the component successfully!");
                        }
                    } catch (RemoteException e) {
                        throw new RuntimeException(e);
                    }

            }

            if (!managed && this.gamePhase == 0) {
                showComponentInHand();
            }
        }
    }


    @Override
    public void travelPhase() {
        resetTravelPhaseToDo();
        do {
            switch (travelPhaseToDo) {
                case "playerChoice" -> {
                    travelPhaseActionChoice();
                }
                case "cardInput" -> {
//                    getCardInput();
                }
                case "showEffect" -> {
                    showCardEffect();
                }
                case "showCard" -> {
                    showCard();
                }
                case "showCardProcess" -> {
                    showCardProcess();
                }
                case "showMessage" -> {
                    showTravelPhaseMessage();
                }
                case "notApplied" -> {
                    showNotApplied();
                }

            }
        } while (gamePhase == 2);
    }

    private void showNotApplied() {
        System.out.println(this.travelPhaseMessage);
        resetResponse();
        waitForResponse();
    }

    private void showCardProcess() {
        System.out.println(this.travelPhaseMessage);
        resetResponse();
        waitForResponse();
    }

    @Override
    public void getPlayerOptionAnswer(String message, String msgForGUI, int maxIndex, boolean isNumIndex) {
        int result = -1;
        boolean validInput = false;
        do {
            System.out.println(message);
            if (in.hasNextInt()) {
                result = in.nextInt();
                in.nextLine();
                validInput = true;
            } else {
                in.next();
                System.out.println("Invalid input");
            }
        } while (!validInput);
        try {
            server.manageMessage(client, new PlayerOptionAnswer(myPlayer, result));
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void getPlayerInput(String message, int maxIndex) {
        int result = -1;
        boolean validInput = false;
        do {
            System.out.println(message);
            if (in.hasNextInt()) {
                result = in.nextInt();
                in.nextLine();
                validInput = result >= 0;
            } else {
                in.next();
                System.out.println("Invalid input");
            }
        } while (!validInput);
        try {
            server.manageMessage(client, new PlayerFirstAnswer(myPlayer, result));
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    private void showTravelPhaseMessage() {
        System.out.println(this.travelPhaseMessage);
        resetTravelPhaseToDo();
    }

    @Override
    public void travelPhaseActionChoice() {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String inputLine = null;
        String expectedState = "playerChoice";
        this.travelPhaseToDo = "playerChoice";
        do {
            int choice;
            System.out.println("[MY]");
            showTravelInfo(myPlayer);
            System.out.println("Select an action from the following choices:");
            System.out.println("[1] --> Draw a card");
            System.out.println("[2] --> Show others' shipboard status");
            System.out.println("[3] --> left the game");
            while (gamePhase == 2 && travelPhaseToDo.equals(expectedState)) {
                try {
                    if (reader.ready()) {
                        inputLine = reader.readLine();
                        if (inputLine != null) {
                            break;
                        }
                    }
                    Thread.sleep(100);

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("Action choice input was interrupted.");
                    return;
                } catch (IOException e) {
                    System.err.println("Error reading input: " + e.getMessage());
                    return;
                }
            }
            if (inputLine == null) {
                System.out.println();
                return;
            }
            if (inputLine.isEmpty()) {
                choice = -1;
            } else
                choice = Integer.parseInt(inputLine.trim());

            switch (choice) {
                case 1 -> {
                    try {
                        resetResponse();
                        server.manageMessage(client, new DrawCard(myPlayer.getNickname()));
                        waitForResponse();
                    } catch (RemoteException e) {
                        throw new RuntimeException(e);
                    }
                }
                case 2 -> {
                    try {
                        resetResponse();
                        server.manageMessage(client, new ShipboardInfo(this.myPlayer.getNickname()));
                        waitForResponse();
                    } catch (RemoteException e) {
                        throw new RuntimeException(e);
                    }
                }
                case 3 -> {
                    try {
                        resetResponse();
                        server.manageMessage(client, new LeaveFlight(myNickname));
                        waitForResponse();
                        travelPhaseToDo = "next";
                    } catch (RemoteException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        } while (!this.travelPhaseToDo.equals("next") && this.gamePhase == 2);
    }

    public void manageDeckAction() {
        boolean validInput = false;
        int choice = 0;
        if (this.gamePhase == 0 && myPlayer.isFirstComponentLaunched()) {
            do {
                System.out.println("Select a deck:");
                System.out.println("[1] --> First deck");
                System.out.println("[2] --> Second deck");
                System.out.println("[3] --> Third deck");
                System.out.println("[4] --> All decks");
                if (in.hasNextInt()) {
                    choice = in.nextInt();
                    in.nextLine();
                    validInput = true;
                } else {
                    in.next();
                }
                if ((!validInput || choice < 1 || choice > 4) && this.gamePhase == 0)
                    System.out.println("Invalid number, choose between [1], [2], [3], [4]");
            } while ((!validInput || choice < 1 || choice > 4) && this.gamePhase == 0);

            try {
                if (this.gamePhase == 0) {
                    resetResponse();
                    server.manageMessage(client, new DeckInfo(choice));
                    waitForResponse();
                }
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        } else {
            System.out.println("You need to launch at least one component first!");
            notifyServerResponse();
        }

    }

    public int getGamePhase() {
        return gamePhase;
    }

    @Override
    public void setMaxHourglassSteps(int maxHourglassSteps) {
        this.maxHourglassSteps = maxHourglassSteps;
    }

    public void showGroups(List<List<int[]>> groups) {
        int i = 0;

        if (groups != null && groups.size() > 1) {
            for (List<int[]> group : groups) {
                System.out.println("Group " + (i + 1) + ":");
                i++;
                Shipboard toShow = new Shipboard(myPlayer.getShipboard(), group);
                showShipboard(toShow);
            }
        } else {
            System.out.println("Your shipboard is perfect!");
        }
    }

    public void checkPhaseAction(List<List<int[]>> groups) throws RemoteException {
        int choice;
        boolean validInput = false;

        if (groups != null && groups.size() > 1) {
            do {
                System.out.println("Choose one of the groups to keep " + "[1 - " + groups.size() + "]:");
                if (in.hasNextInt()) {
                    choice = in.nextInt();
                    in.nextLine();
                    if (choice > 0 && choice <= groups.size()) {
                        resetResponse();
                        server.manageMessage(client, new CheckShipboardPhase(RequestState.SELECTED, this.myNickname, groups.get(choice - 1)));
                        waitForResponse();
                        validInput = true;
                    }
                } else {
                    System.out.println("Invalid number, choose between [1 - " + groups.size() + "]");
                }
            } while (!validInput);
        }

        System.out.println("[Your shipboard after check]");
        showShipboard(myPlayer.getShipboard());

        if(this.gamePhase != 2){
            resetResponse();
            server.manageMessage(client, new PrepareToTravel(this.myNickname, RequestState.REQUESTED));
            waitForResponse();
        }
    }

    @Override
    public void setCount(int count) {

    }

    @Override
    public void prepareAction(Map<AlienType, ArrayList<int[]>> coordinates) throws RemoteException {


        boolean validInput = false;
        Map<AlienType, int[]> choices = new HashMap<>();
        choices.put(AlienType.Power, new int[]{-1, -1});
        choices.put(AlienType.Speed, new int[]{-1, -1});

        showCabinList(coordinates);
        String yesOrNo;

        if (!coordinates.get(AlienType.Power).isEmpty()) {
            do {
                System.out.println("Do you want to put [" + AlienType.Power.color + "] alien? [Y/N]");
                yesOrNo = in.nextLine();
                if (yesOrNo.equalsIgnoreCase("Y") || yesOrNo.equalsIgnoreCase("N")) {
                    validInput = true;
                } else {
                    System.out.println("Invalid input, choose between [Y] and [N]");
                }
            } while (!validInput);

            if (yesOrNo.equalsIgnoreCase("Y")) {
                choices.replace(AlienType.Power, chooseAlienCabin(AlienType.Power, coordinates));
            }
        } else {
            System.out.println("You have no cabins to put [" + AlienType.Power.color + "] alien!");
        }

        validInput = false;

        if (!coordinates.get(AlienType.Speed).isEmpty()) {
            do {
                System.out.println("Do you want to put [" + AlienType.Speed.color + "] alien? [Y/N]");
                yesOrNo = in.nextLine();
                if (yesOrNo.equalsIgnoreCase("Y") || yesOrNo.equalsIgnoreCase("N")) {
                    validInput = true;
                } else {
                    System.out.println("Invalid input, choose between [Y] and [N]");
                }
            } while (!validInput);
            validInput = false;
            do {
                if (yesOrNo.equalsIgnoreCase("Y")) {
                    int[] choice = chooseAlienCabin(AlienType.Speed, coordinates);
                    int[] previous = choices.get(AlienType.Power);
                    if (previous[0] != choice[0] && previous[1] != choice[1]) {
                        validInput = true;
                        choices.replace(AlienType.Speed, choice);
                    } else {
                        System.out.println("You have already put an alien here!");
                    }
                }
            } while (!validInput && yesOrNo.equalsIgnoreCase("Y"));
        } else {
            System.out.println("You have no cabins to put [" + AlienType.Speed.color + "] alien!");
        }

        resetResponse();
        server.manageMessage(client, new PrepareToTravel(this.myNickname, choices));
        waitForResponse();

        showTravelInfo(myPlayer);

        System.out.println("Please wait other players finish their preparation!");

        resetResponse();
        server.manageMessage(client, new EndPhase(this.myNickname, GamePhaseEnded.CheckPhaseEnded, "The player [" + this.myNickname + "] is ready to travel!"));
        waitForResponse();
    }

    private void showTravelInfo(Player player) {
        Shipboard shipboard = player.getShipboard();

        System.out.println("Shipboard status");
        System.out.println("[Energy]: " + shipboard.getRemainingBatteryAmount());

        System.out.println("[Astronauts]: " + shipboard.getTotalAstronauts());

        System.out.println("[Power]: ");
        System.out.println("Up --> " + shipboard.getBasePowerByOrientation(Orientation.North) + " - "
                + shipboard.getMaxPowerByOrientation(Orientation.North));
        System.out.println("Left --> " + shipboard.getBasePowerByOrientation(Orientation.West) + " - "
                + shipboard.getMaxPowerByOrientation(Orientation.West));
        System.out.println("Right --> " + shipboard.getBasePowerByOrientation(Orientation.East) + " - "
                + shipboard.getMaxPowerByOrientation(Orientation.East));
        System.out.println("Down --> " + shipboard.getBasePowerByOrientation(Orientation.South) + " - "
                + shipboard.getMaxPowerByOrientation(Orientation.South));
        System.out.println("Total --> " + shipboard.getTotalBasePower() + " - " + shipboard.getTotalMaxPower());

        System.out.println("[Speed]: " + shipboard.getBaseSpeed() + " - " + shipboard.getMaxSpeed());

        System.out.print("[Power alien]: ");
        if (shipboard.isAlienPresent(AlienType.Power))
            System.out.println("Yes");
        else
            System.out.println("No");

        System.out.print("[Speed alien]: ");
        if (shipboard.isAlienPresent(AlienType.Speed))
            System.out.println("Yes");
        else
            System.out.println("No");

        System.out.println("[Available storage spaces]: ");
        int[] availableSpaces = shipboard.getNumStorage();
        System.out.println("Red --> " + availableSpaces[0]);
        System.out.println("Others --> " + availableSpaces[1]);
        System.out.println("[Laps]: " + player.getLaps());
        System.out.println("[Position]: " + player.getPosition());
        System.out.println("[Score]: " + player.getScore());
        System.out.println("[Cosmic credits]: " + player.getCosmicCredits() + "\n");
    }

    private int[] chooseAlienCabin(AlienType type, Map<AlienType, ArrayList<int[]>> coordinates) {
        ArrayList<int[]> list = coordinates.get(type);
        int choice;

        do {
            if (type == AlienType.Power) {
                System.out.println("Choose one of the listed cabins to store [POWER] alien:");
            } else
                System.out.println("Choose one of the listed cabins to store [SPEED] alien:");

            if (in.hasNextInt()) {
                choice = in.nextInt();
                in.nextLine();
                if (choice > 0 && choice <= list.size()) {
                    return list.get(choice - 1);
                } else {
                    System.out.println("Invalid number, choose between [1 -" + list.size() + "]");
                }
            } else {
                System.out.println("Invalid number, choose between [1 -" + list.size() + "]");
            }
        } while (true);
    }

    private void showCabinList(Map<AlienType, ArrayList<int[]>> coordinates) {
        if (!coordinates.get(AlienType.Power).isEmpty()) {
            System.out.println("You have the following cabins to store [POWER] aliens:");

            ArrayList<int[]> list = coordinates.get(AlienType.Power);

            for (int i = 0; i < list.size(); i++) {
                System.out.println("[" + (i + 1) + "] --> [" + list.get(i)[0] + "," + list.get(i)[1] + "]");
            }

        }

        if (!coordinates.get(AlienType.Speed).isEmpty()) {
            System.out.println("You have the following cabins to store [SPEED] aliens:");

            ArrayList<int[]> list = coordinates.get(AlienType.Speed);

            for (int i = 0; i < list.size(); i++) {
                System.out.println("[" + (i + 1) + "] --> [" + list.get(i)[0] + "," + list.get(i)[1] + "]");
            }

        }
    }

    @Override
    public void setLocalComponentSet(ComponentSet componentSet) {

    }

    @Override
    public void requestOthersShipboardInfo() {

    }

    public StringBuilder buildComponentInfo(Component component) {
        StringBuilder result = new StringBuilder();
        result.append("[uid:").append(component.getUid()).append("] ").append("\n");

        return getComponentBuilder(component, result);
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


    public void showComponent(Component component) {
        System.out.println(buildComponentInfo(component));
    }

    public void showRevealedComponents(ArrayList<Component> revealedComponents) {
        System.out.println("Components Revealed:");

        for (Component revealedComponent : revealedComponents) {
            showComponent(revealedComponent);
        }
    }

    private StringBuilder buildDeckInfo(Deck deck) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < deck.getCards().size(); i++) {
            result.append("[").append((i + 1)).append("] --> ")
                    .append(deck.getCards().get(i).getName())
                    .append("\n");
            result.append("Effect: ")
                    .append(deck.getCards().get(i).getDescription())
                    .append("\n\n");
        }

        return result;
    }

    public void showDeckInfo(ArrayList<Deck> decks, int deckId) {
        if (deckId == 4) {
            for (int i = 0; i < decks.size(); i++) {
                System.out.println("[Deck " + (i + 1) + "]");
                System.out.print(buildDeckInfo(decks.get(i)));
            }
        } else {
            System.out.print(buildDeckInfo(decks.get(deckId)));
        }
    }

    public void showShipboard(Shipboard shipboard) {
        Component[][] space = shipboard.getSpace();
        StringBuilder result = new StringBuilder();
        if (shipboard.getReservedComponents() != null) {
            result.append("Reserved component:\n");
            result.append("[1] --> ").append(shipboard.getReservedComponents()[0].getName()).append("\n");
            if (!shipboard.getReservedComponents()[0].isEmpty())
                result.append(buildComponentInfo(shipboard.getReservedComponents()[0])).append("\n");
            result.append("[2] --> ").append(shipboard.getReservedComponents()[1].getName()).append("\n");
            if (!shipboard.getReservedComponents()[1].isEmpty())
                result.append(buildComponentInfo(shipboard.getReservedComponents()[1])).append("\n");
        }

        final int CELL_WIDTH = 17;
        result.append(" ".repeat(7));
        for (int i = 0; i < 7; i++) {
            result.append(" ".repeat(CELL_WIDTH / 2)).append(i).append(" ".repeat(CELL_WIDTH / 2));
        }
        result.append("\n");

        for (int i = 0; i < space.length; i++) {
            result.append(" ".repeat(7));
            for (int j = 0; j < 7; j++) {
                result.append("+").append("-".repeat(CELL_WIDTH - 2)).append("+");
            }
            result.append("\n");
            result.append(" ".repeat(7));
            for (int j = 0; j < 7; j++) {
                Component component = space[i][j];

                if (!component.isUndefinedSpace()) {
                    int northValue = component.getConnectionType(Orientation.North).value;
                    String northStr = String.valueOf(northValue);

                    int northPadding = (CELL_WIDTH - 2 - northStr.length()) / 2;
                    String northLeftPad = " ".repeat(northPadding);
                    String northRightPad = " ".repeat(CELL_WIDTH - 2 - northStr.length() - northPadding);

                    result.append("|").append(northLeftPad).append(northValue).append(northRightPad).append("|");
                } else {

                    int northPadding = (CELL_WIDTH - 2) / 2;
                    String northLeftPad = " ".repeat(northPadding);
                    String northRightPad = " ".repeat(CELL_WIDTH - 2 - northPadding);

                    result.append("|").append(northLeftPad).append(northRightPad).append("|");
                }
            }
            result.append("\n");

            result.append(" ".repeat(3)).append(i).append(" ".repeat(3));
            for (int j = 0; j < 7; j++) {
                Component component = space[i][j];
                if (!component.isUndefinedSpace()) {
                    String name = component.getName();

                    int westValue = component.getConnectionType(Orientation.West).value;
                    int eastValue = component.getConnectionType(Orientation.East).value;
                    String westStr = String.valueOf(westValue);
                    String eastStr = String.valueOf(eastValue);

                    int availableSpace = CELL_WIDTH - 2 - westStr.length() - eastStr.length() - 2;

                    if (name.length() > availableSpace) {
                        name = name.substring(0, availableSpace);
                    }

                    int padding = (availableSpace - name.length()) / 2;
                    String leftPad = " ".repeat(padding);
                    String rightPad = " ".repeat(availableSpace - name.length() - padding);

                    result.append("|").append(westValue).append(" ")
                            .append(leftPad).append(name).append(rightPad)
                            .append(" ").append(eastValue).append("|");
                } else {
                    String name = "N.A.";
                    int availableSpace = CELL_WIDTH - 2 - 2;
                    int padding = (availableSpace - name.length()) / 2;
                    String leftPad = " ".repeat(padding);
                    String rightPad = " ".repeat(availableSpace - name.length() - padding);
                    result.append("|").append(" ")
                            .append(leftPad).append("N.A.").append(rightPad)
                            .append(" ").append("|");
                }

            }
            result.append("\n");
            result.append(" ".repeat(7));
            for (int j = 0; j < 7; j++) {
                Component component = space[i][j];
                if (!component.isUndefinedSpace()) {
                    int southValue = component.getConnectionType(Orientation.South).value;
                    String southStr = String.valueOf(southValue);

                    int southPadding = (CELL_WIDTH - 2 - southStr.length()) / 2;
                    String southLeftPad = " ".repeat(southPadding);
                    String southRightPad = " ".repeat(CELL_WIDTH - 2 - southStr.length() - southPadding);

                    result.append("|").append(southLeftPad).append(southValue).append(southRightPad).append("|");
                } else {
                    int southPadding = (CELL_WIDTH - 2) / 2;
                    String northLeftPad = " ".repeat(southPadding);
                    String northRightPad = " ".repeat(CELL_WIDTH - 2 - southPadding);

                    result.append("|").append(northLeftPad).append(northRightPad).append("|");
                }

            }
            result.append("\n");
        }
        result.append(" ".repeat(7));
        for (int j = 0; j < 7; j++) {
            result.append("+").append("-".repeat(CELL_WIDTH - 2)).append("+");
        }

        result.append("\n");
        System.out.println(result);
    }

    public void showOthersShipboards(ArrayList<Player> otherPlayers, Player currentPlayer) {
        for (Player p : otherPlayers) {
            System.out.println("[" + p.getNickname() + "]");
            System.out.println("Component in hand:");
            if (p.getComponentInHand().isEmpty()) {
                System.out.println("[Empty]");
            } else {
                showComponent(p.getComponentInHand());
                System.out.println("Description: " + p.getComponentInHand().getDescription());
            }

            showShipboard(p.getShipboard());
        }
    }

    public void showComponentInHand() {
        System.out.println("Component in hand:");
        if (this.myPlayer.getComponentInHand().isEmpty()) {
            System.out.println("[Empty]");
        } else {
            showComponent(this.myPlayer.getComponentInHand());
            System.out.println("Description: " + this.myPlayer.getComponentInHand().getDescription());
        }

    }

    public void notifyServerResponse() {
        synchronized (responseLock) {
            responseReceived = true;
            responseLock.notifyAll();
        }
    }

    public void showCard() {
        System.out.println("The drawn card is: " + currentCard.getName());
        System.out.println(currentCard.getDescription());
        resetResponse();
        waitForResponse();
    }

    @Override
    public synchronized void setTravelPhaseToDo(String travelPhaseToDo) {
        this.travelPhaseToDo = travelPhaseToDo;
    }

    @Override
    public void getPlayerFirstAnswer(String msgForGUI, int maxIndex, boolean isNumIndex) {
        int result = -1;
        boolean validInput = false;
        do {
            System.out.println(this.currentCard.getInputRequest());
            if (in.hasNextInt()) {
                result = in.nextInt();
                in.nextLine();
                validInput = true;
            } else {
                in.next();
                System.out.println("Invalid input");
            }
        } while (!validInput);
        try {
            server.manageMessage(client, new PlayerFirstAnswer(myPlayer, result));
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    private String buildSingleGoodInfo(Good good) {
        return "< " + good.getColour() + " >\n";
    }

    private String buildGoodsInfo(ArrayList<Good> goods) {
        StringBuilder goodsInfo = new StringBuilder();
        for (Good good : goods) {
            goodsInfo.append(buildSingleGoodInfo(good));
        }
        return goodsInfo.toString();
    }

    @Override
    public void manageCabinsAction(int remainingToLose) {
        ArrayList<Cabin> cabins = myPlayer.getShipboard().getCabins();
        Map<Integer, Integer> choiceMap = new HashMap<>();
        while (remainingToLose > 0 && myPlayer.getShipboard().getTotalAstronauts() > 0) {
            StringBuilder inputRequest = new StringBuilder("You chose to take this chance!\n");
            inputRequest.append("You still have to lose [")
                    .append(remainingToLose)
                    .append("] members!\n");
            inputRequest.append("You have the following cabins:\n");
            for (int i = 0; i < cabins.size(); i++) {
                Cabin cabin = cabins.get(i);
                inputRequest.append("[").append(i).append("] --> [")
                        .append(cabin.getRow()).append(",")
                        .append(cabin.getCol()).append("] ")
                        .append(cabin.getNumAstronauts())
                        .append(" astronauts ")
                        .append(cabin.getAlienType().color)
                        .append("\n");
            }
            inputRequest.append("\nChoose the cabin to lose members from(selecting a cabin will lose 1 member in it):");
            System.out.println(inputRequest);
            int choice = 0;
            do {
                if (in.hasNextInt()) {
                    choice = in.nextInt();
                    in.nextLine();
                    if (choice < 0 || choice >= cabins.size()) {
                        System.out.println("Invalid choice!");
                    }
                } else {
                    in.next();
                    System.out.println("Invalid input!");
                }
            } while (choice < 0 || choice >= cabins.size());
            Cabin selected = cabins.get(choice);
            if (selected.getNumAstronauts() > 0) {
                selected.loseAstronaut(1);

                if(choiceMap.containsKey(choice)) {
                    int amount = choiceMap.get(choice);
                    choiceMap.replace(choice, amount + 1);
                }else{
                    choiceMap.put(choice, 1);
                }
                remainingToLose--;
            } else if (selected.isAlienPresent()) {
                selected.setAlienPresence(AlienType.None);
                if(choiceMap.containsKey(choice)) {
                    int amount = choiceMap.get(choice);
                    choiceMap.replace(choice, amount + 1);
                }else{
                    choiceMap.put(choice, 1);
                }
                remainingToLose--;
            } else {
                System.out.println("This cabin is empty!");
            }
        }

        if (myPlayer.getShipboard().getTotalAstronauts() == 0) {
            System.out.println("You have no more members to lose!");
        }


        try {
            server.manageMessage(client, new ManageCabins(myPlayer.getNickname(), choiceMap));
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }


    private int askGoodAction(ArrayList<Good> goods, int goodIndex) {
        int choice = 0;
        do {
            System.out.println("Selected good:");
            System.out.println(buildSingleGoodInfo(goods.get(goodIndex)));
            System.out.println("Your current info:");
            System.out.println("[Available red spaces] --> ["
                    + myPlayer.getShipboard().getShipStats().getAvailableRedGoodSpace() + "]");
            System.out.println("[Available other spaces] --> ["
                    + myPlayer.getShipboard().getShipStats().getAvailableOtherGoodSpace() + "]");
            System.out.println("Select your action:");
            System.out.println("[1] --> Load the selected good");
            System.out.println("[2] --> Remove a good from the shipboard");
            System.out.println("[3] --> Select the previous good");
            System.out.println("[4] --> Select the next good");
            System.out.println("[5] --> Finish loading action");
            if (in.hasNextInt()) {
                choice = in.nextInt();
                in.nextLine();
                if (choice < 1 || choice > 5) {
                    System.out.println("Invalid input, choose between [1 - 5]");
                }
            } else {
                in.nextLine();
                System.out.println("Invalid input, choose between [1 - 5]");
            }
        } while (choice < 1 || choice > 5);

        return choice;
    }

    @Override
    public void manageGoodsAction(ArrayList<Good> goods) {
        int choice = 0;
        ArrayList<Storage> redStorages = myPlayer.getShipboard().getRedStorages();
        ArrayList<Storage> allStorages = myPlayer.getShipboard().getAllStorages();
        do {
            System.out.println("There are " + goods.size() + " goods to load:");
            System.out.println(buildGoodsInfo(goods));
            System.out.println("Select your action:");
            System.out.println("[1] --> Load the goods");
            System.out.println("[2] --> Reject the goods");
            if (in.hasNextInt()) {
                choice = in.nextInt();
                in.nextLine();
                if (choice != 1 && choice != 2)
                    System.out.println("Invalid input, choose between [1 - 2]");
            } else {
                in.nextLine();
                System.out.println("Invalid input, choose between [1 - 2]");
            }
        } while (choice != 1 && choice != 2);

        if (choice == 1 && !myPlayer.getShipboard().getAllStorages().isEmpty()) {
            int goodIndex = 0;
            do {
                choice = askGoodAction(goods, goodIndex);
                switch (choice) {
                    case 1 -> {
                        if (goods.get(goodIndex).isRed()) {
                            if (redStorages.isEmpty()) {
                                System.out.println("You have not red storages!");
                            } else {
                                choice = selectStorage(redStorages);
                                if (redStorages.get(choice).enoughSpace(1)) {
                                    Storage targetStorage = redStorages.get(choice);
                                    targetStorage.addGood(goods.get(goodIndex));
                                    goods.remove(goodIndex);
                                    if(goodIndex >= goods.size()) {
                                        goodIndex--;
                                    }
                                } else {
                                    System.out.println("It's full!");
                                }
                            }
                        } else {
                            if (allStorages.isEmpty()) {
                                System.out.println("You have not storages!");
                            } else {
                                choice = selectStorage(allStorages);
                                if (allStorages.get(choice).enoughSpace(1)) {
                                    Storage targetStorage = allStorages.get(choice);
                                    targetStorage.addGood(goods.get(goodIndex));
                                    goods.remove(goodIndex);
                                    if(goodIndex>=goods.size()){
                                        goodIndex = 0;
                                    }
                                } else {
                                    System.out.println("It's full!");
                                }
                            }
                        }
                    }

                    case 2 -> {
                        ArrayList<Storage> storages = myPlayer.getShipboard().getAllStorages();
                        if (storages.isEmpty()) {
                            System.out.println("You have no storages!");
                        } else {
                            choice = selectStorage(storages);
                            if (!storages.get(choice).getContents().isEmpty()) {
                                Good toRemove = storages.get(choice).getContents().removeFirst();
                                goods.add(toRemove);
                                System.out.println("A good removed from your storages and added to the goods list!");
                            } else {
                                System.out.println("It's empty!");
                            }
                        }
                    }

                    case 3 -> {
                        if (goodIndex > 0)
                            goodIndex--;
                        else
                            System.out.println("Out of bounds!");
                    }
                    case 4 -> {
                        if (goodIndex < goods.size() - 1)
                            goodIndex++;
                        else
                            System.out.println("Out of bounds!");
                    }

                    case 5 -> {
                        try {
                            Map<Integer, ArrayList<Integer>> goodsMap = buildGoodsMap(allStorages);
                            server.manageMessage(client, new ManageGoods(myPlayer, goodsMap));
                        } catch (RemoteException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }
            } while (choice != 5 && !goods.isEmpty());
        } else if (choice == 2) {
            System.out.println("You rejected the goods!");
        } else if (myPlayer.getShipboard().getAllStorages().isEmpty()) {
            System.out.println("You have not storages!");
        }
        try {
            if(choice != 5){
                Map<Integer, ArrayList<Integer>> goodsMap = buildGoodsMap(allStorages);
                server.manageMessage(client, new ManageGoods(myPlayer, goodsMap));
            }
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    private Map<Integer, ArrayList<Integer>> buildGoodsMap(ArrayList<Storage> allStorages) throws RemoteException {
        Map<Integer, ArrayList<Integer>> goodsMap = new HashMap<>();
        for (Storage storage : allStorages) {
            goodsMap.put(storage.getUid(), new ArrayList<>());
            for(Good good : storage.getContents()){
                goodsMap.get(storage.getUid()).add(good.getValue());
            }
        }

        return goodsMap;
    }

    @Override
    public void showOthersTravelInfo(ArrayList<Player> otherPlayers) {
        for (Player player : otherPlayers) {
            System.out.println("[" + player.getNickname() + "]");
            showTravelInfo(player);
        }
    }

    private int selectStorage(ArrayList<Storage> storages) {
        System.out.println(buildStoragesInfo(storages));
        System.out.println("Select the storage you would like to store the good:");
        int choice = 0;
        do {
            if (in.hasNextInt()) {
                choice = in.nextInt();
                in.nextLine();
                if (choice < 0 || choice > storages.size()) {
                    System.out.println("Invalid input, choose between [1 - " + (storages.size() - 1) + "]");
                }
            } else {
                in.nextLine();
                System.out.println("Invalid input, choose between [1 - " + (storages.size() - 1) + "]");
            }
        } while (choice < 0 || choice >= storages.size());

        return choice;
    }

    private String buildStoragesInfo(ArrayList<Storage> storages) {
        StringBuilder storagesInfo = new StringBuilder();
        storagesInfo.append("You have the following storages:\n");
        int storageIndex = 0;
        for (Storage storage : storages) {
            storagesInfo.append(buildSingleStorageInfo(storage, storageIndex));
            storageIndex++;
        }
        return storagesInfo.toString();
    }

    private String buildSingleStorageInfo(Storage storage, int storageIndex) {
        StringBuilder storageInfo = new StringBuilder();
        storageInfo.append("[").append(storageIndex).append("] --> ")
                .append("[").append(storage.getRow()).append(",").append(storage.getCol()).append("] ")
                .append("[").append(storage.getColor().name()).append("]\n")
                .append("Contents: < ");
        for (Good good : storage.getContents()) {
            storageInfo.append(good.getColour()).append(", ");
        }
        storageInfo.append(">\n").append("Available space: ").append(storage.getAvailableSpace()).append("\n\n");
        return storageInfo.toString();
    }

    private void resetTravelPhaseToDo() {
        this.travelPhaseToDo = "playerChoice";
    }

    @Override
    public void showCardEffect() {
        System.out.println(currentCard.getCardResult());
        resetTravelPhaseToDo();
    }

    public void setMyPlayer(Player player) {
        myPlayer = player;
    }

    public void emptyComponentInHand() {
        setComponentInHand(new Empty());
    }

    public void resetResponse() {
        synchronized (responseLock) {
            responseReceived = false;
        }
    }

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

    public Component getComponentInHand() {
        return this.myPlayer.getComponentInHand();
    }

    public Server getServer() {
        return server;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    @Override
    public void moveRocket(int stepToTake, String playerToMove) {

    }

    public void setNickname(String nickname) {
        this.myNickname = nickname;
    }

    public void setConnectionType(int connectionType) {
        this.connectionType = connectionType;
    }

    public void setServerIp(String serverIp) {
        this.serverIp = serverIp;
    }

    public Client getClient() {
        return client;
    }

    @Override
    public void cardAcceptAction(String choice) throws RemoteException {
        System.out.println("The drawn card is: " + currentCard.getName());
        System.out.println("Description: " + currentCard.getDescription());
        System.out.println("Put something to continue...");
        choice = in.nextLine();
        server.manageMessage(client, new AcceptCard(myNickname, "y"));
    }

    public void endGame(){
        System.out.println("The game has ended.");
        System.exit(0);
    }

    @Override
    public void waitingForEnding() throws RemoteException {
        while(gamePhase == 3){

        }
    }
}