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
import org.example.demo1.View;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.function.Consumer;

public abstract class BaseController {

    /**
     * Tạo FXMLLoader từ tên file FXML, có kiểm tra URL tồn tại.
     */
    protected FXMLLoader createLoader(String fxmlFileName) {
        URL resourceUrl = HelloApplication.class.getResource(fxmlFileName);
        if (resourceUrl == null) {
            throw new IllegalArgumentException("Không tìm thấy file FXML: " + fxmlFileName);
        }
        return new FXMLLoader(resourceUrl);
    }

    /**
     * Tạo FXMLLoader cho một View đã định nghĩa, có kiểm tra URL tồn tại.
     */
    protected FXMLLoader createLoader(View view) {
        return createLoader(view.fxmlFileName());
    }

    /**
     * Tải một View FXML để nhúng vào vùng chứa hiện tại (ví dụ StackPane), hiển thị hộp thoại lỗi nếu thất bại.
     */
    protected Optional<Parent> loadView(View view) {
        try {
            Parent root = createLoader(view).load();
            return Optional.of(root);
        } catch (IOException | IllegalArgumentException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Lỗi tải giao diện", "Không thể tải giao diện: " + view.fxmlFileName());
            return Optional.empty();
        }
    }

    /**
     * Chuyển Scene đơn thuần theo View enum.
     */
    protected void switchScene(Event event, View view) {
        switchScene(event, view.fxmlFileName(), null);
    }

    /**
     * Chuyển Scene theo View enum kèm Callback cấu hình Controller đích.
     */
    protected <T> void switchScene(Event event, View view, Consumer<T> controllerInit) {
        switchScene(event, view.fxmlFileName(), controllerInit);
    }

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
            FXMLLoader loader = createLoader(fxmlFileName);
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