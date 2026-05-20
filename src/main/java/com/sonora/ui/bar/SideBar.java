package com.sonora.ui.bar;

import com.sonora.controller.Main;
import com.sonora.controller.UserSession;
import com.sonora.dao.json.DAOFactory;
import com.sonora.model.collection.Playlist;
import com.sonora.model.collection.Album;
import com.sonora.model.person.User;
import com.sonora.service.UserFeatureProxy;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;
import java.util.List;

public class SideBar extends Bar {
    @FXML private Button profileButton;
    @FXML private Button createPlaylistButton;
    @FXML private Button createAlbumButton;
    @FXML private Button homeButton;
    @FXML private Button goBackButton;
    @FXML private Button logoutButton;
    @FXML private VBox playlistsBox;
    @FXML private VBox albumsBox;

    public SideBar() {
        super("/ui/bar/SideBar.fxml");
    }

    @FXML
    public void initialize() {
        loadUserPlaylists();
        loadUserAlbums();
        updateCreateButtons();
        setButtons();
    }

    @Override
    public void setInfos() {
        //
    }

    @Override
    public void setButtons() {
        profileButton.setOnAction(event -> {
            User currentUser = UserSession.getInstance().getCurrentUser();
            Main.getInstance().changeScreen("user", currentUser.getId(), "", true);
        });

        createPlaylistButton.setOnAction(event -> handleCreatePlaylist());

        createAlbumButton.setOnAction(event -> handleCreateAlbum());

        homeButton.setOnAction(event -> Main.getInstance().changeScreen("home", -1, "", true));

        goBackButton.setOnAction(event -> Main.getInstance().changeScreen("", -1, "", false));

        logoutButton.setOnAction(event -> handleLogout());
    }

    private void loadUserPlaylists() {
        playlistsBox.getChildren().clear();

        User currentUser = UserSession.getInstance().getCurrentUser();
        if (currentUser != null && !currentUser.getPlaylistIds().isEmpty()) {
            List<Integer> playlistIds = currentUser.getPlaylistIds();

            for (Integer playlistId : playlistIds) {
                Playlist playlist = DAOFactory.getPlaylistRepository().findById(playlistId).orElse(null);
                if (playlist != null) {
                    Button playlistButton = new Button(playlist.getName());
                    playlistButton.getStyleClass().add("sidebar-item");
                    playlistButton.setMaxWidth(Double.MAX_VALUE);

                    int finalPlaylistId = playlistId;
                    playlistButton.setOnAction(event -> Main.getInstance().changeScreen("playlist", finalPlaylistId, "", true));

                    playlistsBox.getChildren().add(playlistButton);
                }
            }
        }
    }

    private void loadUserAlbums() {
        albumsBox.getChildren().clear();

        User currentUser = UserSession.getInstance().getCurrentUser();
        if (currentUser != null && !currentUser.getAlbumIds().isEmpty()) {
            List<Integer> albumIds = currentUser.getAlbumIds();

            for (Integer albumId : albumIds) {
                Album album = DAOFactory.getAlbumRepository().findById(albumId).orElse(null);
                if (album != null) {
                    Button albumButton = new Button(album.getName());
                    albumButton.getStyleClass().add("sidebar-item");
                    albumButton.setMaxWidth(Double.MAX_VALUE);

                    int finalAlbumId = albumId;
                    albumButton.setOnAction(event -> Main.getInstance().changeScreen("album", finalAlbumId, "", true));

                    albumsBox.getChildren().add(albumButton);
                }
            }
        }
    }

    private void handleCreatePlaylist() {
        com.sonora.ui.dialog.CreatePlaylistDialog dialog = new com.sonora.ui.dialog.CreatePlaylistDialog();
        dialog.setOnPlaylistCreated(this::loadUserPlaylists);
        dialog.show();
    }

    private void handleCreateAlbum() {
        com.sonora.ui.dialog.CreateAlbumDialog dialog = new com.sonora.ui.dialog.CreateAlbumDialog();
        dialog.setOnAlbumCreated(this::loadUserAlbums);
        dialog.show();
    }

    private void handleLogout() {
        UserSession.getInstance().logout();
        System.exit(0);
    }

    public void reloadCollections() {
        loadUserAlbums();
        loadUserPlaylists();
        updateCreateButtons();
    }

    private void updateCreateButtons() {
        User currentUser = UserSession.getInstance().getCurrentUser();
        UserFeatureProxy proxy = UserFeatureProxy.getInstance();

        boolean canCreatePlaylist = proxy.canCreatePlaylist(currentUser);
        createPlaylistButton.setDisable(!canCreatePlaylist);
        if (!canCreatePlaylist) {
            createPlaylistButton.setTooltip(new Tooltip("Free: limite de playlists atingido (" + UserFeatureProxy.MAX_FREE_PLAYLISTS + ")."));
        } else {
            createPlaylistButton.setTooltip(null);
        }

        boolean canCreateAlbum = proxy.canCreateAlbum(currentUser);
        createAlbumButton.setDisable(!canCreateAlbum);
        if (!canCreateAlbum) {
            createAlbumButton.setTooltip(new Tooltip("Free: limite de albuns atingido (" + UserFeatureProxy.MAX_FREE_ALBUMS + ")."));
        } else {
            createAlbumButton.setTooltip(null);
        }
    }
}
