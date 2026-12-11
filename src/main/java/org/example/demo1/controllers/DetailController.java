package org.example.demo1.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.demo1.HelloApplication;
import org.example.demo1.models.Student;

import java.io.IOException;

public class DetailController extends BaseController {
    @FXML private TextField txtId, txtName;

    public void initData(Student student){
        txtId.setText(student.getId());
        txtName.setText(student.getName());
    }

    @FXML
    public void switchToHomeScene(ActionEvent event) throws IOException {
        root = FXMLLoader.load(HelloApplication.class.getResource("responsive-view.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.setResizable(true);
        stage.show();
    }
}
