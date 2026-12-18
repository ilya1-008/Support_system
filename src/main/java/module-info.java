module net.iot_systems.support_system {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires eu.hansolo.tilesfx;
    requires java.desktop;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens net.iot_systems.support_system to javafx.fxml;
    exports net.iot_systems.support_system;
}

