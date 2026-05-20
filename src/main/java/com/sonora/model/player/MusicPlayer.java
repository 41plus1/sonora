package com.sonora.model.player;

import com.sonora.dao.json.DAOFactory;
import com.sonora.model.media.Music;
import java.util.List;

public class MusicPlayer extends Player<Music> {

    public MusicPlayer(int currentTime, boolean shuffle, boolean loopTrack) {
        super(currentTime, shuffle, loopTrack);
    }

    @Override
    protected void setQueue(List<Integer> queueIds, Integer currentSongId) {
        this.queue = new java.util.ArrayList<>();

        for (Integer id : queueIds) {
            DAOFactory.getMusicRepository().findById(id).ifPresent(this.queue::add);
        }

        this.currentIndex = 0;
        for (int i = 0; i < this.queue.size(); i++) {
            if (this.queue.get(i).getId() == currentSongId) {
                this.currentIndex = i;
                break;
            }
        }

        updateCurrentMedia();
    }
}