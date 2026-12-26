package org.example.demo1;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.demo1.dao.Database;

import java.io.IOException;
import java.net.URL;

public class HelloApplication extends Application {
    @Override
    public void init() {
        Database.initialize();
    }

    @Override
    public void start(Stage stage) throws IOException {
        URL mainViewUrl = View.MAIN.resourceUrl();
        if (mainViewUrl == null) {
            throw new IllegalStateException("Không tìm thấy file FXML: " + View.MAIN.fxmlFileName());
        }
        FXMLLoader fxmlLoader = new FXMLLoader(mainViewUrl);
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.show();
    }
}
