package com.sonora.ui.slot;

import com.sonora.controller.Main;
import com.sonora.dao.json.DAOFactory;
import com.sonora.model.collection.Playlist;
import com.sonora.model.person.User;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

public class PlaylistSlot extends Slot {
    @FXML private ImageView playlistPhoto;
    @FXML private Label playlistName;
    @FXML private TextFlow usersBox;
    
    private Playlist playlist;

    public PlaylistSlot(int infoId) {
        super("/ui/slot/PlaylistSlot.fxml");

        this.playlist = DAOFactory.getPlaylistRepository().findById(infoId).orElse(null);

        this.setInfos();
        this.setButtons();
    }

    @Override
    public void setInfos() {
        if (playlist != null) {
            //name
            playlistName.setText(playlist.getName());

            //cover
            String coverPath = playlist.getCover();

            if (coverPath != null && !coverPath.trim().isEmpty()) {
                try {
                    java.io.File file = new java.io.File(coverPath);
                    if (file.exists()) {
                        playlistPhoto.setImage(new javafx.scene.image.Image(file.toURI().toString(), true));
                    } else {
                        playlistPhoto.setImage(new javafx.scene.image.Image("/ui/images/placeHolder.png"));
                    }
                } catch (Exception e) {
                    System.err.println("Error on loading " + playlist.getName() + " local cover");
                    playlistPhoto.setImage(new javafx.scene.image.Image("/ui/images/placeHolder.png"));
                }
            }
        }
    }

    @Override
    public void setButtons() {
        //playlist name button
        playlistName.setOnMouseClicked(event -> {
            Main.getInstance().changeScreen("playlist", playlist.getId(), "", true);
        });

        //playlist photo button
        playlistPhoto.setCursor(Cursor.HAND);
        playlistPhoto.setOnMouseClicked(event -> {
            Main.getInstance().changeScreen("playlist", playlist.getId(), "", true);
        });

        //users names buttons
        usersBox.getChildren().clear();
        usersBox.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        usersBox.setLineSpacing(1.0);

        double maxWidth = 140;
        double maxHeight = 45;
        usersBox.setPrefWidth(maxWidth);
        usersBox.setMaxWidth(maxWidth);
        usersBox.setMaxHeight(maxHeight);
        usersBox.setClip(new javafx.scene.shape.Rectangle(maxWidth, maxHeight));

        if (playlist != null && playlist.getUserIds() != null) {
            for (int i = 0; i < playlist.getUserIds().size(); i++) {
                int userId = playlist.getUserIds().get(i);
                User user = DAOFactory.getUserRepository().findById(userId).orElse(null);
                
                if (user != null) {
                    String name = user.getUsername();

                    if (name.length() > 10) {
                        name = name.substring(0, 8) + "...";
                    }

                    if (i < playlist.getUserIds().size() - 1) {
                        name += ", ";
                    }

                    Text linkLabel = new Text(name);
                    linkLabel.getStyleClass().add("link-label");
                    linkLabel.setStyle("-fx-font-weight: normal;");

                    linkLabel.setOnMouseClicked(event -> {
                        Main.getInstance().changeScreen("user", userId, "", true);
                    });

                    usersBox.getChildren().add(linkLabel);
                }
            }
        }
    }
}