package it.polimi.ingsw.network.client;

import it.polimi.ingsw.message.*;
import it.polimi.ingsw.view.*;
import it.polimi.ingsw.view.gui.GUI;
import it.polimi.ingsw.view.gui.GuiApplication;
import it.polimi.ingsw.view.tui.TUI;
import javafx.application.Application;

import java.io.Serial;
import java.io.Serializable;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Scanner;

/**
 * implementation for the class client
 */

public class ClientImplementation extends UnicastRemoteObject implements Client, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    private final MessageBus messageBus;
    /**
     * Constructor for the class
     * @param messageBus where to store messages
     * @throws RemoteException if something goes wrong with the network
     */
    public ClientImplementation(MessageBus messageBus) throws RemoteException{
        this.messageBus = messageBus;
    }

    /**
     * Makes the user choose the UI. Then it starts the game on chosen user interface.
     * @param args arguments from command line2
     * @throws RemoteException if something is wrong with the network
     */
    public static void main(String[] args) throws RemoteException {

        try{
            Scanner in = new Scanner(System.in);
            int selection=0;
            boolean validInput = false;
            do{
                System.out.println("1 = TUI; 2 = GUI => ");
                if(in.hasNextInt()){
                    selection = in.nextInt();
                    validInput = true;
                }else{
                    System.out.println("Invalid choice, try again");
                    in.next();
                }
            }while(!validInput || (selection!=1 && selection!=2));

            if(selection==1){
                TUI tui = new TUI();
                tui.start();
            }else{
                GUI gui = new GUI();
                Application.launch(GuiApplication.class,args);
                gui.start();
            }

        }catch (Exception e){
            System.out.println("Error " +e);
        }
    }

    public void receive() throws RemoteException{}


    /**
     * Client calls ui methods based on the message received from server.
     * @param message message received form the server
     * @throws RemoteException if something goes wrong with the network
     */
    @Override
    public void update(Message message) throws RemoteException {
        messageBus.addMessage(message);
    }

//    public MessageVisitor getClientMessageVisitor() {
//        return this.clientMessageVisitor;
//    }
}
