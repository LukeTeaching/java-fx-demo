package org.example.demo1;

import java.net.URL;

public enum View {
    MAIN("main-view.fxml"),
    HELLO("hello-view.fxml"),
    STUDENTS("responsive-view.fxml"),
    DETAIL("detail-view.fxml");

    private final String fxmlFileName;

    View(String fxmlFileName) {
        this.fxmlFileName = fxmlFileName;
    }

    public String fxmlFileName() {
        return fxmlFileName;
    }

    public URL resourceUrl() {
        return HelloApplication.class.getResource(fxmlFileName);
    }
}
