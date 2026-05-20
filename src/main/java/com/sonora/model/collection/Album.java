package com.sonora.model.collection;

import java.util.List;

public class Album extends ContentCollection {
    public Album(int id, String name, String description, String cover, List<Integer> musicIds, List<Integer> userIds, String releaseDate) {
        super(id, name, description, cover, musicIds, userIds, releaseDate);
    }
}
