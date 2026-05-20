package com.sonora.ui.bar;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

public abstract class Bar {
    private Parent root;

    public Bar(String path) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
            loader.setController(this);
            this.root = loader.load();
        } catch (Exception e) {
            e.printStackTrace();
        }

        this.setInfos();
        this.setButtons();
    }

    public abstract void setInfos();

    public abstract void setButtons();

    public Parent getRoot() {
        return root;
    }
}
