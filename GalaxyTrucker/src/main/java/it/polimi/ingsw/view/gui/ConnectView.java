package it.polimi.ingsw.view.gui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import java.io.IOException;
import java.net.Socket;

public class ConnectView extends GridPane {
    @FXML private TextField serverIp;
    @FXML private TextField ConnectType;
    @FXML private Button Connect;
    private static Label statusLabel;
    private GUI gui;


    /**
     * Constructs a new `ConnectView`.
     */

    public ConnectView() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/connectView.fxml"));
        loader.setRoot(this);
        loader.setControllerFactory(type->this);
        try {
            loader.load();
        } catch (IOException e){
            System.out.println(e.getMessage());
        }
        setLayout();
    }

    /**
     * Sets up the initial layout
     */

    private void setLayout() {
        serverIp.setText("localhost");
        ConnectType.setPromptText("[1] --> RMI [2] --> Socket");
        Connect.setOnMouseClicked(mouseEvent -> handleConnection());
        statusLabel = new Label();
        this.add(statusLabel,5,8);
    }

    /**
     * Handle the connection when button is clicked
     */


    private void handleConnection() {
        String ip = serverIp.getText();
        int connectionChoice = Integer.parseInt(ConnectType.getText());
        if(validInputs(ip, connectionChoice))
            gui.handleConnectionRequest(ip, connectionChoice);
    }

    public void setGui(GUI gui){
        this.gui = gui;
    }

    /**
     * Validates IP address and connection type
     * @param ip IP address
     * @param connectionChoice connection choose
     * @return true if both inputs are valid, false otherwise
     */

    private boolean validInputs(String ip, int connectionChoice) {
        if (connectionChoice < 1 || connectionChoice > 2) {
            ConnectView.showError("Invalid connection type (1 or 2 only)");
            return false;
        }
        if (!validIp(ip)) {
            ConnectView.showError("Invalid IP address");
            return false;
        }
        return true;
    }

    /**
     * Display error message
     * @param message Prints error message
     */

    public static void showError(String message) {
        statusLabel.setStyle("-fx-text-fill: red;");
        statusLabel.setText(message);
    }

    private boolean validIp(String ip) {
        if (ip == null) return false;
        if (ip.equals("localhost")){
            ip = "127.0.0.1";
        }

        String[] split = ip.split("\\.");
        if (split.length != 4) return false;

        try {
            for (String part : split) {
                int num = Integer.parseInt(part);
                if (num < 0 || num > 255) return false;
            }
            return available(ip);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean available(String host) {
        try {
            Socket temp = new Socket();
            temp.connect(new java.net.InetSocketAddress(host, 8888), 5000);
            temp.close();
            return true;
        } catch (IOException e) {
            System.out.println("Connection failed");
            return false;
        }
    }

}
