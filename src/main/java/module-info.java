module org.example.demo1 {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.demo1 to javafx.fxml, javafx.base, javafx.graphics;
    exports org.example.demo1;
}