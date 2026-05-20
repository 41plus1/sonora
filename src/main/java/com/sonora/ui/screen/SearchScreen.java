package com.sonora.ui.screen;

import com.sonora.dao.json.*;
import com.sonora.model.collection.Album;
import com.sonora.model.collection.Playlist;
import com.sonora.model.media.Music;
import com.sonora.model.person.User;
import com.sonora.service.search.UnifiedSearchService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import java.util.List;

public class SearchScreen extends Screen {
    @FXML
    private Label labelSearchTitle;

    private final UnifiedSearchService searchService;

    public SearchScreen(int infoId, String search) {
        super("/ui/screen/SearchScreen.fxml", infoId, search);
        this.searchService = new UnifiedSearchService();

        applySearchLayout();
        labelSearchTitle.setText("Search results to \"" + search + "\"...");
    }

    private void applySearchLayout() {
        String query = this.getSearch();

        List<Integer> userIds = searchService.search(DAOFactory.getUserRepository().findAll(), query, "user").stream().map(User::getId).toList();
        List<Integer> albumIds = searchService.search(DAOFactory.getAlbumRepository().findAll(), query, "album").stream().map(Album::getId).toList();
        List<Integer> playlistIds = searchService.search(DAOFactory.getPlaylistRepository().findAll(), query, "playlist").stream().map(Playlist::getId).toList();
        List<Integer> musicIds = searchService.search(DAOFactory.getMusicRepository().findAll(), query, "music").stream().map(Music::getId).toList();

        setRegions(List.of("users"), userIds);
        setRegions(List.of("albums"), albumIds);
        setRegions(List.of("playlists"), playlistIds);
        setRegions(List.of("songs"), musicIds);
    }
}