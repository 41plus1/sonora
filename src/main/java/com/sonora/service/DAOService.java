package com.sonora.service;

import com.sonora.controller.Main;
import com.sonora.dao.json.DAOFactory;
import com.sonora.model.collection.Album;
import com.sonora.model.collection.ContentCollection;
import com.sonora.model.collection.Playlist;
import com.sonora.model.media.Music;
import com.sonora.model.person.User;
import com.sonora.ui.bar.PlayerBar;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DAOService {
    private static DAOService instance;

    private DAOService() {}

    public static synchronized DAOService getInstance() {
        if (instance == null) {
            instance = new DAOService();
        }

        return instance;
    }

    public void updateEntity(Object entity) {
        if (entity instanceof User u) DAOFactory.getUserRepository().update(u);
        else if (entity instanceof Playlist p) DAOFactory.getPlaylistRepository().update(p);
        else if (entity instanceof Album a) DAOFactory.getAlbumRepository().update(a);
        else if (entity instanceof Music m) DAOFactory.getMusicRepository().update(m);
    }

    private String processEntityImage(String type, int id, File sourceFile) throws IOException {
        if (sourceFile == null) return "/ui/images/placeholder.png";

        File destDir = new File("media/images/" + type.toLowerCase());
        if (!destDir.exists()) destDir.mkdirs();

        //verifying if image already existsi
        File[] existingFiles = destDir.listFiles((dir, name) -> name.startsWith(id + "."));
        if (existingFiles != null) {
            for (File file : existingFiles) {
                file.delete();
            }
        }

        String extension = sourceFile.getName().substring(sourceFile.getName().lastIndexOf(".")).toLowerCase();
        File destination = new File(destDir, id + extension);

        java.nio.file.Files.copy(
                sourceFile.toPath(),
                destination.toPath(),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING
        );

        return destination.getPath().replace("\\", "/");
    }

    public void updateImageWithFile(Object entity, File sourceFile) throws IOException {
        String type;
        int id;

        if (entity instanceof User u) {
            type = "user";
            id = u.getId();
        } else if (entity instanceof Album a) {
            type = "album";
            id = a.getId();
        } else if (entity instanceof Playlist p) {
            type = "playlist";
            id = p.getId();
        } else {
            throw new IllegalArgumentException("Non supported entity.");
        }

        //changing file
        String finalPath = processEntityImage(type, id, sourceFile);

        if (entity instanceof User u) u.setPhoto(finalPath);
        else if (entity instanceof ContentCollection cc) cc.setCover(finalPath);

        //saving json
        this.updateEntity(entity);
    }

    public void saveNewPlaylist(String name, String desc, File coverFile, LocalDate date, User owner) throws IOException {
        int id = generateNextId("playlist");

        String finalPath = processEntityImage("playlist", id, coverFile);

        Playlist playlist = new Playlist(id, name, desc, finalPath, new ArrayList<>(), new ArrayList<>(List.of(owner.getId())), date.toString());

        DAOFactory.getPlaylistRepository().save(playlist);

        owner.addPlaylist(id);
        this.updateEntity(owner);
    }

    public void saveNewAlbum(String name, String desc, File coverFile, LocalDate date, User owner) throws IOException {
        int id = generateNextId("album");

        String finalPath = processEntityImage("album", id, coverFile);

        Album album = new Album(id, name, desc, finalPath, new ArrayList<>(), new ArrayList<>(List.of(owner.getId())), date.toString());

        DAOFactory.getAlbumRepository().save(album);

        owner.addAlbum(id);
        this.updateEntity(owner);
    }

    public void saveNewMusic(String name, File sourceFile, int duration, List<Integer> artists, Album album) throws IOException {
        int musicId = generateNextId("music");

        File destDir = new File("media/musics");
        if (!destDir.exists()) destDir.mkdirs();

        String fileName = sourceFile.getName();
        String extension = "";
        int i = fileName.lastIndexOf('.');
        if (i > 0) {
            extension = fileName.substring(i);
        }

        File destination = new File(destDir, musicId + extension);

        java.nio.file.Files.copy(
                sourceFile.toPath(),
                destination.toPath(),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING
        );

        String finalPath = destination.getPath().replace("\\", "/");

        //creating music
        Music music = new Music(musicId, name, duration, album.getCover(), artists, album.getId(), Music.CollectionType.ALBUM, new ArrayList<>(), finalPath);

        //saving
        DAOFactory.getMusicRepository().save(music);

        album.addMedia(musicId);
        this.updateEntity(album);
    }

    public void deleteMusic(Music music) {
        PlayerBar playerBar = Main.getInstance().getPlayerBar();

        //resetting player bar
        if (playerBar.getPlayer().getCurrentMedia() != null &&
                playerBar.getPlayer().getCurrentMedia().getId() == music.getId()) {
            playerBar.fullReset();
        }

        //deleting from playlists
        for (Integer playlistId : music.getPlaylistIds()) {
            DAOFactory.getPlaylistRepository().findById(playlistId).ifPresent(playlist -> {
                playlist.removeMedia(music.getId());
                this.updateEntity(playlist);
            });
        }

        //removing from album
        DAOFactory.getAlbumRepository().findById(music.getAlbumId()).ifPresent(album -> {
            album.removeMedia(music.getId());
            this.updateEntity(album);
        });

        //deleting the file
        if (music.getFilePath() != null) {
            try {
                java.io.File file = new java.io.File(music.getFilePath());
                if (file.exists()) {
                    boolean deleted = file.delete();
                    if (!deleted) {
                        System.err.println("Could not delete file: " + music.getFilePath() + " (It might be in use)");
                    }
                }
            } catch (Exception e) {
                System.err.println("Error while deleting physical file: " + e.getMessage());
            }
        }

        //deleting from json
        DAOFactory.getMusicRepository().delete(music.getId());
    }

    private int generateNextId(String type) {
        List<Integer> ids = switch (type.toLowerCase()) {
            case "playlist" -> DAOFactory.getPlaylistRepository().findAllIds();
            case "album" -> DAOFactory.getAlbumRepository().findAllIds();
            case "music" -> DAOFactory.getMusicRepository().findAllIds();
            case "user" -> DAOFactory.getUserRepository().findAllIds();
            default -> new ArrayList<>();
        };

        return ids.stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
    }
}