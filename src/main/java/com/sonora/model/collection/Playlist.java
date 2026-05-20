package com.sonora.model.collection;

import java.util.List;

public class Playlist extends ContentCollection {
    public Playlist(int id, String name, String description, String cover, List<Integer> musicIds, List<Integer> userIds, String releaseDate) {
        super(id, name, description, cover, musicIds, userIds, releaseDate);
    }
}
