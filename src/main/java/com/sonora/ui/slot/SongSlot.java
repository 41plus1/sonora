package com.sonora.ui.slot;

import com.sonora.controller.Main;
import com.sonora.controller.UserSession;
import com.sonora.controller.history.ScreenHistory;
import com.sonora.dao.json.*;
import com.sonora.model.collection.Album;
import com.sonora.model.collection.Playlist;
import com.sonora.model.media.Music;
import com.sonora.model.person.User;
import com.sonora.service.DAOService;
import com.sonora.ui.bar.PlayerBar;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import java.util.List;

public class SongSlot extends Slot {
    @FXML private Button songButton;
    @FXML private ImageView songPhoto;
    @FXML private TextFlow songUsers;
    @FXML private Label songName;
    @FXML private Label songDuration;

    @FXML private MenuButton songOptions;
    @FXML private Menu menuAddPlaylist;
    @FXML private Menu menuRemovePlaylist;
    @FXML private MenuItem menuDeleteSong;

    private final Music music;

    public SongSlot(int infoId) {
        super("/ui/slot/SongSlot.fxml");

        this.music = DAOFactory.getMusicRepository().findById(infoId).orElse(null);

        this.setInfos();
        this.setButtons();
    }

    @Override
    public void setInfos() {
        if (music != null) {
            songName.setText(music.getName());
            songDuration.setText(formatDuration(music.getDuration()));

            //cover
            try {
                int albumId = music.getAlbumId();
                Album album = DAOFactory.getAlbumRepository().findById(albumId).orElse(null);

                if (album != null) {
                    String coverPath = album.getCover();

                    if (coverPath != null && !coverPath.trim().isEmpty()) {
                        java.io.File file = new java.io.File(coverPath);
                        if (file.exists()) {
                            songPhoto.setImage(new javafx.scene.image.Image(file.toURI().toString(), true));
                        } else {
                            songPhoto.setImage(new javafx.scene.image.Image("/ui/images/placeHolder.png"));
                        }
                    } else {
                        songPhoto.setImage(new javafx.scene.image.Image("/ui/images/placeHolder.png"));
                    }
                }
            } catch (Exception e) {
                System.err.println("Error on loading " + music.getName() + " local cover");
                songPhoto.setImage(new javafx.scene.image.Image("/ui/images/placeHolder.png"));
            }
        }
    }

