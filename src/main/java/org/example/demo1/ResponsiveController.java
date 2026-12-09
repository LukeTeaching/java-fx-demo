package org.example.demo1;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class ResponsiveController extends BaseController {
    @FXML private TextField txtId, txtName;
    @FXML private ListView<String> lvStudents;

    @FXML
    protected void handleAdd() {
        if (txtId.getText().isEmpty() || txtName.getText().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Please fill all the fields");
            alert.show();
            return;
        }

        lvStudents.getItems().add(txtId.getText() + " - " +  txtName.getText() );
        txtId.clear();
        txtName.clear();
    }

    @FXML
    protected void handleDelete() {
        int selectedIndex = lvStudents.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation");
            alert.setHeaderText(null);
            alert.setContentText("Are you sure you want to delete student with id: " + lvStudents.getSelectionModel().getSelectedItem() + "?");
            alert.showAndWait();
            if (alert.getResult() == ButtonType.OK) {
                lvStudents.getItems().remove(selectedIndex);
            }
        }
    }

    @Override
    public void switchToScene(ActionEvent event) throws IOException {
        root = FXMLLoader.load(getClass().getResource("hello-view.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }
}
