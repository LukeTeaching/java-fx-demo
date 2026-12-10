package org.example.demo1;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;

public class ResponsiveController extends BaseController {
    @FXML private TextField txtId, txtName;
    @FXML private ListView<String> lvStudents;
    @FXML private TableView<Student> tblStudent;
    @FXML private TableColumn<Student, String> colId;
    @FXML private TableColumn<Student, String> colName;

    @FXML
    protected void initialize(){
        // 1. Link columns to Student getter names (e.g., "id" -> getId())
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));

        ObservableList<Student> data = FXCollections.observableArrayList(
                new Student("001", "Luke"),
                new Student ("002", "Loc")
        );
        tblStudent.setItems(data);

    }
    @FXML
    protected void handleTableClick(){
        Student selectedItem = tblStudent.getSelectionModel().getSelectedItem();
        txtId.setText(selectedItem.getId());
        txtName.setText(selectedItem.getName());
    }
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

        tblStudent.getItems().add(new Student(txtId.getText(), txtName.getText()));
        txtId.clear();
        txtName.clear();
    }

    @FXML
    protected void handleDelete() {
        int selectedIndex = tblStudent.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation");
            alert.setHeaderText(null);
            alert.setContentText("Are you sure you want to delete student with id: " + tblStudent.getItems().get(selectedIndex).getId() + "?");
            alert.showAndWait();
            if (alert.getResult() == ButtonType.OK) {
                tblStudent.getItems().remove(selectedIndex);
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
