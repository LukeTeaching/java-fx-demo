module org.example.demo1 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens org.example.demo1 to javafx.fxml, javafx.base, javafx.graphics;
    exports org.example.demo1;
    exports org.example.demo1.models;
    opens org.example.demo1.models to javafx.base, javafx.fxml, javafx.graphics;
    exports org.example.demo1.controllers;
    opens org.example.demo1.controllers to javafx.base, javafx.fxml, javafx.graphics;
}