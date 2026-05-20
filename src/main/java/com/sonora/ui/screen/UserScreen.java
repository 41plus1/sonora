package com.sonora.ui.screen;

import java.util.List;

public class UserScreen extends Screen {
    public UserScreen(int infoId, String search) {
        super("/ui/screen/UserScreen.fxml", infoId, search);

        this.setRegions(List.of("title", "albums", "playlists"), null);
    }
}