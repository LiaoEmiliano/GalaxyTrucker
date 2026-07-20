package it.polimi.ingsw.network.server;

import it.polimi.ingsw.Exceptions.FullLobbyException;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.message.*;
import it.polimi.ingsw.model.*;
import it.polimi.ingsw.model.adventurecards.AdventureCard;
import it.polimi.ingsw.controller.adventureCardsControllers.CardHandler;
import it.polimi.ingsw.model.components.Cabin;
import it.polimi.ingsw.model.components.Component;
import it.polimi.ingsw.model.components.Empty;
import it.polimi.ingsw.model.components.Storage;
import it.polimi.ingsw.enums.AlienType;
import it.polimi.ingsw.enums.GamePhaseEnded;
import it.polimi.ingsw.enums.GoodColour;
import it.polimi.ingsw.enums.RequestState;
import it.polimi.ingsw.network.client.Client;
import it.polimi.ingsw.view.tui.TUI;

import java.io.IOException;
import java.io.Serial;
import java.io.Serializable;
import java.net.ServerSocket;
import java.net.Socket;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;


public class LobbyHandler extends ServerMessageVisitor implements Server {

    @Serial
    private static final long serialVersionUID = 1L;
    private int numPlayers;
    private GameController controller;
    private int port;
    private ArrayList<String> uis;
    private Server server;
    private ArrayList<Client> clients;
    private ArrayList<String> nicknames;
    private String GameName = "";
    private Map<String, Boolean> endPhase = new HashMap<>();
    private final StringBuffer phaseLock = new StringBuffer();
    private AdventureCard currentCard = null;
    private Map<String, Client> clientMap = new HashMap<>();
    private CardHandler cardHandler;
    private boolean cardInProcess = false;
    private int level;
    private ArrayList<Client> notInFlightClients = new ArrayList<>();
    private int checkingShipboard;
    private volatile boolean isRunning = true;
    private transient volatile ServerSocket serverSocket;

    public LobbyHandler(int numPlayers, int port, Server server, int level, String ipSet) throws RemoteException {
        this.numPlayers = numPlayers;
        this.port = port;
        this.server = server;
        this.level = level;
        this.nicknames = new ArrayList<>();
        this.clients = new ArrayList<>();
        this.uis = new ArrayList<>();

        System.setProperty("java.rmi.server.hostname", ipSet);
        UnicastRemoteObject.unexportObject(this, true);
        UnicastRemoteObject.exportObject(this, 0);

        Thread socketThread = new Thread(() -> {
            try {
                serverSocket = new ServerSocket(port);
                while (isRunning && !serverSocket.isClosed()) {
                    System.out.println("MainServer Waiting for a new socket on port " + port + " ...");
                    Socket socket = serverSocket.accept();

                    System.out.println("MainServer : New socket accepted");

                    new Thread(() -> {
                        ClientHandler cH = null;
                        //creates a thread for every connected client
                        try {
                            cH = new ClientHandler(this, socket);
                            synchronized (clients) {
                                clients.add(cH);
                            }
                            while (isRunning && !socket.isClosed()) {
                                cH.receive();
                            }
                        } catch (Exception e) {
                            // This exception is expected when a client disconnects prematurely,
                            // especially during testing or network issues.
                            e.printStackTrace();
                            System.out.println("Client disconnected from lobby: " + e.getMessage());
                        } finally {
                            if (cH != null) {
                                cH.closeConnection();
                                synchronized (clients) {
                                    clients.remove(cH);
                                }
                                cleanupDisconnectedClient(cH);
                            }
                        }
                    }).start();

                }

            } catch (IOException e) {
                if (isRunning) {
                    System.err.println("Socket error in LobbyHandler: " + e.getMessage());
                }
            } finally {
                if (serverSocket != null && !serverSocket.isClosed()) {
                    try {
                        serverSocket.close();
                    } catch (IOException e) {
                        System.err.println("Error closing server socket: " + e.getMessage());
                    }
                }
            }
        });
        socketThread.setDaemon(true);
        socketThread.start();
    }

    public LobbyHandler(Server server, String ipSet) throws RemoteException {
        this.server = server;

        System.setProperty("java.rmi.server.hostname", ipSet);
        UnicastRemoteObject.unexportObject(this, true);
        UnicastRemoteObject.exportObject(this, 0);
    }

