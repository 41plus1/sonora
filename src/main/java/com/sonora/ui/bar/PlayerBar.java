package com.sonora.ui.bar;

import com.sonora.controller.Main;
import com.sonora.controller.UserSession;
import com.sonora.dao.json.DAOFactory;
import com.sonora.model.collection.Album;
import com.sonora.model.media.Music;
import com.sonora.model.person.User;
import com.sonora.model.player.MusicPlayer;
import com.sonora.service.UserFeatureProxy;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.util.Duration;
import java.util.List;
import java.util.Locale;

public class PlayerBar extends Bar {
    @FXML private ImageView songPhoto;
    @FXML private Label songName, currentTimeLabel, totalTimeLabel;
    @FXML private TextFlow albumName, songUsers;
    @FXML private Slider songProgress, volumeSlider;
    @FXML private Button prevButton, playPauseButton, nextButton, volumeButton, loopButton, shuffleButton;

    private MusicPlayer player;
    private double lastVolume = 50;
    private Timeline progressTimeline;
    private final String PLACEHOLDER_PATH = "/ui/images/placeHolder.png";

    public PlayerBar() {
        super("/ui/bar/PlayerBar.fxml");
    }

    @Override
    public void setInfos() {
        //music player
        this.player = new MusicPlayer(0, false, false);

        //css classes and adjustments
        playPauseButton.getStyleClass().add("button-play-main");
        prevButton.getStyleClass().add("button-player");
        nextButton.getStyleClass().add("button-player");

        volumeButton.getStyleClass().add("button-player");

        songPhoto.getStyleClass().add("player-photo");
        songProgress.getStyleClass().add("interactive-slider");
        volumeSlider.getStyleClass().add("interactive-slider");

        loopButton.getStyleClass().add("player-button-inactive");
        shuffleButton.getStyleClass().add("player-button-inactive");

        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            updateSliderColor(volumeSlider, newVal.doubleValue());
        });

        songProgress.valueProperty().addListener((obs, oldVal, newVal) -> {
            updateSliderColor(songProgress, newVal.doubleValue());
        });

        double size = 48;
        songPhoto.setFitWidth(size);
        songPhoto.setFitHeight(size);
        songPhoto.setPreserveRatio(false);

        Rectangle clip = new Rectangle(size, size);
        clip.setArcWidth(15);
        clip.setArcHeight(15);
        songPhoto.setClip(clip);

        HBox.setMargin(songPhoto, new Insets(0, 10, 0, 20));

        //song timeline
        progressTimeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            if (player.isPlaying() && player.getCurrentMedia() != null && !songProgress.isPressed()) {
                int time = player.getCurrentTimeInSeconds();

                if (time >= player.getCurrentMedia().getDuration()) {
                    handleNext();
                } else {
                    this.player.setCurrentTime(time);
                    this.songProgress.setValue(time);
                    this.currentTimeLabel.setText(formatTime(time));
                }
            }
        }));
        progressTimeline.setCycleCount(Timeline.INDEFINITE);

        //refreshing UI
        refreshUI();
        updateLoopUI();
        updateShuffleUI();
        updateVolumeUI(player.getVolume());
        updatePremiumControls();
    }

    private void handleNext() {
        player.next();

        //refreshing UI
        refreshUI();

        if (player.isPlaying()) progressTimeline.play();
    }

    private void handlePrevious() {
        if (player.getCurrentMedia() == null) return;

        if (player.getCurrentTimeInSeconds() > 5) {
            player.seek(0);
            updateProgressUI(0);
        }
        else {
            player.previous();

            refreshUI();
        }

        if (player.isPlaying()) progressTimeline.play();
    }

    private void refreshUI() {
        Music music = player.getCurrentMedia();
        if (music == null) {
            songName.setText("Nothing Playing");
            songPhoto.setImage(new javafx.scene.image.Image(PLACEHOLDER_PATH));
            albumName.getChildren().clear();
            songUsers.getChildren().clear();
            updateProgressUI(0);
            totalTimeLabel.setText("0:00");
            updatePlayPauseButton();
            progressTimeline.stop();
            return;
        }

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
                        songPhoto.setImage(new javafx.scene.image.Image(PLACEHOLDER_PATH));
                    }
                } else {
                    songPhoto.setImage(new javafx.scene.image.Image(PLACEHOLDER_PATH));
                }
            }
        } catch (Exception e) {
            System.err.println("Error on loading player bar cover: " + e.getMessage());
            songPhoto.setImage(new javafx.scene.image.Image(PLACEHOLDER_PATH));
        }

        //texts
        songName.setText(music.getName());
        songProgress.setMax(music.getDuration());

        //slider
        totalTimeLabel.setText(formatTime(music.getDuration()));
        updateProgressUI(0);

        //album and users buttons
        updateMetadataLinks(music);

        //Play/Pause button
        updatePlayPauseButton();
    }

    private void updateMetadataLinks(Music music) {
        //album
        albumName.getChildren().clear();

        Album album =DAOFactory.getAlbumRepository().findById(music.getAlbumId()).orElse(null);

        if (album != null) {
            Text albumTextName = new Text(album.getName());
            albumTextName.getStyleClass().add("link-label");

            albumTextName.setOnMouseClicked(event -> {
                Main.getInstance().changeScreen("album", album.getId(), "", true);
            });

            albumName.getChildren().add(albumTextName);
        }

        //users
        songUsers.getChildren().clear();

        List<Integer> ids = music.getUserIds();
        if (ids != null) {
            for (int i = 0; i < ids.size(); i++) {
                User user = DAOFactory.getUserRepository().findById(ids.get(i)).orElse(null);

                if (user == null) {
                    continue;
                }

                Text userTextName = new Text(user.getUsername());
                userTextName.getStyleClass().add("link-label");

                userTextName.setOnMouseClicked(event -> {
                    Main.getInstance().changeScreen("user", user.getId(), "", true);
                });

                songUsers.getChildren().add(userTextName);

                //comma
                if (i < ids.size() - 1) {
                    Text comma = new Text(", ");
                    comma.getStyleClass().add("text-separator");

                    songUsers.getChildren().add(comma);
                }
            }
        }
    }

    private void updateSliderColor(Slider slider, double value) {
        double max = slider.getMax();
        if (max > 0) {
            double percentage = (value / max) * 100;
            String style = String.format(Locale.US,
                    "-fx-background-color: linear-gradient(to right, -fx-accent-color %.2f%%, -fx-slider-track %.2f%%);",
                    percentage, percentage);

            javafx.application.Platform.runLater(() -> {
                Node track = slider.lookup(".track");
                if (track != null) {
                    track.setStyle(style);
                }
            });
        }
    }

    private void updateProgressUI(int seconds) {
        this.player.setCurrentTime(seconds);
        this.songProgress.setValue(seconds);
        this.currentTimeLabel.setText(formatTime(seconds));
    }

    private void updateVolumeUI(double volume) {
        this.player.setVolume(volume);
        this.volumeSlider.setValue(volume);
        volumeButton.setText(volume == 0 ? "🔇" : (volume < 50 ? "🔉" : "🔊"));

        if (volume > 0) lastVolume = volume;
    }

    private void updateLoopUI() {
        loopButton.getStyleClass().removeAll("player-button-active", "player-button-inactive");

        if (player.isLoopTrack()) {
            loopButton.getStyleClass().add("player-button-active");
        } else {
            loopButton.getStyleClass().add("player-button-inactive");
        }
    }

    private void updateShuffleUI() {
        shuffleButton.getStyleClass().removeAll("player-button-active", "player-button-inactive");
        if (player.isShuffle()) {
            shuffleButton.getStyleClass().add("player-button-active");
        } else {
            shuffleButton.getStyleClass().add("player-button-inactive");
        }
    }

    private void handleMousePosition(Slider slider, double mouseX, Runnable onUpdate) {
        double percentage = Math.max(0, Math.min(1, mouseX / slider.getWidth()));
        slider.setValue(percentage * slider.getMax());
        onUpdate.run();
    }

    @Override
    public void setButtons() {
        //play/pause buttons
        playPauseButton.setOnAction(e -> {
            if (player.getCurrentMedia() != null) {
                player.togglePlayPause();
                updatePlayPauseButton();
                if (player.isPlaying()) progressTimeline.play();
                else progressTimeline.pause();
            }
        });

        //next button
        nextButton.setOnAction(e -> handleNext());

        //previous button
        prevButton.setOnAction(e -> handlePrevious());

        //loop button
        loopButton.setOnAction(e -> {
            User currentUser = UserSession.getInstance().getCurrentUser();
            if (!UserFeatureProxy.getInstance().canUseLoop(currentUser)) {
                showAlert("Premium", "Recurso premium: modo loop.");
                return;
            }
            player.setLoopTrack(!player.isLoopTrack());
            updateLoopUI();
        });

        //shuffle button
        shuffleButton.setOnAction(e -> {
            User currentUser = UserSession.getInstance().getCurrentUser();
            if (!UserFeatureProxy.getInstance().canUseShuffle(currentUser)) {
                showAlert("Premium", "Recurso premium: modo aleatorio.");
                return;
            }
            player.setShuffle(!player.isShuffle());
            updateShuffleUI();
        });

        //song slider
        songProgress.setOnMousePressed(e -> handleMousePosition(songProgress, e.getX(), () -> {
            updateProgressUI((int) songProgress.getValue());
        }));

        songProgress.setOnMouseDragged(e -> handleMousePosition(songProgress, e.getX(), () -> {
            updateProgressUI((int) songProgress.getValue());
        }));

        songProgress.setOnMouseReleased(e -> {
            int targetTime = (int) songProgress.getValue();
            if (targetTime >= 0 && targetTime <= player.getCurrentMedia().getDuration()) {
                player.seek(targetTime);
            }
        });

        //volume slider
        volumeSlider.setOnMousePressed(e -> handleMousePosition(volumeSlider, e.getX(), () -> {
            updateVolumeUI(volumeSlider.getValue());
        }));

        volumeSlider.setOnMouseDragged(e -> handleMousePosition(volumeSlider, e.getX(), () -> {
            updateVolumeUI(volumeSlider.getValue());
        }));

        //volume button
        volumeButton.setOnAction(e -> {
            updateVolumeUI(volumeSlider.getValue() > 0 ? 0 : lastVolume);
        });
    }

    private String formatTime(int s) {
        return String.format("%d:%02d", s / 60, s % 60);
    }

    public void updatePlayPauseButton() {
        playPauseButton.setText(player.isPlaying() ? "⏸" : "▶");
    }

    public void playNewQueue(List<Integer> queueIds, Integer currentSongId) {
        progressTimeline.stop();

        player.playQueue(queueIds, currentSongId);

        updateProgressUI(0);
        refreshUI();
        progressTimeline.play();
    }

    public void fullReset() {
        if (player != null) {
            player.stopAndReset();
        }
        refreshUI();
    }

    public MusicPlayer getPlayer() {
        return player;
    }

    private void updatePremiumControls() {
        User currentUser = UserSession.getInstance().getCurrentUser();
        UserFeatureProxy proxy = UserFeatureProxy.getInstance();

        boolean canUseLoop = proxy.canUseLoop(currentUser);
        loopButton.setDisable(!canUseLoop);
        loopButton.setTooltip(!canUseLoop ? new Tooltip("Premium: modo loop") : null);

        boolean canUseShuffle = proxy.canUseShuffle(currentUser);
        shuffleButton.setDisable(!canUseShuffle);
        shuffleButton.setTooltip(!canUseShuffle ? new Tooltip("Premium: modo aleatorio") : null);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}