package it.polimi.ingsw.network.client;

import it.polimi.ingsw.message.*;
import it.polimi.ingsw.enums.RequestState;
import it.polimi.ingsw.view.UI;
import it.polimi.ingsw.view.gui.GUI;
import it.polimi.ingsw.view.tui.TUI;

import java.io.Serial;
import java.io.Serializable;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ClientMessageVisitor extends UnicastRemoteObject implements MessageVisitor, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    private UI ui;
    private MessageBus messageBus;
    private final ClientImplementation client;

    private volatile boolean isRunning = true;
    private transient Thread messageProcessingThread;
    private transient ExecutorService messageExecutor;
    private transient boolean updating = false;

    public ClientMessageVisitor(UI ui, MessageBus messageBus, ClientImplementation client) throws RemoteException {
        super();
        this.ui = ui;
        this.messageBus = messageBus;
        this.client = client;

        messageExecutor = Executors.newFixedThreadPool(5, r -> {
            Thread t = new Thread(r);
            t.setName("MessageProcessor-" + t.getId());
            t.setDaemon(true);
            return t;
        });

        messageProcessingThread = new Thread(() -> {
            while (isRunning && !Thread.currentThread().isInterrupted()) {
                try {
                    Message message = messageBus.getMessage();
                    if (message != null) {
                        messageExecutor.submit(() -> {
                            try {
                                message.accept(this, client);
                            } catch (RemoteException e) {
                                System.err.println("Error processing message: " + e.getMessage());
                                e.printStackTrace();
                            } catch (Exception e) {
                                System.err.println("Unexpected error processing message: " + e.getMessage());
                                e.printStackTrace();
                            }
                        });
                    }
                } catch (Exception e) {
                    if (isRunning) {
                        System.err.println("Error in message processing loop: " + e.getMessage());
                    }
                    break;
                }
            }
        });
        messageProcessingThread.setName("MainMessageProcessor-Thread");
        messageProcessingThread.setDaemon(true);
        messageProcessingThread.start();
    }

    public void shutdown() {
        isRunning = false;

        if (messageExecutor != null && !messageExecutor.isShutdown()) {
            messageExecutor.shutdown();
            try {
                if (!messageExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                    messageExecutor.shutdownNow();
                }
            } catch (InterruptedException e) {
                messageExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        if (messageProcessingThread != null && messageProcessingThread.isAlive()) {
            messageProcessingThread.interrupt();
        }
    }

    public MessageBus getMessageBus() {
        return messageBus;
    }

    @Override
    public void visit(ServerInfo m, Client client) throws RemoteException {
        if (m.getServer() == null) {
            ui.showLobbies(m.getListLobbies());
        } else {
            ui.setNicknameok(true);
            ui.setLobbyAvailable(true);
            ui.setLevel(m.getLevel());
            ui.setServer(m.getServer());
            ui.setPort(m.getPort());
        }
        ui.notifyServerResponse();
    }

    @Override
    public void visit(CreateLobby m, Client client) throws RemoteException {
        ui.setLobbyAvailable(true);
        ui.setNicknameok(true);
        ui.notifyServerResponse();
        ui.showMessage("Notified by" + m);
    }

    @Override
    public void visit(JoinLobby m, Client client) throws RemoteException {
        ui.setLobbyAvailable(m.isValidLobby());
        ui.setNicknameok(m.isValidNickname());
        ui.showMessage("Here" + m);
    }

    @Override
    public void visit(LobbyInfo m, Client client) throws RemoteException {
        ui.setCount(m.getCount());
        ui.showLobbyInfo(m.getNicknames(), m.getMaxPlayers());
    }

    @Override
    public void visit(NewPlayer m, Client client) throws RemoteException {
        ui.notifyServerResponse();
        ui.showMessage("Notified by" + m);
    }

    @Override
    public void visit(CheckShipboardPhase m, Client client) throws RemoteException {
        switch (m.getSelected()) {
            case REQUESTED -> {
                try {
                    ui.showMessage(m.getMessage());
                    ui.showGroups(m.getGroups());
                    ui.checkPhaseAction(m.getGroups());
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
            }

            case SELECTED -> {
                ui.setMyPlayer(m.getUpdatedPlayer());
            }
        }
        ui.notifyServerResponse();
    }

    @Override
    public void visit(PrepareToTravel m, Client client) throws RemoteException {
        switch (m.getRequestState()) {
            case REQUESTED -> {
                try {
                    ui.prepareAction(m.getCoordinates());
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
            }

            case SELECTED -> {
                ui.setMyPlayer(m.getUpdatedPlayer());
                ui.setGamePhase(2);
            }
        }
        ui.notifyServerResponse();
    }

    @Override
    public void visit(ConstructionPhaseStarted m, Client client) throws RemoteException {
        ui.showMessage(m.getMessage());
        ui.setGamePhase(0);

        if (ui instanceof GUI) {
            javafx.application.Platform.runLater(() -> {
                try {
                    ui.setMaxHourglassSteps(m.getMaxHourglassSteps());
                    ui.constructionPhase(m.getPlayer());
                } catch (Exception e) {
                    System.err.println("[Error] Exception in construction phase:");
                    e.printStackTrace();
                }
            });
        } else {
            try {
                ui.setMaxHourglassSteps(m.getMaxHourglassSteps());
                ui.constructionPhase(m.getPlayer());
            } catch (Exception e) {
                System.err.println("[Error] Exception in construction phase:");
                e.printStackTrace();
            }
        }
        ui.notifyServerResponse();
    }

    @Override
    public void visit(DeckInfo m, Client client) throws RemoteException {
        ui.showDeckInfo(m.getVisibleDecks(), m.getDeckId());
        ui.notifyServerResponse();
    }

    @Override
    public void visit(DrawCard m, Client client) throws RemoteException {
        if (m.getCard()!= null && m.getPlayers() != null) {
            ui.setPlayers(m.getPlayers());
        }
    }

    @Override
    public void visit(DrawComponent m, Client client) throws RemoteException {
        ui.setMyPlayer(m.getPlayer());
        ui.showMessage(m.getMyMsg());
        ui.showComponent(m.getComponentDrawn());
        ui.notifyServerResponse();
    }

    @Override
    public void visit(EndPhase m, Client client) throws RemoteException {
        ui.showMessage(m.getMsgForMe());
        ui.setGamePhase(ui.getGamePhase() + 1);
        ui.notifyServerResponse();
    }

    @Override
    public void visit(FullLobby m, Client client) throws RemoteException {
        ui.showMessage(m.getMessage());
        ui.notifyServerResponse();
    }

    @Override
    public void visit(UpdateComponentPool m, Client client) throws RemoteException {
        if (ui.getClass() == GUI.class) {
            ui.showRevealedComponents(m.getComponentSet().getRevealedComponents());
        }
    }

    @Override
    public void visit(GetRevealedComponent m, Client client) throws RemoteException {
        ui.showMessage(m.getMessage());
        if (!m.getMyPlayer().getComponentInHand().isEmpty()) {
            ui.showComponent(m.getMyPlayer().getComponentInHand());
        }
        ui.setMyPlayer(m.getMyPlayer());
        ui.notifyServerResponse();
    }

    @Override
    public void visit(MsgForOthers m, Client client) throws RemoteException {
        if (!ui.getMyNickname().equals(m.getMyNickname())) {
            ui.showMessage(m.getMessage());
        }
    }

    @Override
    public void visit(NicknameUsed m, Client client) throws RemoteException {
        ui.setNicknameok(false);
        ui.showMessage(m.getMessage());
        ui.notifyServerResponse();
    }

    @Override
    public void visit(PlayerFirstAnswer m, Client client) throws RemoteException {

    }

    @Override
    public void visit(PlayerFirstRequest m, Client client) throws RemoteException {
        ui.setCurrentCard(m.getCard(), ui.getMyNickname());
        ui.getPlayerFirstAnswer(m.getMsgForGui(), m.getMaxIndex(), m.isNumIndex());
        ui.notifyServerResponse();
    }

    @Override
    public void visit(ReturnComponent m, Client client) throws RemoteException {
        if (m.isReturned()) {
            ui.setMyPlayer(m.getPlayer());
            ui.showMessage(m.getSuccessMessage());
        } else
            ui.showMessage(m.getErrorMessage());
        ui.notifyServerResponse();
    }

    @Override
    public void visit(RevealedComponentsInfo m, Client client) throws RemoteException {
        ui.showRevealedComponents(m.getComponentSet().getRevealedComponents());
        ui.notifyServerResponse();
    }

    @Override
    public void visit(ShipboardInfo m, Client client) throws RemoteException {
        // Wait for any ongoing update to complete
        synchronized (this) {
            while (updating) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            updating = true;
        }

        try {
            ui.showOthersShipboards(m.getOtherPlayers(), m.getCurrentPlayer());
            if (ui.getClass() == TUI.class) {
                if (ui.getGamePhase() == 2) {
                    ui.showOthersTravelInfo(m.getOtherPlayers());
                    ui.travelPhase();
                } else {
                    ui.notifyServerResponse();
                }
            }
        } finally {
            synchronized (this) {
                updating = false;
                notifyAll(); // Wake up any waiting threads
            }
        }
    }

    @Override
    public void visit(TravelPhase m, Client client) throws RemoteException {
        ui.showMessage("Travel phase started");
        ui.setGamePhase(2);
        ui.setPlayers(m.getPlayers());

        if (ui instanceof GUI) {
            ui.travelPhase();
        } else {
            try {
                ui.travelPhaseActionChoice();
            } catch (Exception e) {
                System.err.println("[Error] Exception in travel phase:");
                e.printStackTrace();
            }
        }
    }

    @Override
    public void visit(UpdateMyPlayer m, Client client) throws RemoteException {
        ui.setMyPlayer(m.getPlayer());
        ui.showMessage(m.getResult());
        ui.notifyServerResponse();
    }

    @Override
    public void visit(DrawnCard drawnCard, Client client) throws RemoteException {
        ui.setCurrentCard(drawnCard.getCard(), ui.getMyNickname());
        ui.setTravelPhaseToDo("next");
        ui.cardAcceptAction("");
        ui.notifyServerResponse();
    }

    @Override
    public void visit(CannotDraw cannotDraw, Client client) throws RemoteException {
        ui.setTravelPhaseMessage(cannotDraw.getMessage());
        ui.showMessage(cannotDraw.getMessage());
        ui.notifyServerResponse();
    }

    @Override
    public void visit(CardResult cardEffect, Client client) throws RemoteException {
        ui.setCurrentCard(cardEffect.getCard(), ui.getMyNickname());
        ui.showMessage(cardEffect.getCard().getCardResult());
        ui.notifyServerResponse();
    }


    @Override
    public void visit(EndCard endCard, Client client) throws RemoteException {
        ui.setTravelPhaseMessage(endCard.getCard().getName() + " resolved!");
        ui.setPlayers(endCard.getUpdatedPlayers());
        ui.showMessage(endCard.getCard().getName() + " resolved!");
        if(ui.getGamePhase() == 2) {
            ui.travelPhaseActionChoice();
        }
        ui.notifyServerResponse();
    }

    public Client getClient() {
        return this.client;
    }

    @Override
    public void visit(requiredAllComponent m, Client client) throws RemoteException {
        ui.setLocalComponentSet(m.getComponentSet());
        ui.notifyServerResponse();
    }

    @Override
    public void visit(CardToOthers cardToOthers, Client client) throws RemoteException {
        if (!ui.getMyNickname().equals(cardToOthers.getNickname())) {
            ui.setCurrentCard(cardToOthers.getCard(), cardToOthers.getNickname());
            ui.setTravelPhaseToDo("next");
            ui.showMessage("The drawn card is: " + cardToOthers.getCard().getName());
            ui.showMessage("Please wait first player's choice!");
            ui.notifyServerResponse();
        }
    }

    @Override
    public void visit(CardProcessInfo cardProcessInfo, Client client) throws RemoteException {
        ui.setTravelPhaseMessage(cardProcessInfo.getMessage());
        ui.showMessage(cardProcessInfo.getMessage());
        ui.notifyServerResponse();
    }

    @Override
    public void visit(GetReservedComponent m, Client client) throws RemoteException {
        ui.setMyPlayer(m.getPlayer());
        ui.notifyServerResponse();
    }

    @Override
    public void visit(PlayerOptionRequest m, Client client) throws RemoteException {
        ui.setTravelPhaseMessage(m.getMessage());
        ui.getPlayerOptionAnswer(m.getMessage(), m.getMsgForGui(), m.getMaxIndex(), m.isNumIndex());
        ui.notifyServerResponse();
    }

    @Override
    public void visit(PlayerOptionAnswer playerOptionAnswer, Client client) throws RemoteException {
    }


    @Override
    public void visit(ActionOrder m, Client client) throws RemoteException {
        ui.setPlayers(m.getPlayers());
        ui.notifyServerResponse();
    }

    @Override
    public void visit(RevertHourglass m, Client client) throws RemoteException {
        ui.showMessage(m.getMessage());
        if (m.isFlipped())
            ui.revertHourglass();
        ui.notifyServerResponse();
    }

    @Override
    public void visit(UpdateCurrentPlayer m, Client client) throws RemoteException {
        ui.setCurrentPlayerNickname(m.getCurrentPlayerName());
        ui.notifyServerResponse();
    }

    @Override
    public void visit(UpdatePosition updatePosition, Client client) throws RemoteException {
        ui.moveRocket(updatePosition.getStepToTake(), updatePosition.getPlayerToMove());
        ui.notifyServerResponse();
    }

    @Override
    public void visit(ManageGoods m, Client client) throws RemoteException {
        if (m.getRequestState() == RequestState.REQUESTED) {
            ui.manageGoodsAction(m.getGoods());
        }
    }

    @Override
    public void visit(ManageCabins m, Client client) throws RemoteException {
        if (m.getRequestState() == RequestState.REQUESTED) {
            ui.manageCabinsAction(m.getRemainingToLose());
        }
    }

    @Override
    public void visit(AcceptCard m, Client client) throws RemoteException {
        if (m.getChoice().equalsIgnoreCase("N")) {
            ui.travelPhaseActionChoice();
            ui.notifyServerResponse();
        }
    }

    @Override
    public void visit(LeaveFlight leaveFlight, Client client) throws RemoteException {
        ui.setGamePhase(3);
        ui.ended();
        ui.setTravelPhaseToDo("next");
        ui.showMessage("You are not in flight anymore\n" +
                "Waiting for other players...");
        ui.notifyServerResponse();
        ui.waitingForEnding();
    }

    @Override
    public void visit(ScoreBoard scoreBoard, Client client) throws RemoteException {
        ui.showMessage(scoreBoard.getMessage());
        ui.endGame();
    }


}

