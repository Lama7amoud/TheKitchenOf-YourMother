package il.cshaifasweng.OCSFMediatorExample.client;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;

import java.io.IOException;

public class SecondaryController {

    @FXML private Text IP;
    @FXML private Text Port;
    @FXML private Button connectBTN;
    @FXML private TextField ip;
    @FXML private TextField port;

    @FXML
    void connect(ActionEvent event) {
        final String host = ip.getText() == null ? "" : ip.getText().trim();
        final String portStr = port.getText() == null ? "" : port.getText().trim();

        if (!isValidIPv4(host) || !isValidPort(portStr)) {
            new Alert(Alert.AlertType.ERROR, "Invalid IPv4 or port number").showAndWait();
            return;
        }

        connectBTN.setDisable(true);
        try {
            int portNum = Integer.parseInt(portStr);

            // Configure the singleton client
            Client.host = host;
            Client.port = portNum;

            // Create instance (constructor must NOT auto-connect)
            Client client = Client.getClient();

            // Open the socket now (only after user clicked)
            client.openConnection();

            // Optional: register with server according to your protocol
            try {
                client.sendToServer("add client");
            } catch (Exception ignored) {}

            // Go to next screen (rename to your target)
            App.switchScreen("Log In Page");

        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Port must be a number").showAndWait();
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "Cannot connect to server:\n" + e.getMessage()).showAndWait();
        } finally {
            connectBTN.setDisable(false);
        }
    }

    // ---- helpers ----
    private boolean isValidPort(String s) {
        try {
            int n = Integer.parseInt(s);
            return n >= 0 && n <= 65535;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean isValidIPv4(String s) {
        String pattern = "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}"
                + "(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$";
        return s != null && s.matches(pattern);
    }
}
