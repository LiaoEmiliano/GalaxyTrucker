package it.polimi.ingsw.network.server;

import it.polimi.ingsw.message.*;
import it.polimi.ingsw.Exceptions.FullLobbyException;
import it.polimi.ingsw.network.client.Client;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;

public class ServerImplementation extends ServerMessageVisitor implements Server, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    private final ArrayList<LobbyHandler> lobbies;
    private int portCounter = 8889;
    private String ipSet;
    private volatile boolean isRunning = true;
    private transient volatile ServerSocket mainServerSocket;

    public ServerImplementation() throws RemoteException {
        super();
        this.lobbies = new ArrayList<>();
    }

    public void serverStart(String[] args) throws RemoteException {
        String ipServerRMI = "localhost";
        if (args.length == 2 && args[0].equals("-i")) {
            ipServerRMI = args[1];
        }

        this.ipSet = ipServerRMI;

        Thread RMIThread = new Thread(() -> {
            System.out.println("RMI server starting..");
            try {
                //create a variable to state the name of the server.
                String serverName = "GalaxyTrucker";
                //locate the registry on the port and create a reference.
                System.setProperty("java.rmi.server.hostname", ipSet);
                Registry registry = LocateRegistry.createRegistry(1234);
			/*register the object created in the rmi register
			with a lookup name. */
                registry.rebind(serverName, this);
                System.out.println("RMI server is now running and ready to register clients");

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        RMIThread.start();

        Thread socketThread = new Thread(() -> {
            try {
                mainServerSocket = new ServerSocket(8888);
                while (isRunning && !mainServerSocket.isClosed()) {
                    System.out.println("Waiting for a new socket...");
                    Socket socket = mainServerSocket.accept();
                    System.out.println("New socket accepted");

                    new Thread(() -> {
                        ClientHandler cH = null;
                        //creates a thread for every connected client
                        try {
                            cH = new ClientHandler(this, socket);
                            while (isRunning && !socket.isClosed()) {
                                cH.receive();
                            }
                        } catch (Exception e) {
                            // This exception is expected when a client disconnects from the main server
                            // to connect to a specific lobby/game server (causing SocketException wrapped in RuntimeException or RemoteException).
                            // We can safely ignore it and let the thread terminate.
                            System.out.println("Client disconnected from the main server (expected behavior).");
                        } finally {
                            if (cH != null) {
                                cH.closeConnection();
                            }
                        }
                    }).start();
                }


            } catch (IOException e) {
                if (isRunning) {
                    System.err.println("Main server socket error: " + e.getMessage());
                }
            } finally {
                if (mainServerSocket != null && !mainServerSocket.isClosed()) {
                    try {
                        mainServerSocket.close();
                    } catch (IOException e) {
                        System.err.println("Error closing main server socket: " + e.getMessage());
                    }
                }
            }
        });
        socketThread.setDaemon(true);
        socketThread.start();
    }

    @Override
    public synchronized void manageMessage(Client client, Message message) throws RemoteException {
        message.accept(this, client);
        client.update(message);
    }

    public boolean available(int port) {
        try {
            ServerSocket temp = new ServerSocket(port);
            temp.close();
            return true;
        }
        catch (IOException e) {
            return false;
        }
    }

    @Override
    public void receive(Client client) throws RemoteException {

    }

    public ArrayList<LobbyHandler> getLobbies() {
        return lobbies;
    }

    public int getPortCounter() {
        return portCounter;
    }

    public void incrementPortCounter() {
        this.portCounter++;
    }
    
   public void shutdown() {
        isRunning = false;
        
        if (mainServerSocket != null && !mainServerSocket.isClosed()) {
            try {
                mainServerSocket.close();
            } catch (IOException e) {
                System.err.println("Error closing main server socket during shutdown: " + e.getMessage());
            }
        }
        
        synchronized (lobbies) {
            for (LobbyHandler lobby : new ArrayList<>(lobbies)) {
                lobby.shutdown();
            }
            lobbies.clear();
        }
        
        System.out.println("ServerImplementation shutdown completed");
    }

    /**
     * method called when a client wants to join a lobby
     */
    public void joinLobby(Client client, LobbyHandler joinedLobby, String nickname, JoinLobby message) throws RemoteException {
        int port = joinedLobby.getPort();

        if(client instanceof ClientHandler){
            ((ClientHandler)client).setServer(joinedLobby);
        }

        ServerInfo serverInfo = new ServerInfo();

        serverInfo.setLevel(joinedLobby.getLevel());

        if(!(client instanceof ClientHandler))
            serverInfo.setServer(joinedLobby);
        else
            serverInfo.setServer(new LobbyHandler(this, ipSet));

        serverInfo.setPort(port);

        try {
            joinedLobby.addNickname(nickname);
        } catch (FullLobbyException e) {
            throw new RuntimeException(e);
        }

        joinedLobby.setUi(message.getUiType());

        if(!(client instanceof ClientHandler))
            joinedLobby.setClient(client);

        serverInfo.setMessage("Return server to join");

        if(joinedLobby.getNicknames().size() == joinedLobby.getNumPlayers()){
            lobbies.remove(message.getNumLobby());
        }

        client.update(serverInfo);
    }

    @Override
    public void visit(ServerInfo message, Client client) throws RemoteException {
        System.out.println("Lobbies' number: " + this.lobbies.size());
        for (int i = 0; i < this.lobbies.size(); i++) {
            System.out.println("[" + i + "] " + this.lobbies.get(i).getGameName() + " Number of players: " + this.lobbies.get(i).getNicknames().size() + "/" + this.lobbies.get(i).getNumPlayers());
            message.getListLobbies().add("[" + i + "] " + this.lobbies.get(i).getGameName()
                    + " Number of players: " + this.lobbies.get(i).getNicknames().size() + "/"
                    + this.lobbies.get(i).getNumPlayers());
        }
    }

    @Override
    public void visit(CreateLobby message, Client client) throws RemoteException {
        int numPlayers = message.getNumPlayers();
        System.out.println("Creating new lobby for " + numPlayers);

        LobbyHandler createdLobby;
        try {
            createdLobby = new LobbyHandler(numPlayers, this.portCounter, this, message.getLevel(), ipSet);
            createdLobby.setUi(message.getUiType());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        ArrayList<LobbyHandler> lobbies = this.lobbies;

        lobbies.add(createdLobby);
        System.out.println("lobbies:");

        for (LobbyHandler lobbyHandler : lobbies) System.out.println(lobbyHandler);

        if (client instanceof ClientHandler) {
            ((ClientHandler) client).setServer(createdLobby);
        }

        ServerInfo newServer = new ServerInfo();
        newServer.setLevel(message.getLevel());

        if (!(client instanceof ClientHandler))
            newServer.setServer(createdLobby);
        else
            newServer.setServer(new LobbyHandler(this, ipSet));

        newServer.setPort(this.portCounter);

        if (!(client instanceof ClientHandler))
            createdLobby.setClient(client);

        newServer.setMessage("Created new server");

        try {
            createdLobby.addNickname(message.getNickname());
        } catch (FullLobbyException e) {
            throw new RuntimeException(e);
        }

        incrementPortCounter();
        while (!available(this.portCounter)) {
            incrementPortCounter();
        }

        client.update(newServer); //server info
    }

    @Override
    public void visit(JoinLobby message, Client client) throws RemoteException {
        int numLobby = message.getNumLobby();
        LobbyHandler joinedLobby = lobbies.get(numLobby);
        System.out.println(numLobby);
        int port = joinedLobby.getPort();
        String nickname = message.getNickname();
        ArrayList<String> nicknames;
        ArrayList<String> oldNicknames;
        nicknames = joinedLobby.getNicknames();

        if(joinedLobby.getNicknames().size() < joinedLobby.getNumPlayers()){
            message.setValidLobby(true);
        }else{
            Message fullLobby = new FullLobby();
            client.update(fullLobby);
        }

//        oldNicknames = joinedLobby.getOldNicknames();

//        if(!oldNicknames.isEmpty()){
//            if(!nicknames.contains(nickname) && oldNicknames.contains(nickname)){
//                joinLobby(client, joinedLobby,nickname,message);
//            }
//            else{
//                Message nicknameused = null;
//                if(nicknames.contains(nickname)){
//                    nicknameused = new NicknameUsed("Nickname already used in the lobby please choose another one:");
//                }
//                if(!oldNicknames.contains(nickname)){
//                    nicknameused = new NicknameUsed("Nickname didn't exist in the previous lobby please choose another one:");
//                }
//                client.update(nicknameused);
//            }
//        }else{
//
//
//        }

        if (nicknames.contains(nickname)) {
            Message nicknameUsed = new NicknameUsed();
            client.update(nicknameUsed);
        } else {
            message.setValidNickname(true);
            this.joinLobby(client, joinedLobby, nickname, message);
        }
    }

}
