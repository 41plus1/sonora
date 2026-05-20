package com.sonora.ui.dialog;

import com.sonora.controller.Main;
import com.sonora.controller.UserSession;
import com.sonora.model.person.User;
import com.sonora.service.FeatureAccessException;
import com.sonora.service.UserFeatureProxy;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import java.io.File;
import java.time.LocalDate;

public class CreateAlbumDialog extends BaseDialog {
    private Runnable onAlbumCreated;

    @FXML private TextField albumNameField;
    @FXML private TextArea descriptionField;
    @FXML private DatePicker releaseDatePicker;

    @FXML private Button selectImageButton;
    @FXML private TextField fileNameField;

    @FXML private Button saveButton;
    @FXML private Button cancelButton;

    private File selectedCoverFile;

    public CreateAlbumDialog() {
        super("/ui/dialog/CreateAlbumDialog.fxml", "Create New Album");
    }

    public void setOnAlbumCreated(Runnable callback) {
        this.onAlbumCreated = callback;
    }

    @Override
    protected void setButtonActions() {
        saveButton.setOnAction(e -> handleSave());
        cancelButton.setOnAction(e -> handleCancel());
        selectImageButton.setOnAction(e -> handleBrowseImage());
    }

    private void handleBrowseImage() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Album Cover");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );

        File file = chooser.showOpenDialog(stage);
        if (file != null) {
            this.selectedCoverFile = file;
            this.fileNameField.setText(file.getName());
        }
    }

    @Override
    protected boolean validateFields() {
        String name = albumNameField.getText().trim();

        if (name.isEmpty()) {
            showAlert("Validation Error", "Album name is required");
            return false;
        }

        if (releaseDatePicker.getValue() == null) {
            showAlert("Validation Error", "Release date is required");
            return false;
        }

        if (selectedCoverFile == null) {
            showAlert("Validation Error", "Please select a cover image");
            return false;
        }

        return true;
    }

    @Override
    protected void saveData() {
        try {
            String name = albumNameField.getText().trim();
            String description = descriptionField.getText().trim();
            LocalDate releaseDate = releaseDatePicker.getValue();
            User currentUser = UserSession.getInstance().getCurrentUser();

            UserFeatureProxy.getInstance().createAlbum(name, description, selectedCoverFile, releaseDate, currentUser);

            showAlert("Success", "Album '" + name + "' created successfully!");

            if (onAlbumCreated != null) {
                onAlbumCreated.run();
            }

            Main.getInstance().reloadCurrentScreen();

        } catch (FeatureAccessException e) {
            showAlert("Premium", e.getMessage());
        } catch (Exception e) {
            showAlert("Error", "Failed to create album: " + e.getMessage());
        }
    }
}