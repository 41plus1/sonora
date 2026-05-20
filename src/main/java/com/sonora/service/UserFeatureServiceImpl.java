package com.sonora.service;

import com.sonora.model.collection.Album;
import com.sonora.model.person.User;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class UserFeatureServiceImpl implements UserFeatureService {
    @Override
    public boolean canCreatePlaylist(User user) {
        return true;
    }

    @Override
    public boolean canCreateAlbum(User user) {
        return true;
    }

    @Override
    public boolean canAddMusicToAlbum(User user, Album album) {
        return true;
    }

    @Override
    public boolean canUseShuffle(User user) {
        return true;
    }

    @Override
    public boolean canUseLoop(User user) {
        return true;
    }

    @Override
    public void createPlaylist(String name, String desc, File coverFile, LocalDate date, User owner) throws IOException {
        DAOService.getInstance().saveNewPlaylist(name, desc, coverFile, date, owner);
    }

    @Override
    public void createAlbum(String name, String desc, File coverFile, LocalDate date, User owner) throws IOException {
        DAOService.getInstance().saveNewAlbum(name, desc, coverFile, date, owner);
    }

    @Override
    public void addMusicToAlbum(String name, File sourceFile, int duration, List<Integer> artists, Album album, User currentUser) throws IOException {
        DAOService.getInstance().saveNewMusic(name, sourceFile, duration, artists, album);
    }
}
