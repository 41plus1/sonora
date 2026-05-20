package com.sonora.model.player;

import com.sonora.model.media.Media;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

public class Player<T extends Media> {
    private int currentTime;
    private T currentMedia;
    protected List<T> queue;
    protected int currentIndex = 0;
    private boolean shuffle;
    private boolean loopTrack;
    private boolean playing;
    private double volume;
    private final Random random = new Random();
    private javafx.scene.media.MediaPlayer audioPlayer;

    private final ObjectProperty<T> currentMediaProperty = new SimpleObjectProperty<>();

    public Player(int currentTime, boolean shuffle, boolean loopTrack) {
        this.currentTime = currentTime;
        this.queue = new ArrayList<>();
        this.shuffle = shuffle;
        this.loopTrack = loopTrack;
        this.playing = false;
        this.volume = 50.0;
    }

    public void next() {
        if (queue == null || queue.isEmpty()) return;

        if (!loopTrack) {
            if (shuffle) currentIndex = random.nextInt(queue.size());
            else currentIndex = (currentIndex + 1) % queue.size();
        }

        updateCurrentMedia();
    }
    public void previous() {
        if (queue == null || queue.isEmpty()) return;

        if (!loopTrack) {
            currentIndex = (currentIndex - 1 + queue.size()) % queue.size();
        }

        updateCurrentMedia();
    }

    public void togglePlayPause() {
        if (audioPlayer == null) return;
        setPlaying(!playing);
    }

    public void playQueue(List<Integer> queueIds, Integer currentMediaId) {
        resetQueue();
        setQueue(queueIds, currentMediaId);
        setPlaying(true);
    }

    public void stopAndReset() {
        setPlaying(false);
        disposePlayer();
        resetQueue();
    }

    public T getCurrentMedia() { return currentMedia; }
    protected void updateCurrentMedia() {
        if (queue == null || queue.isEmpty()) return;

        this.currentMedia = queue.get(currentIndex);
        currentMediaProperty.set(this.currentMedia);

        disposePlayer();
        createPlayerForCurrentMedia();
    }
    public ObjectProperty<T> getCurrentMediaProperty() {
        return currentMediaProperty;
    }

    public boolean isShuffle() { return shuffle; }
    public void setShuffle(boolean shuffle) { this.shuffle = shuffle; }

    public boolean isLoopTrack() { return loopTrack; }
    public void setLoopTrack(boolean loopTrack) { this.loopTrack = loopTrack; }

    public boolean isPlaying() { return playing; }
    public void setPlaying(boolean playing) {
        this.playing = playing;
        if (audioPlayer != null) {
            if (playing) audioPlayer.play();
            else audioPlayer.pause();
        }
    }

    public double getVolume() { return volume; }
    public void setVolume(double volume) {
        this.volume = volume;
        if (audioPlayer != null) {
            audioPlayer.setVolume(volume / 100.0);
        }
    }

    public void seek(int seconds) {
        if (audioPlayer != null) {
            audioPlayer.seek(javafx.util.Duration.seconds(seconds));
        }
    }

    public void setCurrentTime(int currentTime) {
        this.currentTime = currentTime;
    }
    public int getCurrentTimeInSeconds() {
        if (audioPlayer != null) {
            return (int) audioPlayer.getCurrentTime().toSeconds();
        }
        return currentTime;
    }

    public List<T> getQueue() { return queue; }
    protected void setQueue(List<Integer> queueIds, Integer currentMediaId) { }

    public void resetQueue() {
        this.queue = new java.util.ArrayList<>();
        this.currentMedia = null;
        this.currentIndex = 0;
        this.playing = false;
        this.setCurrentTime(0);
    }
    public boolean isPlayingThisQueue(List<Integer> otherIds) {
        if (this.queue == null || otherIds == null) return false;
        if (this.queue.size() != otherIds.size()) return false;

        for (int i = 0; i < queue.size(); i++) {
            if (queue.get(i).getId() != otherIds.get(i)) {
                return false;
            }
        }
        return true;
    }

    public int getDurationSeconds() {
        if (currentMedia == null) return 0;
        return currentMedia.getDuration();
    }

    public double getProgressPercent() {
        int duration = getDurationSeconds();
        if (duration == 0) return 0;
        return (getCurrentTimeInSeconds() * 100.0) / duration;
    }

    private void disposePlayer() {
        if (audioPlayer != null) {
            try {
                audioPlayer.stop();
                audioPlayer.dispose();
            } catch (Exception e) {
                System.err.println("Non-critical: Error disposing previous player");
            } finally {
                audioPlayer = null;
            }
        }
    }

    private void createPlayerForCurrentMedia() {
        if (currentMedia == null) return;

        try {
            String path = currentMedia.getFilePath();
            java.io.File file = new java.io.File(path);

            if (file.exists()) {
                javafx.scene.media.Media hit = new javafx.scene.media.Media(file.toURI().toString());
                audioPlayer = new javafx.scene.media.MediaPlayer(hit);
                audioPlayer.setVolume(this.volume / 100.0);
                if (playing) {
                    audioPlayer.play();
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading media: " + e.getMessage());
            audioPlayer = null;
        }
    }
}