    public void setClient(Client client) {
        clients.add(client);
//        Thread t = new Thread(() -> {
//            System.out.println("Started RMI listening thread for "+client);
//            while (true){
//                try {
//                    client.receive();
//                } catch (RemoteException e){
//                    System.out.println("Could not establish connection with "+client);
//                    clients.remove(client);
//                    Message messageDisconnect = new Disconnect();
//                    if(saveOccurred){ //checks that the game phase is not FirstPhase or EndGame
//                        ((ServerImplementation)originalServer).reloadSavedLobbies(getGameName());
//                    }
//                    for (Client cl : clients) {
//                        try {
//                            cl.update(messageDisconnect);
//                        } catch (RemoteException ignored) {}
//                    }
//                    break;
//                }
//            }
//        });
//        t.start();
    }

    @Override
    public synchronized void manageMessage(Client client, Message message) throws RemoteException {
        try {
            message.accept(this, client);
            client.update(message);
            System.out.println("MainServer : New message accepted [" + message.getClass().getName() + "]");
        } catch (RemoteException e) {
            System.err.println("Error processing message: " + e.getMessage());
            throw e;
        }
    }


    @Override
    public void receive(Client client) throws RemoteException {

    }

    public void updateMessage(Client client, Message m) throws RemoteException {
        client.update(m);
    }

    public int getNumPlayers() {
        return numPlayers;
    }

    public void setNumPlayers(int numPlayers) {
        this.numPlayers = numPlayers;
    }

    public synchronized GameController getController() {
        return this.controller;
    }

