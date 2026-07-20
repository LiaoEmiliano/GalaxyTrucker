package it.polimi.ingsw.controller.adventureCardsControllers;

import it.polimi.ingsw.message.CardResult;
import it.polimi.ingsw.message.UpdateCurrentPlayer;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.model.adventurecards.Stardust;
import it.polimi.ingsw.network.client.Client;

import java.io.Serial;
import java.rmi.RemoteException;
import java.util.ArrayList;
/**
 * StardustHandler handle input and output for the card Stardust
 * */
public class StardustHandler extends CardHandler{
    @Serial
    private static final long serialVersionUID = 1L;
    private final Stardust stardust;

    public StardustHandler(Stardust stardust) {
        this.stardust = stardust;
    }

    @Override
    public void handleCard(ArrayList<Client> clients, ArrayList<Player> players) throws RemoteException {
        setClients(clients);
        setPlayers(players);
        resolveEffect();
    }

    /**
     * For each player, apply the card's effect and communicate the result
     * */
    private void resolveEffect() throws RemoteException {
        for(int i = players.size()-1 ; i>= 0; i--) {
            Player currentPlayer = players.get(i);
            Client currentClient = clientList.get(i);

            int invalidConnections = currentPlayer.getShipboard().getExposedConnectionsQuantity();
            if(invalidConnections == 0){
                stardust.setCardResult("Your ship is perfect! No penalty is applied!");
            } else if (invalidConnections > 0) {
                controller.movePlayer(currentPlayer, -invalidConnections);
                updatePositions(currentPlayer, -invalidConnections);
                for(Client client : clientList) {
                    client.update(new UpdateCurrentPlayer(currentPlayer.getNickname()));
                }
                stardust.setCardResult("You have " + invalidConnections + " exposed connections!\nYou've lost the same number of flyDays!");
                String msgForOthers = "The player [" + currentPlayer.getNickname() +"] has lost ["+ (invalidConnections) + "] flydays!";
                sendMsgToOthers(msgForOthers, currentPlayer);
            }
            try {
                currentClient.update(new CardResult(this.stardust));
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }

        }
        stardust.setCardResult("Ended process");
        setEndProcess(true);
    }

    @Override
    public void managePlayerAnswer(Player player, int answer) throws RemoteException {

    }

    @Override
    public void managePlayerChoice(Player player, int answer) throws RemoteException {

    }
}
