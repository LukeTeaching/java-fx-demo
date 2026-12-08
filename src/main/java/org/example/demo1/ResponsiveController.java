package org.example.demo1;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

public class ResponsiveController {
    @FXML private TextField txtId, txtName;
    @FXML private ListView<String> lvStudents;

    @FXML
    protected void handleAdd() {
        if (txtId.getText().isEmpty() || txtName.getText().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Error");
            alert.setHeaderText(null);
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
            lvStudents.getItems().remove(selectedIndex);
        }
    }
}
