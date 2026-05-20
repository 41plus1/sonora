package com.sonora.ui.slot;

import com.sonora.controller.Main;
import com.sonora.dao.json.DAOFactory;
import com.sonora.model.person.User;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;

public class UserSlot extends Slot {
    @FXML private ImageView userPhoto;
    @FXML private Label userName;

    private User user;

    public UserSlot(int infoId) {
        super("/ui/slot/UserSlot.fxml");

        this.user = DAOFactory.getUserRepository().findById(infoId).orElse(null);

        this.setInfos();
        this.setButtons();
    }

    @Override
    public void setInfos() {
        if (user != null) {
            //name
            userName.setText(user.getUsername());

            //photo path
            String coverPath = user.getPhoto();

            if (coverPath != null && !coverPath.trim().isEmpty()) {
                try {
                    java.io.File file = new java.io.File(coverPath);
                    if (file.exists()) {
                        userPhoto.setImage(new javafx.scene.image.Image(file.toURI().toString(), true));
                    } else {
                        userPhoto.setImage(new javafx.scene.image.Image("/ui/images/placeHolder.png"));
                    }
                } catch (Exception e) {
                    System.err.println("Error on loading " + user.getUsername() + " local photo");
                    userPhoto.setImage(new javafx.scene.image.Image("/ui/images/placeHolder.png"));
                }
            }
        }
    }

    @Override
    public void setButtons() {
        //user name button
        userName.setOnMouseClicked(event -> {
            Main.getInstance().changeScreen("user", user.getId(), "", true);
        });

        //user photo button
        userPhoto.setCursor(Cursor.HAND);
        userPhoto.setOnMouseClicked(event -> {
            Main.getInstance().changeScreen("user", user.getId(), "", true);
        });
    }
}

