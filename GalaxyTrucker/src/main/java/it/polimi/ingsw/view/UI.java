package it.polimi.ingsw.view;

import it.polimi.ingsw.model.*;
import it.polimi.ingsw.model.adventurecards.AdventureCard;
import it.polimi.ingsw.model.components.Component;
import it.polimi.ingsw.enums.AlienType;
import it.polimi.ingsw.network.server.Server;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public interface UI extends Serializable {
    void start();
    String getMyNickname();
    void showLobbies(ArrayList<String> lobbies);
    void showLobbyInfo(ArrayList<String> nicknames, int maxPlayers);
    void setNicknameok(boolean validNickname);
    void setLobbyAvailable(boolean available);
    void setServer(Server server) throws RemoteException;
    void setPort(int port);
    void setGamePhase(int gamePhase);
    void showMessage(String message);

    void ended();

    void showComponent(Component component);
    void showShipboard(Shipboard shipboard);
    void showOthersShipboards(ArrayList<Player> otherPlayers, Player currentPlayer);
    void showRevealedComponents(ArrayList<Component> components);
    void showDeckInfo(ArrayList<Deck> decks, int deckId);
    void showGroups(List<List<int[]>> groups) throws RemoteException;
    void checkPhaseAction(List<List<int[]>> groups) throws RemoteException;
    void setCount(int count);
    void setComponentInHand(Component component);
    void emptyComponentInHand();
    void constructionPhase(Player player);
    void notifyServerResponse();
    void showCardEffect();
    void setMyPlayer(Player player);
    void manageComponentAction() throws RemoteException;
    void travelPhase();
    void setTravelPhaseToDo(String cardInput);
    void setTravelPhaseMessage(String message);
    void setCurrentCard(AdventureCard card, String myNickname);
    void prepareAction(Map<AlienType, ArrayList<int[]>> coordinates) throws RemoteException;

    void setLocalComponentSet(ComponentSet componentSet);

    void requestOthersShipboardInfo();

    void revertHourglass();

    void getPlayerFirstAnswer(String msgForGUI, int maxIndex, boolean isNumIndex);

    void getPlayerOptionAnswer(String message, String msgForGUI, int maxIndex, boolean isNumIndex);

    void getPlayerInput(String message, int maxIndex);


    void travelPhaseActionChoice();

    int getGamePhase();

    void setMaxHourglassSteps(int maxHourglassSteps);

    void setPlayers(ArrayList<Player> players);

    void setCurrentPlayerNickname(String currentPlayerNickname);

    void setLevel(int level);

    void moveRocket(int stepToTake, String playerToMove);

    void manageGoodsAction(ArrayList<Good> goods);

    void showOthersTravelInfo(ArrayList<Player> otherPlayers);

    void manageCabinsAction(int remainingToLose);

    void cardAcceptAction(String choice) throws RemoteException;

    void endGame() throws RemoteException;

    void waitingForEnding() throws RemoteException;
}
