package com.sonora.ui.dialog;

import com.sonora.ui.theme.ThemeManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.DialogPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

public abstract class BaseDialog {
    protected Stage stage;

    public BaseDialog(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            loader.setController(this);

            Parent root = loader.load();

            ThemeManager.getInstance().setupThemedComponent(root);

            Scene scene = new Scene(root);

            stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(title);
            stage.setScene(scene);
            stage.setResizable(false);
            stage.sizeToScene();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void show() {
        setButtonActions();
        stage.showAndWait();
    }

    protected abstract void setButtonActions();

    @FXML
    protected void handleSave() {
        if (validateFields()) {
            saveData();
            stage.close();
        } else {
            showAlert("Validation Error", "Please fill all obligatory fields.");
        }
    }

    @FXML
    protected void handleCancel() {
        stage.close();
    }

    protected void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.getStyleClass().add("dialog-pane");
        ThemeManager.getInstance().setupThemedComponent(dialogPane);

        alert.showAndWait();
    }

    protected abstract boolean validateFields();
    protected abstract void saveData();
}