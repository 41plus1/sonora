package com.sonora.ui.slot;

import com.sonora.controller.Main;
import com.sonora.controller.UserSession;
import com.sonora.controller.history.ScreenHistory;
import com.sonora.dao.json.DAOFactory;
import com.sonora.model.collection.Album;
import com.sonora.model.collection.ContentCollection;
import com.sonora.model.collection.Playlist;
import com.sonora.model.person.User;
import com.sonora.service.DAOService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.FileChooser;

import java.io.File;

public class TitleSlot extends Slot {
    @FXML private ImageView image;
    @FXML private Label labelName;
    @FXML private Label labelDescription;
    @FXML private TextFlow labelOtherInfos;

    @FXML private MenuButton menuEdit;
    @FXML private MenuItem menuItemPhoto;
    @FXML private MenuItem menuItemName;
    @FXML private MenuItem menuItemDescription;

    private final Object titleInfo;

    public TitleSlot(int infoId) {
        super("/ui/slot/TitleSlot.fxml");

        String type = ScreenHistory.getCurrentScreen().getType();

        if (type.equals("user")) {
            titleInfo = DAOFactory.getUserRepository().findById(infoId).orElse(null);
        }
        else if (type.equals("playlist")) {
            titleInfo = DAOFactory.getPlaylistRepository().findById(infoId).orElse(null);
        }
        else {
            titleInfo = DAOFactory.getAlbumRepository().findById(infoId).orElse(null);
        }

        this.setInfos();
        this.setButtons();
    }

    @Override
    public void setInfos() {
        labelName.setText("");
        labelDescription.setText("");
        labelOtherInfos.getChildren().clear();

        String coverUrl = null;

        //name, description, release date, total duration
        if (titleInfo instanceof User user) {
            labelName.setText(user.getUsername());

            coverUrl = user.getPhoto();

            menuItemDescription.setVisible(false);
            menuItemName.setVisible(false);
        }
        else if (titleInfo instanceof ContentCollection contentCollection) {
            labelName.setText(contentCollection.getName());
            labelDescription.setText(contentCollection.getDescription());

            //release data
            String formattedDate = contentCollection.getReleaseDate().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            Text dateText = new Text(formattedDate);
            dateText.getStyleClass().add("text-primary-14");
            labelOtherInfos.getChildren().add(dateText);

            //separator 1
            Text separator1 = new Text(" • ");
            separator1.getStyleClass().add("text-separator");
            labelOtherInfos.getChildren().add(separator1);

            //total time
            int totalSeconds = contentCollection.getTotalDuration();
            int minutes = totalSeconds / 60;
            int seconds = totalSeconds % 60;

            Text durationText = new Text(String.format("%d min %02d s", minutes, seconds));
            durationText.getStyleClass().add("text-primary-14");
            labelOtherInfos.getChildren().add(durationText);

            //separator 2
            Text separator2 = new Text(" • ");
            separator2.getStyleClass().add("text-separator");
            labelOtherInfos.getChildren().add(separator2);

            coverUrl = contentCollection.getCover();
        }

        //edit button
        Integer currentUserId = UserSession.getInstance().getCurrentUser().getId();
        boolean canEdit = false;

        if (titleInfo instanceof User user) {
            canEdit = user.getId() == currentUserId;
        }
        else if (titleInfo instanceof ContentCollection contentCollection) {
            canEdit = contentCollection.getUserIds().contains(currentUserId);
        }

        menuEdit.setVisible(canEdit);
        menuEdit.setManaged(canEdit);

        //cover
        if (coverUrl != null && !coverUrl.trim().isEmpty()) {
            try {
                File file = new File(coverUrl);
                if (file.exists()) {
                    image.setImage(new javafx.scene.image.Image(file.toURI().toString(), true));
                } else {
                    image.setImage(new javafx.scene.image.Image("/ui/images/placeHolder.png"));
                }
            } catch (Exception e) {
                System.err.println("Error loading local image: " + coverUrl);
                image.setImage(new javafx.scene.image.Image("/ui/images/placeHolder.png"));
            }
        }
    }

    @Override
    public void setButtons() {
        //change name
        menuItemName.setOnAction(e -> {
            if (titleInfo instanceof ContentCollection contentCollection) {
                TextInputDialog dialog = new TextInputDialog(contentCollection.getName());
                customizeDialog(dialog);

                dialog.setTitle("Edit Name");
                dialog.setHeaderText("Change the name");
                dialog.setContentText("Enter new name:");

                dialog.showAndWait().ifPresent(newName -> {
                    if (!newName.trim().isEmpty()) {
                        contentCollection.setName(newName);

                        DAOService.getInstance().updateEntity(titleInfo);

                        refreshUI();
                    }
                });
            }
        });

        //change description
        menuItemDescription.setOnAction(e -> {
            if (titleInfo instanceof ContentCollection contentCollection) {
                TextInputDialog dialog = new TextInputDialog(contentCollection.getDescription());
                customizeDialog(dialog);

                dialog.setTitle("Edit Description");
                dialog.setHeaderText("Change the description");
                dialog.setContentText("Enter new description:");

                dialog.showAndWait().ifPresent(newDesc -> {
                    contentCollection.setDescription(newDesc);
                    DAOService.getInstance().updateEntity(titleInfo);
                    refreshUI();
                });
            }
        });

        //change photo
        menuItemPhoto.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Select New Image");
            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
            );

            File selectedFile = chooser.showOpenDialog(image.getScene().getWindow());

            if (selectedFile != null) {
                try {
                    DAOService.getInstance().updateImageWithFile(titleInfo, selectedFile);

                    refreshUI();
                } catch (Exception ex) {
                    showErrorAlert("Failed to update image: " + ex.getMessage());
                    ex.printStackTrace();
                }
            }
        });

        //other infos buttons
        if (titleInfo instanceof ContentCollection contentCollection) {
            //users
            for (int i = 0; i < contentCollection.getUserIds().size(); i++) {
                int userId = contentCollection.getUserIds().get(i);
                User user = DAOFactory.getUserRepository().findById(userId).orElse(null);

                if (user != null) {
                    String name = user.getUsername();
                    Text linkLabel = new Text(name);

                    linkLabel.getStyleClass().addAll("link-label", "text-bold-14");

                    linkLabel.setOnMouseClicked(event -> {
                        Main.getInstance().changeScreen("user", userId, "", true);
                    });

                    labelOtherInfos.getChildren().add(linkLabel);

                    if (i < contentCollection.getUserIds().size() - 1) {
                        Text separator = new Text(", ");
                        separator.getStyleClass().add("text-separator");
                        labelOtherInfos.getChildren().add(separator);
                    }
                }
            }
        }
    }

    private void refreshUI() {
        Main.getInstance().reloadCurrentScreen();
        Main.getInstance().getSideBar().reloadCollections();
    }

    private void customizeDialog(Dialog<?> dialog) {
        DialogPane dialogPane = dialog.getDialogPane();

        dialogPane.setGraphic(null);
        dialogPane.getStyleClass().add("dialog-pane");

        com.sonora.ui.theme.ThemeManager.getInstance().setupThemedComponent(dialogPane);
    }

    private void showErrorAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        customizeDialog(alert);
        alert.setTitle("Image Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}