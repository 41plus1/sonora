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

public class CreatePlaylistDialog extends BaseDialog {
    private Runnable onPlaylistCreated;
    private File selectedCoverFile;

    @FXML private TextField playlistNameField;
    @FXML private TextArea descriptionField;
    @FXML private DatePicker releaseDatePicker;

    @FXML private Button selectImageButton;
    @FXML private TextField fileNameField;

    @FXML private Button saveButton;
    @FXML private Button cancelButton;

    public CreatePlaylistDialog() {
        super("/ui/dialog/CreatePlaylistDialog.fxml", "Create New Playlist");
    }

    public void setOnPlaylistCreated(Runnable callback) {
        this.onPlaylistCreated = callback;
    }

    @Override
    protected void setButtonActions() {
        saveButton.setOnAction(event -> handleSave());
        cancelButton.setOnAction(event -> handleCancel());
        selectImageButton.setOnAction(event -> handleBrowseImage());
    }

    private void handleBrowseImage() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Playlist Cover");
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
        String name = playlistNameField.getText().trim();

        if (name.isEmpty()) {
            showAlert("Validation Error", "Playlist name is required");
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
            String name = playlistNameField.getText().trim();
            String description = descriptionField.getText().trim();
            LocalDate releaseDate = releaseDatePicker.getValue();

            User currentUser = UserSession.getInstance().getCurrentUser();

            UserFeatureProxy.getInstance().createPlaylist(name, description, selectedCoverFile, releaseDate, currentUser);

            showAlert("Success", "Playlist '" + name + "' created successfully!");

            if (onPlaylistCreated != null) {
                onPlaylistCreated.run();
            }

            Main.getInstance().reloadCurrentScreen();

        } catch (FeatureAccessException e) {
            showAlert("Premium", e.getMessage());
        } catch (Exception e) {
            showAlert("Error", "Failed to create playlist: " + e.getMessage());
            e.printStackTrace();
        }
    }
}