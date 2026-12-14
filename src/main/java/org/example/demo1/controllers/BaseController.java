package org.example.demo1.controllers;

import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import org.example.demo1.HelloApplication;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.function.Consumer;

public abstract class BaseController {

    /**
     * Chuyển Scene đơn thuần (không cần truyền dữ liệu sang Controller đích).
     */
    protected void switchScene(Event event, String fxmlFileName) {
        switchScene(event, fxmlFileName, null);
    }

    /**
     * Chuyển Scene và cho phép cấu hình Controller đích thông qua Callback trước khi hiển thị.
     *
     * @param event          Sự kiện kích hoạt (ActionEvent, MouseEvent,...)
     * @param fxmlFileName   Tên file FXML nằm cùng package với HelloApplication
     * @param controllerInit Hàm callback nhận Controller đích để truyền tham số (có thể null)
     * @param <T>            Kiểu dữ liệu của Controller đích
     */
    protected <T> void switchScene(Event event, String fxmlFileName, Consumer<T> controllerInit) {
        try {
            URL resourceUrl = HelloApplication.class.getResource(fxmlFileName);
            if (resourceUrl == null) {
                throw new IllegalArgumentException("Không tìm thấy file FXML: " + fxmlFileName);
            }

            FXMLLoader loader = new FXMLLoader(resourceUrl);
            Parent root = loader.load();

            if (controllerInit != null) {
                T destinationController = loader.getController();
                controllerInit.accept(destinationController);
            }

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene currentScene = stage.getScene();

            if (currentScene == null) {
                stage.setScene(new Scene(root));
            } else {
                // Giữ nguyên kích thước cửa sổ hiện tại người dùng đang kéo giãn
                currentScene.setRoot(root);
            }
            stage.show();

        } catch (IOException | IllegalArgumentException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Lỗi chuyển màn hình", "Không thể tải giao diện: " + fxmlFileName);
        }
    }

    protected void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    protected boolean showConfirmation(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
}