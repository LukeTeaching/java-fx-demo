package org.example.demo1.models;

import javafx.beans.property.SimpleStringProperty;

public class Student {
    private final SimpleStringProperty id;
    private final SimpleStringProperty name;



    public Student(String id, String name){
        this.id = new SimpleStringProperty(id);
        this.name = new SimpleStringProperty(name);
    }

    // Standard getters (required by PropertyValueFactory)
    public String getId() {
        return id.get();
    }
    public String getName() {
        return name.get();
    }

    // Property getters (optional, useful for data binding)
    public SimpleStringProperty idProperty(){
        return id;
    }

    public SimpleStringProperty nameProperty(){
        return name;
    }

}
