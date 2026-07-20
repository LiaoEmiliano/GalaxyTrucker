package it.polimi.ingsw.network.server;

import it.polimi.ingsw.message.*;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.io.Serializable;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ServerMessageVisitor extends UnicastRemoteObject implements MessageVisitor, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    protected ServerMessageVisitor() throws RemoteException {
    }


    @Override
    public void visit(ServerInfo message, Client client) throws RemoteException {

    }

    @Override
    public void visit(CreateLobby message, Client client) throws RemoteException {

    }

    @Override
    public void visit(JoinLobby message, Client client) throws RemoteException {

    }

    @Override
    public void visit(LobbyInfo message, Client client) throws RemoteException {

    }

    @Override
    public void visit(NewPlayer message, Client client) throws RemoteException {

    }

    @Override
    public void visit(CheckShipboardPhase message, Client client) throws RemoteException {

    }

    @Override
    public void visit(ConstructionPhaseStarted message, Client client) throws RemoteException {

    }

    @Override
    public void visit(DeckInfo message, Client client) throws RemoteException {

    }

    @Override
    public void visit(DrawCard message, Client client) throws RemoteException {

    }

    @Override
    public void visit(DrawComponent message, Client client) throws RemoteException {

    }

    @Override
    public void visit(EndPhase message, Client client) throws RemoteException {

    }

    @Override
    public void visit(FullLobby message, Client client) throws RemoteException {

    }

    @Override
    public void visit(GetRevealedComponent message, Client client) throws RemoteException {

    }

    @Override
    public void visit(MsgForOthers message, Client client) throws RemoteException {

    }

    @Override
    public void visit(NicknameUsed message, Client client) throws RemoteException {

    }

    @Override
    public void visit(PlayerFirstAnswer message, Client client) throws RemoteException {

    }

    @Override
    public void visit(PlayerFirstRequest message, Client client) throws RemoteException {

    }

    @Override
    public void visit(ReturnComponent message, Client client) throws RemoteException {

    }

    @Override
    public void visit(RevealedComponentsInfo message, Client client) throws RemoteException {

    }

    @Override
    public void visit(ShipboardInfo message, Client client) throws RemoteException {

    }

    @Override
    public void visit(TravelPhase message, Client client) throws RemoteException {

    }

    @Override
    public void visit(UpdateMyPlayer message, Client client) throws RemoteException {

    }

    @Override
    public void visit(DrawnCard drawnCard, Client client) throws RemoteException {

    }

    @Override
    public void visit(CannotDraw cannotDraw, Client client) throws RemoteException {

    }

    @Override
    public void visit(CardResult cardEffect, Client client) throws RemoteException {

    }

    @Override
    public void visit(EndCard endCard, Client client) throws RemoteException {

    }

    @Override
    public void visit(PrepareToTravel prepareToTravel, Client client) throws RemoteException {

    }

    @Override
    public void visit(requiredAllComponent message, Client client) throws RemoteException {

    }

    /**
     * @param cardToOthers
     * @param client
     * @throws RemoteException
     */
    @Override
    public void visit(CardToOthers cardToOthers, Client client) throws RemoteException {

    }

    /**
     * @param cardProcessInfo
     * @param client
     * @throws RemoteException
     */
    @Override
    public void visit(CardProcessInfo cardProcessInfo, Client client) throws RemoteException {

    }

    @Override
    public void visit(GetReservedComponent getReservedComponent, Client client) throws RemoteException  {

    }

    @Override
    public void visit(PlayerOptionRequest playerOptionRequest, Client client) throws RemoteException {

    }

    @Override
    public void visit(PlayerOptionAnswer playerOptionAnswer, Client client) throws RemoteException {

    }

    @Override
    public void visit(UpdateComponentPool updateComponentPool, Client client) throws RemoteException {

    }

    @Override
    public void visit(UpdateCurrentPlayer updateCurrentPlayer, Client client) throws RemoteException {

    }

    @Override
    public void visit(UpdatePosition updatePosition, Client client) throws RemoteException{

    }

    @Override
    public void visit(ManageGoods manageGoods, Client client) throws RemoteException {

    }

    @Override
    public void visit(ManageCabins manageCabins, Client client) throws RemoteException {

    }

    @Override
    public void visit(AcceptCard acceptCard, Client client) throws RemoteException {

    }

    @Override
    public void visit(LeaveFlight leaveFlight, Client client) throws RemoteException {

    }

    @Override
    public void visit(ScoreBoard scoreBoard, Client client) throws RemoteException {

    }

    @Override
    public void visit(RevertHourglass revertHourglass, Client client) throws RemoteException {

    }

    @Override
    public void visit(ActionOrder actionOrder, Client client) throws  RemoteException {

    }



}
