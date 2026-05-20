package com.sonora.ui.slot;

import com.sonora.controller.Main;
import com.sonora.dao.json.DAOFactory;
import com.sonora.model.collection.Album;
import com.sonora.model.person.User;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

public class AlbumSlot extends Slot {
    @FXML private ImageView albumPhoto;
    @FXML private Label albumName;
    @FXML private TextFlow usersBox;

    private Album album;

    public AlbumSlot(int infoId) {
        super("/ui/slot/AlbumSlot.fxml");

        this.album = DAOFactory.getAlbumRepository().findById(infoId).orElse(null);

        this.setInfos();
        this.setButtons();
    }

    @Override
    public void setInfos() {
        if (album != null) {
            //name
            albumName.setText(album.getName());

            //cover
            String coverPath = album.getCover();

            if (coverPath != null && !coverPath.trim().isEmpty()) {
                try {
                    java.io.File file = new java.io.File(coverPath);
                    if (file.exists()) {
                        albumPhoto.setImage(new javafx.scene.image.Image(file.toURI().toString(), true));
                    } else {
                        albumPhoto.setImage(new javafx.scene.image.Image("/ui/images/placeHolder.png"));
                    }
                } catch (Exception e) {
                    System.err.println("Error on loading " + album.getName() + " local cover");
                    albumPhoto.setImage(new javafx.scene.image.Image("/ui/images/placeHolder.png"));
                }
            }
        }
    }

    @Override
    public void setButtons() {
        //album name button
        albumName.setOnMouseClicked(event -> {
            Main.getInstance().changeScreen("album", album.getId(), "", true);
        });

        //album photo button
        albumPhoto.setCursor(Cursor.HAND);
        albumPhoto.setOnMouseClicked(event -> {
            Main.getInstance().changeScreen("album", album.getId(), "", true);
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

        if (album != null && album.getUserIds() != null) {
            for (int i = 0; i < album.getUserIds().size(); i++) {
                int userId = album.getUserIds().get(i);
                User user = DAOFactory.getUserRepository().findById(userId).orElse(null);

                if (user != null) {
                    String name = user.getUsername();

                    if (name.length() > 10) {
                        name = name.substring(0, 8) + "...";
                    }

                    if (i < album.getUserIds().size() - 1) {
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