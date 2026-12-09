package org.example.demo1;

import javafx.event.ActionEvent;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public abstract class BaseController {
    protected Stage stage;
    protected Scene scene;
    protected Parent root;

    public abstract void switchToScene(ActionEvent event) throws IOException;
}