    @Override
    public void setButtons() {
        int currentUserId = UserSession.getInstance().getCurrentUser().getId();
        int currentScreenId = ScreenHistory.getCurrentScreen().getId();
        String currentScreenType = ScreenHistory.getCurrentScreen().getType();
        PlayerBar playerBar = Main.getInstance().getPlayerBar();

        //play music
        songPhoto.setOnMouseClicked(event -> {
            String screenType = ScreenHistory.getCurrentScreen().getType();

            List<Integer> queueIds;

            if (screenType.equals("playlist")) {
                queueIds = DAOFactory.getPlaylistRepository().findById(ScreenHistory.getCurrentScreen().getId()).orElse(null).getMediaIds();
            }
            else {
                queueIds = DAOFactory.getAlbumRepository().findById(music.getAlbumId()).orElse(null).getMediaIds();
            }

            if (queueIds != null) {
                Main.getInstance().getPlayerBar().playNewQueue(queueIds, music.getId());
            }
        });

        //song other infos
        songUsers.getChildren().clear();
        songUsers.setTextAlignment(javafx.scene.text.TextAlignment.LEFT);
        songUsers.setMaxHeight(18);
        songUsers.setPrefHeight(18);
        songUsers.setClip(new javafx.scene.shape.Rectangle(1000, 18));

        //song album name if not in album screen
        if (currentScreenType.equals("playlist") || currentScreenType.equals("search")) {
            int albumId = music.getAlbumId();
            Album album = DAOFactory.getAlbumRepository().findById(albumId).orElse(null);
            if (album != null) {
                Text albumText = new Text(album.getName());
                albumText.getStyleClass().add("link-label");

                albumText.setOnMouseClicked(event -> {
                    Main.getInstance().changeScreen("album", albumId, "", true);
                });
                songUsers.getChildren().add(albumText);

                Text separator = new Text(" • ");
                separator.getStyleClass().add("text-separator");
                songUsers.getChildren().add(separator);
            }
        }

        //song users
        if (music != null && music.getUserIds() != null) {
            for (int i = 0; i < music.getUserIds().size(); i++) {
                int userId = music.getUserIds().get(i);
                User user = DAOFactory.getUserRepository().findById(userId).orElse(null);

                if (user != null) {
                    String name = user.getUsername();
                    if (name.length() > 18) {
                        name = name.substring(0, 16) + "...";
                    }

                    if (i < music.getUserIds().size() - 1) {
                        name += ", ";
                    }

                    Text linkLabel = new Text(name);
                    linkLabel.getStyleClass().add("link-label");

                    linkLabel.setOnMouseClicked(event -> {
                        Main.getInstance().changeScreen("user", userId, "", true);
                    });

                    songUsers.getChildren().add(linkLabel);
                }
            }
        }

        //song options
        menuAddPlaylist.getItems().clear();
        menuRemovePlaylist.getItems().clear();

        //add/remove to/from playlist
        List<Playlist> userPlaylists = DAOFactory.getPlaylistRepository().findAll().stream()
                .filter(p -> p.getUserIds().contains(currentUserId))
                .toList();

        for (Playlist playlist : userPlaylists) {
            //add
            if (!playlist.getMediaIds().contains(music.getId())) {
                MenuItem item = new MenuItem(playlist.getName());
                item.setOnAction(e -> {
                    if (playerBar.getPlayer().isPlayingThisQueue(playlist.getMediaIds())) {
                        playerBar.fullReset();
                    }

                    playlist.addMedia(music.getId());
                    music.addPlaylist(playlist.getId());

                    DAOService.getInstance().updateEntity(playlist);
                    DAOService.getInstance().updateEntity(music);

                    if (currentScreenId == playlist.getId() && currentScreenType.equals("playlist")) { Main.getInstance().reloadCurrentScreen(); }
                    else { this.setButtons(); }
                });
                menuAddPlaylist.getItems().add(item);
            }

            //remove
            if (playlist.getMediaIds().contains(music.getId())) {
                MenuItem item = new MenuItem(playlist.getName());
                item.setOnAction(e -> {
                    if (playerBar.getPlayer().isPlayingThisQueue(playlist.getMediaIds())) {
                        playerBar.fullReset();
                    }

                    playlist.removeMedia(music.getId());
                    music.removePlaylist(playlist.getId());

                    DAOService.getInstance().updateEntity(playlist);
                    DAOService.getInstance().updateEntity(music);

                    if (currentScreenId == playlist.getId() && currentScreenType.equals("playlist")) { Main.getInstance().reloadCurrentScreen(); }
                    else { this.setButtons(); }
                });
                menuRemovePlaylist.getItems().add(item);
            }
        }

        //delete
        Album songAlbum = DAOFactory.getAlbumRepository().findById(music.getAlbumId()).orElse(null);
        boolean isAlbumOwner = (songAlbum != null) && (songAlbum.getUserIds().contains(currentUserId));
        boolean isAtCorrectAlbum = currentScreenType.equals("album") && currentScreenId == music.getAlbumId();
        boolean canDelete = isAlbumOwner && isAtCorrectAlbum;
        menuDeleteSong.setVisible(canDelete);

        menuDeleteSong.setOnAction(e -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Delete Music");
            confirm.setHeaderText("Are you sure?");
            confirm.setContentText("This will permanently delete the file and all its records.");

            customizeDialog(confirm);

            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    DAOService.getInstance().deleteMusic(music);

                    Main.getInstance().reloadCurrentScreen();
                }
            });
        });

        //current song playing
        var player = playerBar.getPlayer();

        Runnable updateStyle = () -> {
            Music playingNow = (Music) player.getCurrentMedia();
            if (playingNow != null && playingNow.getId() == music.getId()) {
                if (!songName.getStyleClass().contains("song-playing-label")) {
                    songName.getStyleClass().add("song-playing-label");
                }
            } else {
                songName.getStyleClass().remove("song-playing-label");
            }
        };

        player.getCurrentMediaProperty().addListener((obs, oldMedia, newMedia) -> {
            javafx.application.Platform.runLater(updateStyle);
        });

        updateStyle.run();
    }

    private String formatDuration(int seconds) {
        int mins = seconds / 60;
        int secs = seconds % 60;
        return String.format("%d:%02d", mins, secs);
    }

    private void customizeDialog(Dialog<?> dialog) {
        DialogPane dialogPane = dialog.getDialogPane();

        dialogPane.setGraphic(null);
        dialogPane.getStyleClass().add("dialog-pane");

        com.sonora.ui.theme.ThemeManager.getInstance().setupThemedComponent(dialogPane);
    }
}