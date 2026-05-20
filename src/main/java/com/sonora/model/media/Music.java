package com.sonora.model.media;

import java.util.Collections;
import java.util.List;

public class Music extends Media {
    private List<Integer> userIds;
    private int albumId;
    private CollectionType collectionType;
    private List<Integer> playlistIds;

    public Music(int id, String name, int duration, String cover, List<Integer> userIds, int albumId, CollectionType collectionType, List<Integer> playlistIds, String filePath) {
        super(id, name, duration, cover, filePath);
        this.userIds = userIds;
        this.albumId = albumId;
        this.collectionType = collectionType;
        this.playlistIds = playlistIds;
    }

    public List<Integer> getUserIds() {
        return Collections.unmodifiableList(userIds);
    }

    public void setUserIds(List<Integer> userIds) {
        this.userIds = userIds;
    }

    public int getAlbumId() {
        return albumId;
    }

    public void setAlbumId(int albumId) {
        this.albumId = albumId;
    }

    public CollectionType getCollectionType() {
        return collectionType;
    }

    public void setCollectionType(CollectionType collectionType) {
        this.collectionType = collectionType;
    }

    public enum CollectionType {
        ALBUM, SINGLE
    }

    public List<Integer> getPlaylistIds() {
        return Collections.unmodifiableList(playlistIds);
    }
    public void addPlaylist(int playlistId) {
        if (!this.playlistIds.contains(playlistId)) {
            this.playlistIds.add(playlistId);
        }
    }
    public void removePlaylist(int playlistId) {
        this.playlistIds.remove(Integer.valueOf(playlistId));
    }
}
