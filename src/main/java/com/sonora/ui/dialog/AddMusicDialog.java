package com.sonora.ui.dialog;

import com.sonora.controller.Main;
import com.sonora.controller.UserSession;
import com.sonora.dao.json.DAOFactory;
import com.sonora.model.collection.Album;
import com.sonora.model.media.Music;
import com.sonora.model.person.User;
import com.sonora.service.FeatureAccessException;
import com.sonora.service.UserFeatureProxy;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import java.io.File;
import java.util.*;

public class AddMusicDialog extends BaseDialog {
    private Album album;
    private Runnable onMusicAdded;

    @FXML private TextField musicNameField;
    @FXML private TextField userNamesField;
    @FXML private Label albumNameLabel;
    @FXML private TextField filePathField;

    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    @FXML private Button browseButton;

    private File selectedFile;
    private int detectedDuration = 0;

    public AddMusicDialog() {
        super("/ui/dialog/AddMusicDialog.fxml", "Add New Music");
    }

    public void setAlbumContext(Album album) {
        this.album = album;
        if (albumNameLabel != null && album != null) {
            albumNameLabel.setText(album.getName());
        }
    }

    public void setOnMusicAdded(Runnable callback) {
        this.onMusicAdded = callback;
    }

    @Override
    protected void setButtonActions() {
        saveButton.setOnAction(e -> handleSave());
        cancelButton.setOnAction(e -> handleCancel());
        browseButton.setOnAction(e -> handleBrowse());
    }

    @Override
    protected boolean validateFields() {
        String musicName = musicNameField.getText().trim();

        if (musicName.isEmpty()) {
            showAlert("Validation Error", "Music name is required");
            return false;
        }

        if (musicName.length() > 150) {
            showAlert("Validation Error", "Music name must be 150 characters or less");
            return false;
        }

        if (!musicName.matches("^[a-zA-Z0-9\\s\\-_.()&]+$")) {
            showAlert("Validation Error", "Music name contains invalid characters");
            return false;
        }

        if (selectedFile == null) {
            showAlert("Validation Error", "Please select an audio file");
            return false;
        }

        if (album == null) {
            showAlert("Validation Error", "Album context is missing");
            return false;
        }

        User currentUser = UserSession.getInstance().getCurrentUser();
        if (!UserFeatureProxy.getInstance().canAddMusicToAlbum(currentUser, album)) {
            showAlert("Premium", "Free: limite de musicas por album atingido (" + UserFeatureProxy.MAX_FREE_SONGS_PER_ALBUM + ").");
            return false;
        }

        if (musicExistsInAlbum(musicName)) {
            showAlert("Validation Error", "A music with this name already exists in the album");
            return false;
        }

        if (resolveUserIdsByName(userNamesField.getText()).isEmpty()) {
            return false;
        }

        return true;
    }

    @Override
    protected void saveData() {
        try {
            if (Main.getInstance().getPlayerBar()
                    .getPlayer()
                    .isPlayingThisQueue(album.getMediaIds())) {
                Main.getInstance().getPlayerBar().fullReset();
            }

            List<Integer> userIds = resolveUserIdsByName(userNamesField.getText());
            String name = musicNameField.getText().trim();
            User currentUser = UserSession.getInstance().getCurrentUser();

            UserFeatureProxy.getInstance().addMusicToAlbum(name, selectedFile, detectedDuration, userIds, album, currentUser);

            showAlert("Success", "Music added successfully!");

            if (onMusicAdded != null) {
                onMusicAdded.run();
            }

            Main.getInstance().reloadCurrentScreen();

        } catch (FeatureAccessException e) {
            showAlert("Premium", e.getMessage());
        } catch (Exception e) {
            showAlert("Error", "Failed to save music: " + e.getMessage());
        }
    }

    private void handleBrowse() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Audio Files", "*.mp3", "*.wav")
        );

        File file = chooser.showOpenDialog(stage);
        if (file == null) return;

        selectedFile = file;
        filePathField.setText(file.getName());

        saveButton.setDisable(true);
        saveButton.setText("Analyzing...");

        try {
            javafx.scene.media.Media media = new javafx.scene.media.Media(file.toURI().toString());
            javafx.scene.media.MediaPlayer temp = new javafx.scene.media.MediaPlayer(media);

            temp.setOnReady(() -> {
                detectedDuration = (int) media.getDuration().toSeconds();
                saveButton.setDisable(false);
                saveButton.setText("Save");
                temp.dispose();
            });
        } catch (Exception e) {
            saveButton.setDisable(false);
            saveButton.setText("Save");
        }
    }

    private boolean musicExistsInAlbum(String name) {
        if (album.getMediaIds() == null) return false;

        return DAOFactory.getMusicRepository().findAll().stream()
                .filter(m -> album.getMediaIds().contains(m.getId()))
                .anyMatch(m -> m.getName().equalsIgnoreCase(name));
    }

    private List<Integer> resolveUserIdsByName(String text) {
        List<String> names = Arrays.stream(text.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .toList();

        List<Integer> ids = new ArrayList<>();
        List<String> missing = new ArrayList<>();

        for (String name : names) {
            Optional<User> user = DAOFactory.getUserRepository().findAll().stream()
                    .filter(u -> u.getUsername().equalsIgnoreCase(name))
                    .findFirst();

            if (user.isPresent()) {
                ids.add(user.get().getId());
            } else {
                missing.add(name);
            }
        }

        if (!missing.isEmpty()) {
            showAlert("Validation Error", "Users not found: " + String.join(", ", missing));
            return new ArrayList<>();
        }

        return ids;
    }
}
