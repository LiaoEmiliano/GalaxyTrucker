package it.polimi.ingsw.message;

import it.polimi.ingsw.model.Good;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.enums.RequestState;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Map;

public class ManageGoods implements Message{

    @Serial
    private static final long serialVersionUID = 1L;
    ArrayList<Good> goods;
    Player player;
    Map<Integer, ArrayList<Integer>> goodsMap;
    RequestState requestState;

    public ManageGoods(ArrayList<Good> goods) {
        this.goods = goods;
        this.requestState = RequestState.REQUESTED;
    }

    public ManageGoods(Player player, Map<Integer, ArrayList<Integer>> storages) {
        this.player = player;
        this.goodsMap = storages;
        this.requestState = RequestState.SELECTED;
    }

    public ArrayList<Good> getGoods() {
        return goods;
    }

    public Player getPlayer() {
        return player;
    }

    public RequestState getRequestState() {
        return requestState;
    }

    public Map<Integer, ArrayList<Integer>> getGoodsMap() {
        return goodsMap;
    }

    @Override
    public void accept(MessageVisitor messageVisitor, Client client) throws RemoteException {
        messageVisitor.visit(this, client);
    }
}
