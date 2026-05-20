package com.sonora.dao.json;

import com.sonora.dao.Repository;
import com.sonora.model.collection.Album;
import com.sonora.model.collection.Playlist;
import com.sonora.model.media.Music;
import com.sonora.model.person.User;

public class DAOFactory {
    public static Repository<User> getUserRepository() {
        return JsonUser.getInstance();
    }

    public static Repository<Music> getMusicRepository() {
        return JsonMusic.getInstance();
    }

    public static Repository<Album> getAlbumRepository() {
        return JsonAlbum.getInstance();
    }

    public static Repository<Playlist> getPlaylistRepository() {
        return JsonPlaylist.getInstance();
    }
}