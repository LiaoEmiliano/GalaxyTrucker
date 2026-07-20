package it.polimi.ingsw.view.tui;

import it.polimi.ingsw.network.client.ClientImplementation;
import it.polimi.ingsw.network.client.ClientMessageVisitor;
import it.polimi.ingsw.view.gui.GUI;
import it.polimi.ingsw.view.gui.GuiApplication;
import javafx.application.Application;

import java.rmi.RemoteException;
import java.util.Scanner;

public class TuiMain {
    public static void main(String[] args){
            TUI tui = new TUI();
            tui.start();
    }

}
