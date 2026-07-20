package it.polimi.ingsw.message;

import it.polimi.ingsw.network.client.Client;

import java.io.Serializable;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface MessageVisitor extends Remote, Serializable {
    void visit(ServerInfo message, Client client) throws RemoteException;

    void visit(CreateLobby message, Client client) throws RemoteException;

    void visit(JoinLobby message, Client client) throws RemoteException;

    void visit(LobbyInfo message, Client client) throws RemoteException;

    void visit(NewPlayer message, Client client) throws RemoteException;

    void visit(CheckShipboardPhase message, Client client) throws RemoteException;

    void visit(ConstructionPhaseStarted message, Client client) throws RemoteException;

    void visit(DeckInfo message, Client client) throws RemoteException;

    void visit(DrawCard message, Client client) throws RemoteException;

    void visit(DrawComponent message, Client client) throws RemoteException;

    void visit(EndPhase message, Client client) throws RemoteException;

    void visit(FullLobby message, Client client) throws RemoteException;

    void visit(GetRevealedComponent message, Client client) throws RemoteException;

    void visit(MsgForOthers message, Client client) throws RemoteException;

    void visit(NicknameUsed message, Client client) throws RemoteException;

    void visit(PlayerFirstAnswer message, Client client) throws RemoteException;

    void visit(PlayerFirstRequest message, Client client) throws RemoteException;

    void visit(ReturnComponent message, Client client) throws RemoteException;

    void visit(RevealedComponentsInfo message, Client client) throws RemoteException;

    void visit(ShipboardInfo message, Client client) throws RemoteException;

    void visit(TravelPhase message, Client client) throws RemoteException;

    void visit(UpdateMyPlayer message, Client client) throws RemoteException;

    void visit(requiredAllComponent message, Client client) throws RemoteException;

    void visit(DrawnCard drawnCard, Client client) throws RemoteException;

    void visit(CannotDraw cannotDraw, Client client) throws RemoteException;

    void visit(CardResult cardEffect, Client client) throws RemoteException;

    void visit(EndCard endCard, Client client) throws RemoteException;

    void visit(PrepareToTravel prepareToTravel, Client client) throws RemoteException;

    void visit(RevertHourglass revertHourglass, Client client) throws RemoteException;

    void visit(ActionOrder actionOrder, Client client) throws RemoteException;

    void visit(CardToOthers cardToOthers, Client client) throws RemoteException;

    void visit(CardProcessInfo cardProcessInfo, Client client) throws RemoteException;

    void visit(GetReservedComponent getReservedComponent, Client client) throws RemoteException;

    void visit(PlayerOptionRequest playerOptionRequest, Client client) throws RemoteException;

    void visit(PlayerOptionAnswer playerOptionAnswer, Client client) throws RemoteException;

    void visit(UpdateComponentPool updateComponentPool, Client client) throws RemoteException;

    void visit(UpdateCurrentPlayer updateCurrentPlayer, Client client) throws RemoteException;

    void visit(UpdatePosition updatePosition, Client client) throws RemoteException;

    void visit(ManageGoods manageGoods, Client client) throws RemoteException;

    void visit(ManageCabins manageCabins, Client client) throws RemoteException;

    void visit(AcceptCard acceptCard, Client client) throws RemoteException;

    void visit(LeaveFlight leaveFlight, Client client) throws RemoteException;

    void visit(ScoreBoard scoreBoard, Client client) throws RemoteException;
}
