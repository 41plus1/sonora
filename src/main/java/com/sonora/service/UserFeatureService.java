package com.sonora.service;

import com.sonora.model.collection.Album;
import com.sonora.model.person.User;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public interface UserFeatureService {
    boolean canCreatePlaylist(User user);
    boolean canCreateAlbum(User user);
    boolean canAddMusicToAlbum(User user, Album album);
    boolean canUseShuffle(User user);
    boolean canUseLoop(User user);

    void createPlaylist(String name, String desc, File coverFile, LocalDate date, User owner) throws IOException;
    void createAlbum(String name, String desc, File coverFile, LocalDate date, User owner) throws IOException;
    void addMusicToAlbum(String name, File sourceFile, int duration, List<Integer> artists, Album album, User currentUser) throws IOException;
}
