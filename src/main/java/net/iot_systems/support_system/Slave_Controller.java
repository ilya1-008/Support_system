package net.iot_systems.support_system;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class Slave_Controller {
    @FXML private TextField LoginField;
    @FXML private TextArea tck_text;
    @FXML private Button create_tck;

    private String login;
    private String ticket;



    public String getLogin()  {
        return login;
    }

    public String getTicket() {
        return ticket;
    }

    @FXML
    private void onSend(ActionEvent event) {
        login  = LoginField.getText();
        ticket = tck_text.getText();
        ((Stage) ((Node) event.getSource()).getScene().getWindow()).close();
    }
}