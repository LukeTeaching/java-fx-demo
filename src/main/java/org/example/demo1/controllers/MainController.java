package org.example.demo1.controllers;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import org.example.demo1.View;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public class MainController extends BaseController {
    @FXML
    private StackPane spMain;
    @FXML
    private Button btnHello;
    @FXML
    private Button btnManage;

    private final Map<View, Parent> viewCache = new EnumMap<>(View.class);
    private View currentView;

    @FXML
    private void initialize() {
        Objects.requireNonNull(spMain, "fx:id=\"spMain\" was not injected from main-view.fxml");
        Objects.requireNonNull(btnHello, "fx:id=\"btnHello\" was not injected from main-view.fxml");
        Objects.requireNonNull(btnManage, "fx:id=\"btnManage\" was not injected from main-view.fxml");
    }

    @FXML
    public void handleShowHello() {
        showView(View.HELLO);
    }

    @FXML
    public void handleShowStudents() {
        showView(View.STUDENTS);
    }

    private void showView(View view) {
        if (view == currentView) {
            return;
        }

        Parent content = viewCache.get(view);
        if (content == null) {
            var loaded = loadView(view);
            if (loaded.isEmpty()) {
                return;
            }
            content = loaded.get();
            viewCache.put(view, content);
        }

        // Replaces the current view cleanly
        spMain.getChildren().setAll(content);
        currentView = view;
        btnHello.setDisable(view == View.HELLO);
        btnManage.setDisable(view == View.STUDENTS);
    }
}
