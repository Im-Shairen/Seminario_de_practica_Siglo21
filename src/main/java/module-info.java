module com.example.seminario_de_practica {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires java.sql;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;

    opens com.example.seminario_de_practica.controllers to javafx.fxml;
    opens com.example.seminario_de_practica to javafx.fxml;
    exports com.example.seminario_de_practica;
}