    public void setController(GameController controller) {
        this.controller = controller;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public Server getServer() {
        return server;
    }

    public void setServer(Server server) {
        this.server = server;
    }

    public void setUi(String uiType) {
        this.uis.add(uiType);
    }

    public ArrayList<Client> getClients() {
        return clients;
    }

    public void setClients(ArrayList<Client> clients) {
        this.clients = clients;
    }

    public ArrayList<String> getNicknames() {
        return nicknames;
    }

    public void setNicknames(ArrayList<String> nicknames) {
        this.nicknames = nicknames;
    }

    public String getGameName() {
        return GameName;
    }

    public void setUis(ArrayList<String> uis) {
        this.uis = uis;
    }

    public void addNickname(String nickname) throws FullLobbyException {
        if (nicknames.size() == this.numPlayers) throw new FullLobbyException();
        this.nicknames.add(nickname);
    }

    public void startGameSession() {
        Thread t;
        t = new Thread(this::startGame);
        t.start();
    }

    public void startGame() {
        this.controller = new GameController(nicknames, this.level);
        System.out.println("Starting the GAME");

        this.controller.initializeGame();


        resetEndPhase();

        putNicknamesInMap();

        System.out.println("Game initialized");
        //For saving game data
//        GameName = "";
//        for (String s : nicknames) {
//            GameName = GameName + s + "-";
//        }
//
//        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm-ss");
//        LocalDateTime now = LocalDateTime.now();
//        GameName = GameName + dtf.format(now);

        for (int i = 0; i < this.numPlayers; i++) {
            int finalI = i;
            Thread constructionPhase = new Thread(() -> {
                try {
                    ConstructionPhaseStarted constructionPhaseStarted = new ConstructionPhaseStarted(nicknames.get(finalI), controller.getMaxHourglassSteps());
                    manageMessage(clients.get(finalI), constructionPhaseStarted);
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
            });
            constructionPhase.start();
        }

        controller.flipHourglass();

        resetEndPhase();
        waitEndPhase();

        controller.setInitialPositions();

        //TODO
//        for (int i = 0; i < clients.size(); i++) {
//            try {
//                clients.get(i).update(new UpdateMyPlayer(controller.getPlayers().get(i)));
//            } catch (RemoteException e) {
//                throw new RuntimeException(e);
//            }
//        }


        for (int i = 0; i < this.numPlayers; i++) {
            int finalI = i;

            ArrayList<Player> players = controller.getPlayers();
            Thread checkPhase = new Thread(() -> {
                CheckShipboardPhase checkShipboardPhase = new CheckShipboardPhase(RequestState.REQUESTED, players.get(finalI).getNickname());
                try {
                    manageMessage(clients.get(finalI), checkShipboardPhase);
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
            });
            checkPhase.start();
        }

        resetEndPhase();
        waitEndPhase();

        /*TravelPhase*/
        TravelPhase travelPhaseMessage = new TravelPhase();
        // Create a copy to avoid ConcurrentModificationException during serialization
        travelPhaseMessage.setPlayers(new ArrayList<>(this.controller.getPlayers()));

        for (Client c : clients) {
            Thread travelPhase = new Thread(() -> {
                try {
                    c.update(travelPhaseMessage);
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }

            });
            travelPhase.start();
            try {
                travelPhase.join();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

    }


    public void putNicknamesInMap() {
        for (int i = 0; i < nicknames.size(); i++) {
            clientMap.put(nicknames.get(i), clients.get(i));
        }
    }

    public void resetEndPhase() {
        endPhase.clear();
        for (String s : nicknames) {
            endPhase.put(s, false);
        }
    }

    public void waitEndPhase() {
        synchronized (phaseLock) {
            while (endPhase.containsValue(false)) {
                try {
                    phaseLock.wait();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    public synchronized void notifyEndPhase(String nickname) {
        synchronized (phaseLock) {
            endPhase.replace(nickname, true);
            phaseLock.notifyAll();
        }
    }

    public int getLevel() {
        return this.level;
    }

    public void shutdown() {
        isRunning = false;

        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException e) {
                System.err.println("Error closing server socket during shutdown: " + e.getMessage());
            }
        }


        synchronized (clients) {
            for (Client client : new ArrayList<>(clients)) {
                if (client instanceof ClientHandler) {
                    ((ClientHandler) client).closeConnection();
                }
            }
            clients.clear();
        }


        synchronized (nicknames) {
            nicknames.clear();
        }
        endPhase.clear();
        clientMap.clear();

        System.out.println("LobbyHandler shutdown completed for port " + port);
    }

    /**
     * Clean up references to a disconnected client
     */
    private void cleanupDisconnectedClient(ClientHandler clientHandler) {
        // Find and remove the client from clientMap
        String nicknameToRemove = null;
        for (Map.Entry<String, Client> entry : clientMap.entrySet()) {
            if (entry.getValue() == clientHandler) {
                nicknameToRemove = entry.getKey();
                break;
            }
        }

        if (nicknameToRemove != null) {
            clientMap.remove(nicknameToRemove);
            System.out.println("Cleaned up clientMap for disconnected player: " + nicknameToRemove);
        }
    }

    @Override
    public void visit(ConstructionPhaseStarted m, Client client) throws RemoteException {
        this.controller.setGamePhase(0);
        Player player = this.controller.getPlayerByNickname(m.getPlayerName());
        m.setPlayer(player);
    }

    @Override
    public void visit(NewPlayer m, Client client) throws RemoteException {
        System.out.println("clients: ");
        for (Client c : this.clients) System.out.println(c);

        System.out.println("nicknames: ");
        for (String c : this.nicknames) System.out.println(c);

        for (Client cl : this.clients) {
//            if (oldNicknames.isEmpty()) {
//                value.update(new LobbyInfo(nicknames, numPlayers, 0));
//            } else {
//
//            }
//            ArrayList<Integer> cardsPlaced = new ArrayList<>();
//            for (String n : nicknames) {
//                cardsPlaced.add(controller.getCountRound(n));
//            }
//            int count = Collections.min(cardsPlaced) - 1;
            cl.update(new LobbyInfo(nicknames, numPlayers, this.clients.size()));
        }

        if (this.clients.size() == numPlayers) {
            startGameSession();
//            if (oldNicknames.isEmpty()) {
//
//            } else {
//                t = new Thread(this::loadOldGame);
//            }
        }
    }

    @Override
    public void visit(CheckShipboardPhase m, Client client) throws RemoteException {
        switch (m.getSelected()) {
            case REQUESTED -> m.setGroups(controller.getConnectedGroupsByNickname(m.getNickname()));
            case SELECTED -> {
                controller.pasteShipboardByGroup(m.getNickname(), m.getGroupSelected());
                m.setUpdatedPlayer(controller.getPlayerByNickname(m.getNickname()));
                manageMessage(client, new ShipboardInfo(m.getNickname()));
                if(cardHandler != null) {
                    cardHandler.checkMembers(m.getUpdatedPlayer());
                }
            }
        }
    }

    public void visit(PrepareToTravel m, Client client) throws RemoteException {
        switch (m.getRequestState()) {
            case REQUESTED -> {
                Player player = controller.getPlayerByNickname(m.getMyNickname());
                Shipboard shipboard = player.getShipboard();
                shipboard.checkAlienPermits();
                ArrayList<Cabin> cabins = shipboard.getCabins();

                for (Cabin c : cabins) {
                    Boolean[] alienPermits = c.getAlienPermits();
                    if (alienPermits[0]) {
                        m.addCoordinates(AlienType.Power, new int[]{c.getRow(), c.getCol()});
                    }
                    if (alienPermits[1]) {
                        m.addCoordinates(AlienType.Speed, new int[]{c.getRow(), c.getCol()});
                    }
                }
            }

            case SELECTED -> {
                Map<AlienType, int[]> selectedCabins = m.getSelectedCabins();
                Player player = controller.getPlayerByNickname(m.getMyNickname());
                Shipboard shipboard = player.getShipboard();

                ArrayList<Cabin> cabins = shipboard.getCabins();

                int rowPower = selectedCabins.get(AlienType.Power)[0];
                int colPower = selectedCabins.get(AlienType.Power)[1];
                int rowSpeed = selectedCabins.get(AlienType.Speed)[0];
                int colSpeed = selectedCabins.get(AlienType.Speed)[1];

                for (Cabin c : cabins) {
                    if (c.getRow() == rowPower && c.getCol() == colPower) {
                        c.setAlienPresence(AlienType.Power);
                    } else if (c.getRow() == rowSpeed && c.getCol() == colSpeed) {
                        c.setAlienPresence(AlienType.Speed);
                    }
                }

                player.prepareToTravel();
                m.setUpdatedPlayer(player);
            }
        }
    }

    @Override
    public void visit(DeckInfo m, Client client) throws RemoteException {
        m.setVisibleDecks(this.controller.getVisibleDecks());
    }

    @Override
    public void visit(DrawComponent m, Client client) throws RemoteException {
        Component componentDrawn = this.controller.drawComponent();
        m.setComponentDrawn(componentDrawn);
        componentDrawn.setLaunched(false);
        componentDrawn.setRemovable(true);
        String msgForOthers = "The player [" + m.getMyNickname() + "] has drawn the component [" + componentDrawn.getName() + "]";
        Player player = controller.getPlayerByNickname(m.getMyNickname());
        player.getPreviousComponent().setRemovable(false);
        player.setComponentInHand(componentDrawn);
        m.setPlayer(player);
        manageMessage(client, new MsgForOthers(msgForOthers, m.getMyNickname()));
    }

    @Override
    public void visit(MsgForOthers m, Client client) throws RemoteException {
        // Create a copy to avoid concurrent modification during iteration
        ArrayList<Player> players = new ArrayList<>(this.controller.getPlayers());
        for (int i = 0; i < players.size(); i++) {
            if (!players.get(i).getNickname().equals(m.getMyNickname())) {
                if (i < clients.size()) { // Additional safety check
                    clients.get(i).update(m);
                }
            }
        }
    }

    @Override
    public void visit(LobbyInfo m, Client client) throws RemoteException {

    }

    @Override
    public void visit(PlayerFirstRequest m, Client client) throws RemoteException {

    }

    @Override
    public void visit(RevealedComponentsInfo m, Client client) throws RemoteException {
        m.setComponentSet(this.controller.getComponentSet());
    }

    @Override
    public void visit(GetRevealedComponent m, Client client) throws RemoteException {
        ComponentSet gameSet = this.controller.getComponentSet();

        Component componentToGet = gameSet.findRevealedComponent(m.getUidToGet());

        if (componentToGet.isEmpty()) {
            m.setMessage("This component is not available anymore!");
        } else {
            String brodcastMessage = "The following component has been picked by [" + m.getMyNickname() + "]\n";
            brodcastMessage += "[uid:" + componentToGet.getUid() + "]\n";
            TUI tui = new TUI();
            brodcastMessage += tui.buildComponentInfo(componentToGet);
            server.manageMessage(client, new MsgForOthers(brodcastMessage, m.getMyNickname()));
            m.setMessage("You got the component!");
            Player player = controller.getPlayerByNickname(m.getMyNickname());
            componentToGet.setLaunched(false);
            componentToGet.setReserved(false);
            componentToGet.setRemovable(true);
            player.setComponentInHand(componentToGet);
            for (Client c : clients) {
                c.update(new UpdateComponentPool(this.controller.getComponentSet()));
            }
        }
        m.setMyPlayer(controller.getPlayerByNickname(m.getMyNickname()));
    }

    @Override
    public void visit(ReturnComponent m, Client client) throws RemoteException {
        Player player = controller.getPlayerByNickname(m.getPlayer().getNickname());
        Component componentToReturn = player.getComponentInHand();
        boolean returned = false;

        if(!componentToReturn.isEmpty()){
            componentToReturn.setLaunched(true);
            componentToReturn.setReserved(false);
            componentToReturn.setRemovable(false);
            returned = this.controller.returnComponent(componentToReturn);
            m.setReturned(returned);
        }
        if (returned) {
            m.setPlayer(player);
            manageMessage(client, new MsgForOthers(m.getBroadcastMessage(), player.getNickname()));
            for (Client c : clients) {
                c.update(new UpdateComponentPool(this.controller.getComponentSet()));
            }
            player.emptyComponentInHand();
        }
    }

    @Override
    public void visit(ShipboardInfo m, Client client) throws RemoteException {
        // Create a copy to avoid ConcurrentModificationException during serialization
        ArrayList<Player> players = new ArrayList<>(this.controller.getPlayers());
        m.setPlayers(players);

        for (Player p : players) {
            if (p.getNickname().equals(m.getMyNickname())) {
                m.setCurrentPlayer(p);
            } else
                m.addOtherPlayers(p);
        }
    }

    @Override
    public void visit(UpdateMyPlayer m, Client client) throws RemoteException {
        Player player = controller.getPlayerByNickname(m.getPlayer().getNickname());
        switch (m.getAction()) {
            case Default->{
                player = m.getPlayer();
            }
            case Launch -> {
                if (player.launchComponent(player.getComponentInHand(), m.getRow(), m.getCol())) {
                    player.emptyComponentInHand();
                    m.setResult("Component launched!");
                } else {
                    m.setResult("Component not launched!");
                }
            }
            case TakeByFirstReserve, TakeBySecondReserve -> {
                if(player.launchComponent(player.getReservedComponent(m.getAction().choice), m.getRow(), m.getCol())) {
                    player.emptyReservedComponent(m.getAction().choice);
                    m.setResult("Component " + m.getAction().name() +" launched!");
                }else{
                    m.setResult("It's not possible to launch this component here!");
                }
            }

            case Reserve -> {
                if(player.reserveComponent(player.getComponentInHand())){
                    player.emptyComponentInHand();
                    m.setResult("Reserved the component successfully!");
                }else{
                    m.setResult("Not reserved the component successfully!");
                }
            }

            case Cancel -> {
                Component prevComp = player.getPreviousComponent();
                if (prevComp != null && prevComp.isRemovable()) {
                    prevComp.setLaunched(false);
                    if(prevComp.isReserved()) {
                        player.reserveComponent(prevComp);
                        m.setResult("Component returned to reserved!");
                    }else{
                        player.setComponentInHand(prevComp);
                        m.setResult("Component returned to hand!");
                    }
                    player.emptyPreviousComponent();
                }else{
                    m.setResult("Not cancelled!");
                }
            }

            case Rotate -> {
                if(m.getRow() == -1){
                    player.getComponentInHand().rotate(m.getCol());
                    m.setResult("Component rotated!");
                }else{
                    player.getShipboard().getReservedComponents()[m.getRow()].rotate(m.getCol());
                    m.setResult("Component not rotated!");
                }
            }
        }
        m.setPlayer(player);
    }

    @Override
    public void visit(DrawnCard drawnCard, Client client) throws RemoteException {
    }

    @Override
    public void visit(CardResult cardEffect, Client client) throws RemoteException {
        //cardEffect.setCardHandler(cardHandler);
    }

    @Override
    public void visit(UpdateComponentPool updateComponentPool, Client client) throws RemoteException {

    }

    @Override
    public void visit(TravelPhase m, Client client) throws RemoteException {
        int nextGamePhase = 2;
        this.controller.setGamePhase(nextGamePhase);
        // Create a copy to avoid ConcurrentModificationException during serialization
        m.setPlayers(new ArrayList<>(this.controller.getPlayers()));
    }

    @Override
    public synchronized void visit(EndPhase m, Client client) throws RemoteException {
        notifyEndPhase(m.getNickname());
        if (m.getGamePhaseEnded() == GamePhaseEnded.ConstructionPhaseEnded) {
            // Working directly with the original list since we're synchronized and modifying it
            ArrayList<Player> players = this.controller.getPlayers();
            for (int i = 0; i < players.size(); i++) {
                Player p = players.get(i);
                if (i < clients.size()) { // Safety check
                    Client c = clients.get(i);
                    if (p.getNickname().equals(m.getNickname())) {
                        players.remove(i);
                        players.addLast(p);

                        clients.remove(i);
                        clients.addLast(c);
                        break;
                    }
                }
            }
        }
        manageMessage(client, new MsgForOthers(m.getMsgForOthers(), m.getNickname()));
    }

    @Override
    public void visit(NicknameUsed m, Client client) throws RemoteException {

    }

    @Override
    public void visit(PlayerFirstAnswer m, Client client) throws RemoteException {
        managePlayerAnswer(m.getPlayer(), m.getAnswer());
    }

    @Override
    public void visit(DrawCard m, Client client) throws RemoteException {
        Player p = controller.getPlayerByNickname(m.getNickname());
        if (controller.getPlayers().indexOf(p) != 0) {
            client.update(new CannotDraw("You are not the leader"));
        } else if (cardInProcess) {
            client.update(new CannotDraw("An other card is in process"));
        } else {
            cardInProcess = true;
            this.currentCard = controller.drawCard();
            if(currentCard == null){
                String msgToOthers = "Cards finished!";
                for(Client c: clients){
                    c.update(new MsgForOthers(msgToOthers, ""));
                }

                endTurn();
                updateActionSequence();
            }else{
                CardToOthers othersMessage = new CardToOthers(currentCard, m.getNickname());
                manageMessage(client, othersMessage);
                DrawnCard message = new DrawnCard(currentCard);
                client.update(message);
            }
        }
    }

    public void visit(AcceptCard m, Client client) throws RemoteException {
        if (m.getChoice().equalsIgnoreCase("Y")) {
            cardHandler = currentCard.getHandler();
            cardHandler.setController(controller);
            // Create a copy to avoid concurrent modification
            cardHandler.handleCard(clients, new ArrayList<>(controller.getPlayers()));

            Thread waitEndProcessThread = new Thread(() -> {
                while (!cardHandler.isEndProcess()) {
                    try {
                        TimeUnit.SECONDS.sleep(3);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
                endTurn();
                updateActionSequence();
            });

            waitEndProcessThread.setDaemon(true);
            waitEndProcessThread.setName("WaitEndProcessThread");
            waitEndProcessThread.start();
        } else {
            cardInProcess = false;
        }
    }

    private void endTurn() {
        controller.setPlayers(cardHandler.getPlayers());
        if (controller.isDeckEmpty()) {
            try {
                endGame();
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
            return;
        }
        for(Player p: controller.getPlayers()){
            if(cardHandler != null){
                cardHandler.checkMembers(p);
            }
        }

        // Create a copy of players list to avoid ConcurrentModificationException during serialization
        ArrayList<Player> playersCopy = new ArrayList<>(controller.getPlayers());

        checkingShipboard = controller.getPlayers().size();

        for (int i = 0; i < clients.size(); i++) {
            int finalI = i;
            Thread checkThread = new Thread(() -> {
                checkPlayerShipboard(clients.get(finalI), controller.getPlayers().get(finalI));

                while(checkingShipboard != 0){}

                try {
                    clients.get(finalI).update(new EndCard(currentCard, playersCopy));
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
            });
            checkThread.setDaemon(true);
            checkThread.setName("CheckShipboardThread");
            checkThread.start();
        }

        try {
            updateInFlightPlayers();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    private void updateActionSequence() {
        controller.updateActionSequence();
        clients.clear();
        for (Player p : controller.getPlayers()) {
            Client client = clientMap.get(p.getNickname());
            if (client != null) {
                clients.add(client);
            } else {
                System.err.println("Client not found for player: " + p.getNickname());
            }
        }
        cardInProcess = false;
    }

    private void checkPlayerShipboard(Client client, Player player) {
        if (player.getConnectedGroups().size() > 1) {
            try {
                CheckShipboardPhase m = new CheckShipboardPhase(RequestState.REQUESTED, player.getNickname());
                m.setGroups(player.getConnectedGroups());
                client.update(m);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        }else{
            checkingShipboard--;
        }
    }

    private void managePlayerAnswer(Player player, int answer) throws RemoteException {
        cardHandler.managePlayerAnswer(player, answer);
    }

    @Override
    public void visit(EndCard endCard, Client client) throws RemoteException {
    }

    @Override
    public void visit(requiredAllComponent m, Client client) throws RemoteException {
        m.setComponentSet(this.controller.getComponentSet());
    }

    /**
     * @param cardToOthers
     * @throws RemoteException
     */
    @Override
    public void visit(CardToOthers cardToOthers, Client client) throws RemoteException {
        // Create a copy to avoid concurrent modification during iteration
        ArrayList<Player> players = new ArrayList<>(this.controller.getPlayers());
        for (int i = 0; i < players.size(); i++) {
            if (!players.get(i).getNickname().equals(cardToOthers.getNickname())) {
                if (i < clients.size()) { // Additional safety check
                    clients.get(i).update(cardToOthers);
                }
            }
        }
    }

    @Override
    public void visit(GetReservedComponent m, Client client) throws RemoteException {
        Player player = controller.getPlayerByNickname(m.getNickname());
        player.setComponentInHand(player.getReservedComponent(m.getIndex()));
        player.getShipboard().getReservedComponents()[m.getIndex()] = new Empty();
        m.setPlayer(player);
    }

    @Override
    public void visit(PlayerOptionAnswer playerOptionAnswer, Client client) throws RemoteException {
        cardHandler.managePlayerChoice(playerOptionAnswer.getPlayer(), playerOptionAnswer.getChoice());
    }

    @Override
    public void visit(RevertHourglass m, Client client) throws RemoteException {
        if (controller.isHourglassReady()) {
            if (controller.checkFlipPermission(m.isConstructionFinished())) {
                m.setMessage("You have reverted the hourglass!");
                String msgForOthers = "The hourglass has been reverted by: [" + m.getMyNickname() + "]!";
                manageMessage(client, new MsgForOthers(msgForOthers, m.getMyNickname()));
                m.setFlipped(true);
                controller.flipHourglass();
                if (controller.getHourglassStep() == controller.getMaxHourglassSteps()) {
                    msgForOthers = "The hourglass has completed all steps, the construction phase has been ended";
                    for (int i = 0; i < clients.size(); i++) {
                        manageMessage(clients.get(i), new EndPhase(nicknames.get(i)));
                    }
                    manageMessage(client, new MsgForOthers(msgForOthers, ""));
                } else {
                    for (int i = 0; i < clients.size(); i++) {
                        if (!nicknames.get(i).equals(m.getMyNickname())) {
                            clients.get(i).update(m);
                        }
                    }
                }
            } else {
                m.setMessage("The hourglass is in the final step, you have to complete your construction phase first!");
            }
        } else {
            m.setMessage("You still have to wait!");
        }
    }

    private void updateInFlightPlayers() throws RemoteException {
        for (int j = controller.getPlayers().size() - 1; j >= 0; j--) {
            Player player = controller.getPlayers().get(j);
            if (!player.isInTravel()) {
                controller.addNotInFlightPlayer(controller.getPlayers().get(j));
                notInFlightClients.add(clients.get(j));
                clients.get(j).update(new LeaveFlight(player.getNickname()));
                continue;
            }
            if(player.getShipboard().isEmpty()){
                player.setInTravel(false);
                player.setFlightCompleted(false);
                controller.addNotInFlightPlayer(player);
                notInFlightClients.add(clients.get(j));
                clients.get(j).update(new CardProcessInfo("You have lost all components on your ship!"));
                clients.get(j).update(new LeaveFlight(player.getNickname()));
                continue;
            }
            int posPlayer = player.getLaps() * Game.BOARD_SIZE + player.getPosition();
            int posLeader = controller.getPlayers().getFirst().getLaps() * Game.BOARD_SIZE + controller.getPlayers().getFirst().getPosition();
            if (Math.abs(posLeader - posPlayer) >= Game.BOARD_SIZE) {
                player.setFlightCompleted(false);
                player.setInTravel(false);
                clients.get(j).update(new CardProcessInfo("You have been lapped by the leader!"));
                controller.addNotInFlightPlayer(controller.getPlayers().get(j));
                notInFlightClients.add(clients.get(j));
                clients.get(j).update(new LeaveFlight(player.getNickname()));
            }
        }
        clients.removeAll(notInFlightClients);
        controller.getPlayers().removeAll(controller.getNotInFlightPlayers());
        if (controller.getPlayers().isEmpty()) {
            endGame();
        }
    }

    private void endGame() throws RemoteException {
        if (!controller.getPlayers().isEmpty()) {
            controller.getNotInFlightPlayers().addAll(controller.getPlayers());
            controller.getPlayers().clear();
            notInFlightClients.addAll(clients);
            clients.clear();
        }
        controller.calculatePlayerScore();
        controller.getNotInFlightPlayers().sort(Comparator.comparingInt(Player::getCosmicCredits).reversed());
        String scoreBoard = buildScoreBoard();
        ScoreBoard m = new ScoreBoard(scoreBoard);
        for (Client client : notInFlightClients) {
            client.update(m);
        }
    }

    private String buildScoreBoard() {
        String out = "========= SCOREBOARD =========\n";
        for (Player player : controller.getNotInFlightPlayers()) {
            out += "\t" + player.getNickname() + " cosmic credits: " + player.getCosmicCredits() + "\n";
        }
        return out;
    }

    @Override
    public void visit(ActionOrder m, Client client) throws RemoteException {
        m.setPlayers(m.getPlayers());
    }

    @Override
    public void visit(UpdateCurrentPlayer m, Client client) throws RemoteException {
    }

    @Override
    public void visit(UpdatePosition m, Client client) throws RemoteException {
    }

    @Override
    public void visit(ManageGoods m, Client client) throws RemoteException {
        if (m.getRequestState() == RequestState.SELECTED) {
            Player player = controller.getPlayerByNickname(m.getPlayer().getNickname());
            if (player == null) {
                System.err.println("Player not found: " + m.getPlayer().getNickname());
                return;
            }

            ArrayList<Storage> storages = player.getShipboard().getAllStorages();
            for (int uid : m.getGoodsMap().keySet()) {
                ArrayList<Integer> goodsColorList = m.getGoodsMap().get(uid);
                if (goodsColorList == null) {
                    System.err.println("Null goods list for storage UID: " + uid);
                    continue;
                }
                for (Storage storage : storages) {
                    if (storage.getUid() == uid) {
                        ArrayList<Good> goods = buildGoods(goodsColorList);
                        storage.removeAllGoods();
                        storage.setContents(goods);
                        break;
                    }
                }
            }
            cardHandler.setEndProcess(true);
        }
    }

    private ArrayList<Good> buildGoods(ArrayList<Integer> goodsColor) {
        ArrayList<Good> goods = new ArrayList<>();
        for (int i : goodsColor) {
            goods.add(new Good(GoodColour.fromValue(i)));
        }
        return goods;
    }

    @Override
    public void visit(ManageCabins m, Client client) throws RemoteException {
        if (m.getRequestState() == RequestState.SELECTED) {
            Player player = controller.getPlayerByNickname(m.getNickname());
            ArrayList<Cabin> cabins = player.getShipboard().getCabins();
            for (Integer choice : m.getChoiceMap().keySet()) {
                if (choice == null || choice < 0 || choice >= cabins.size()) {
                    System.err.println("Invalid cabin choice: " + choice);
                    continue;
                }
                Cabin c = cabins.get(choice);
                if (c.isAlienPresent()) {
                    c.setAlienPresence(AlienType.None);
                } else {
                    Integer astronautsToRemove = m.getChoiceMap().get(choice);
                    if (astronautsToRemove == null) {
                        System.err.println("Null value in choiceMap for cabin " + choice);
                        astronautsToRemove = 0;
                    }
                    int newAstronautCount = c.getNumAstronauts() - astronautsToRemove;
                    c.setAstronauts(Math.max(0, newAstronautCount)); // Ensure non-negative
                }
            }
            cardHandler.checkMembers(player);
            cardHandler.setEndProcess(true);
        }
    }

    @Override
    public void visit(LeaveFlight leaveFlight, Client client) throws RemoteException {
        ArrayList<Player> players = new ArrayList<>(controller.getPlayers());
        int i = -1;

        for(Player p: players){
            if(p.getNickname().equals(leaveFlight.getNickname())){
                i = players.indexOf(p);
            }
        }
        if(i == -1){
            return;
        }

        Player p = controller.getPlayers().get(i);
        p.setInTravel(false);
        p.setFlightCompleted(false);

        controller.addNotInFlightPlayer(controller.getPlayers().get(i));
        notInFlightClients.add(clients.get(i));

        clients.removeAll(notInFlightClients);
        controller.getPlayers().removeAll(controller.getNotInFlightPlayers());

        if (controller.getPlayers().isEmpty()) {
            endGame();
            return;
        }
        MsgForOthers msg = new MsgForOthers("The player [" + p.getNickname() + "] left the flight!", p.getNickname());
        manageMessage(client, msg);
    }
}