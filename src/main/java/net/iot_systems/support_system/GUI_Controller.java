package net.iot_systems.support_system;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.awt.*;
import java.io.IOException;
import java.sql.SQLException;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.util.Arrays;
import java.util.Objects;

public class GUI_Controller {

    @FXML private Label ticket_num_info;
    @FXML private Label user_info;
    @FXML private Label creation_date_info;
    @FXML private Label status_label;
    @FXML private Label pr_label;
    @FXML private ListView<Ticket> TicketsList;
    @FXML private Button Select_File;
    @FXML private Button create_ticket_btn;
    @FXML private Button create_db_btn;
    @FXML private Button up_pr;
    @FXML private Button dwn_pr;
    @FXML private Button switch_status;
    @FXML private CheckBox admin_chkbx;
    @FXML private Button send_btn;
    @FXML private TextArea send_text;
    @FXML private TextFlow txt_field;
    //    @FXML private Button force_int_btn;

    private DAO dao;
    public Ticket selected_ticket;
    Text temp_txt;
    @FXML
    public void initialize() throws SQLException {
        TicketsList.setCellFactory(lv -> new ListCell<Ticket>() {

            @Override
            protected void updateItem(Ticket item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label id = new Label("Тикет #" + item.GetId());
                Label pr = new Label("Приоритет: " + item.GetPriority());
                Label cl = new Label(item.GetStatus() ? "Открыт" : "Закрыт");
                HBox box = new HBox(10, id, pr, cl);
                box.setAlignment(Pos.CENTER_LEFT);
                setGraphic(box);
                setText(null);
            }
        });
        TicketsList.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, selected) -> {
                    if (selected != null) {
                        txt_field.getChildren().clear();
                        ticket_num_info.setText("Тикет #" + selected.GetId());
                        user_info.setText("Пользователь: " +selected.GetUser());
                        creation_date_info.setText("Создан: " +selected.GetCreationDate().toString());
                        pr_label.setText("Приоритет: "+selected.GetPriority());
                        selected_ticket = selected;
                        if (selected.GetStatus()){
                            status_label.setText("Открыт");
                        } else {
                            status_label.setText("Закрыт");
                        }

                        //текст внутри тикета
                        if (selected_ticket.GetText() != null) {
                            for (String entry : selected_ticket.GetText()) {
                                String[] temp = entry.split(";;;", 2);
                                String role = (temp.length > 1) ? temp[1] : "USER";
                                String body = temp[0];
                                if ("USER".equals(role)) {
                                    temp_txt = new Text(selected_ticket.GetUser() + ": ");
                                } else {
                                    temp_txt = new Text("ADMIN: ");
                                }
                                txt_field.getChildren().add(temp_txt);
                                txt_field.getChildren().add(new Text(body + "\n"));
                            }
                        }

                    } else {
                        ticket_num_info.setText("Тикет #");
                        user_info.setText("Пользователь: ");
                        creation_date_info.setText("Создан: ");
                        pr_label.setText("Приоритет: ");
                    }
                }
        );
        Select_File.setOnAction(event -> onSelectFile());
        create_db_btn.setOnAction(event -> onCreateDBfile());
        create_ticket_btn.setOnAction(event -> {
            try {
                onCreate_ticket_btn();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
//        force_int_btn.setOnAction(event -> {
//            try {
//                initialize();
//            } catch (SQLException e) {
//                throw new RuntimeException(e);
//            }
//        });
        up_pr.setOnAction(event -> {
            try {
                down_pr();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });
        dwn_pr.setOnAction(event -> {
            try {
                up_pr();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });
        switch_status.setOnAction(event -> {
            try {
                onswitch_status();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });
        send_btn.setOnAction(event -> onsend_btn());
    }

    private void loadTickets() throws SQLException {
        TicketsList.getItems().setAll(dao.findAll());
    }

    private void onSelectFile() {
        JFileChooser fileChooser = new JFileChooser();
        FileNameExtensionFilter filter = new FileNameExtensionFilter(
                ".db", "db");
        fileChooser.addChoosableFileFilter(filter);
        fileChooser.setFileFilter(filter);
        int returnValue = fileChooser.showOpenDialog(null);
        if (returnValue == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            String filePath = "jdbc:sqlite:"+selectedFile.getAbsolutePath();
            try {
                if (dao == null) {
                    dao = new DAO();
                }
                dao.updateURL(filePath);
                loadTickets();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void onCreateDBfile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Создать файл db");
        chooser.setDialogType(JFileChooser.SAVE_DIALOG);
        chooser.setFileFilter(new FileNameExtensionFilter(".db", "db"));
        int result = chooser.showSaveDialog(null);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".db")) {
                file = new File(file.getAbsolutePath() + ".db");
            }

            try {
                if (!file.createNewFile()) {
                    System.out.println("Файл уже существует");
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    private void onCreate_ticket_btn() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("createTicket.fxml"));
        Parent root = loader.load();
        Slave_Controller controller = loader.getController();

        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initOwner(ticket_num_info.getScene().getWindow()); // костыль -_-
        stage.setTitle("Создать тикет");
        stage.setScene(new Scene(root));
        stage.setResizable(false);
        stage.showAndWait();

        if (controller.getLogin() == null || controller.getTicket() == null) {
            return;
        }
        String login   = controller.getLogin().trim();
        String message = controller.getTicket();
        if (login.isEmpty() || message.isBlank()) {
            return;
        }
        if (dao == null || !dao.isOpen()) {
            System.err.println("DAO не открыт");
            return;
        }

        try {
            Ticket t = new Ticket(login, message);
            dao.insert(t);
            loadTickets();
            TicketsList.getSelectionModel().select(t);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void down_pr() throws SQLException {
        selected_ticket.SetPriority(selected_ticket.GetPriority()-1);
        pr_label.setText("Приоритет: "+selected_ticket.GetPriority());
        dao.update(selected_ticket);
    }

    private void up_pr() throws SQLException {
        selected_ticket.SetPriority(selected_ticket.GetPriority()+1);
        pr_label.setText("Приоритет: "+selected_ticket.GetPriority());
        dao.update(selected_ticket);
    }

    private void onswitch_status() throws SQLException {
        if (selected_ticket.GetStatus()){
            selected_ticket.SetStatus(false);
            status_label.setText("Закрыт");
            dao.update(selected_ticket);
        } else {
            selected_ticket.SetStatus(true);
            status_label.setText("Открыт");
            dao.update(selected_ticket);
        }
    }

    private void onsend_btn() {
        if (selected_ticket == null) {
            return;
        }
        String txt2 = send_text.getText();
        if (txt2 == null || txt2.isBlank()) {
            return;
        }
        String[] txt  = selected_ticket.GetText();
        if (txt == null) {
            txt = new String[0];
        }

        String[] txt3 = Arrays.copyOf(txt, txt.length + 1);
        txt3[txt3.length - 1] = txt2 + ";;;" + (admin_chkbx.isSelected() ? "ADMIN" : "USER");
        selected_ticket.SetText(txt3);
        try {
            dao.update(selected_ticket);
            loadTickets();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        send_text.clear();

        //костыль
        txt_field.getChildren().clear();
        if (selected_ticket.GetText() != null) {
            for (String entry : selected_ticket.GetText()) {
                String[] temp = entry.split(";;;", 2);
                String role = (temp.length > 1) ? temp[1] : "USER";
                String body = temp[0];
                if ("USER".equals(role)) {
                    temp_txt = new Text(selected_ticket.GetUser() + ": ");
                } else {
                    temp_txt = new Text("ADMIN: ");
                }
                txt_field.getChildren().add(temp_txt);
                txt_field.getChildren().add(new Text(body + "\n"));
            }
        }
        ticket_num_info.setText("Тикет #" + selected_ticket.GetId());
        user_info.setText("Пользователь: " +selected_ticket.GetUser());
        creation_date_info.setText("Создан: " +selected_ticket.GetCreationDate().toString());
        pr_label.setText("Приоритет: "+selected_ticket.GetPriority());
        if (selected_ticket.GetStatus()){
            status_label.setText("Открыт");
        } else {
            status_label.setText("Закрыт");
        }
    }
}
