package com.sonora.model.person;

import java.util.Collections;
import java.util.List;

public class User extends Person {
    private List<Integer> playlistIds;
    private List<Integer> albumIds;
    private List<Integer> singleIds;
    private List<Integer> followedUserIds;
    private List<Integer> favoriteMediaIds;
    private UserTier tier;

    public User(int id, String username, String password, String photo, List<Integer> playlistIds, List<Integer> albumsIds, List<Integer> singleIds, List<Integer> followedUserIds, List<Integer> favoriteMediaIds) {
        this(id, username, password, photo, playlistIds, albumsIds, singleIds, followedUserIds, favoriteMediaIds, UserTier.FREE);
    }

    public User(int id, String username, String password, String photo, List<Integer> playlistIds, List<Integer> albumsIds, List<Integer> singleIds, List<Integer> followedUserIds, List<Integer> favoriteMediaIds, UserTier tier) {
        super(id, username, password, photo);
        this.playlistIds = playlistIds;
        this.albumIds = albumsIds;
        this.singleIds = singleIds;
        this.followedUserIds = followedUserIds;
        this.favoriteMediaIds = favoriteMediaIds;
        this.tier = tier == null ? UserTier.FREE : tier;
    }

    public List<Integer> getPlaylistIds() {
        return Collections.unmodifiableList(playlistIds);
    }

    public List<Integer> getAlbumIds() {
        return Collections.unmodifiableList(albumIds);
    }

    public void addPlaylist(int id) {
        if (id > 0) {
            this.playlistIds.add(id);
        }
    }

    public void addAlbum(int id) {
        if (id > 0 && !this.albumIds.contains(id)) {
            this.albumIds.add(id);
        }
    }

    public List<Integer> getFavoriteMediaIds() {
        return favoriteMediaIds;
    }

    public void getFavoriteMediaIds(List<Integer> favoriteMediaIds) {
        this.favoriteMediaIds = favoriteMediaIds;
    }

    public List<Integer> getSingleIds() {
        return singleIds;
    }

    public List<Integer> getFollowedUserIds() {
        return followedUserIds;
    }

    public UserTier getTier() {
        return tier == null ? UserTier.FREE : tier;
    }

    public boolean isPremium() {
        return getTier() == UserTier.PREMIUM;
    }

    public void setTier(UserTier tier) {
        this.tier = tier == null ? UserTier.FREE : tier;
    }
}
