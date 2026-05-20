package com.sonora.service;

import com.sonora.model.collection.Album;
import com.sonora.model.person.User;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class UserFeatureProxy implements UserFeatureService {
    public static final int MAX_FREE_PLAYLISTS = 5;
    public static final int MAX_FREE_ALBUMS = 3;
    public static final int MAX_FREE_SONGS_PER_ALBUM = 10;

    private static UserFeatureProxy instance;
    private final UserFeatureService delegate;

    private UserFeatureProxy(UserFeatureService delegate) {
        this.delegate = delegate;
    }

    public static synchronized UserFeatureProxy getInstance() {
        if (instance == null) {
            instance = new UserFeatureProxy(new UserFeatureServiceImpl());
        }
        return instance;
    }

    @Override
    public boolean canCreatePlaylist(User user) {
        if (user == null) return false;
        if (user.isPremium()) return true;
        return safeSize(user.getPlaylistIds()) < MAX_FREE_PLAYLISTS;
    }

    @Override
    public boolean canCreateAlbum(User user) {
        if (user == null) return false;
        if (user.isPremium()) return true;
        return safeSize(user.getAlbumIds()) < MAX_FREE_ALBUMS;
    }

    @Override
    public boolean canAddMusicToAlbum(User user, Album album) {
        if (user == null || album == null) return false;
        if (user.isPremium()) return true;
        return safeSize(album.getMediaIds()) < MAX_FREE_SONGS_PER_ALBUM;
    }

    @Override
    public boolean canUseShuffle(User user) {
        return user != null && user.isPremium();
    }

    @Override
    public boolean canUseLoop(User user) {
        return user != null && user.isPremium();
    }

    @Override
    public void createPlaylist(String name, String desc, File coverFile, LocalDate date, User owner) throws IOException {
        if (!canCreatePlaylist(owner)) {
            throw new FeatureAccessException("Free: limite de playlists atingido (" + MAX_FREE_PLAYLISTS + ").");
        }
        delegate.createPlaylist(name, desc, coverFile, date, owner);
    }

    @Override
    public void createAlbum(String name, String desc, File coverFile, LocalDate date, User owner) throws IOException {
        if (!canCreateAlbum(owner)) {
            throw new FeatureAccessException("Free: limite de albuns atingido (" + MAX_FREE_ALBUMS + ").");
        }
        delegate.createAlbum(name, desc, coverFile, date, owner);
    }

    @Override
    public void addMusicToAlbum(String name, File sourceFile, int duration, List<Integer> artists, Album album, User currentUser) throws IOException {
        if (album == null) {
            throw new FeatureAccessException("Album nao encontrado.");
        }

        if (!canAddMusicToAlbum(currentUser, album)) {
            throw new FeatureAccessException("Free: limite de musicas por album atingido (" + MAX_FREE_SONGS_PER_ALBUM + ").");
        }
        delegate.addMusicToAlbum(name, sourceFile, duration, artists, album, currentUser);
    }

    private int safeSize(List<?> list) {
        return list == null ? 0 : list.size();
    }

}
