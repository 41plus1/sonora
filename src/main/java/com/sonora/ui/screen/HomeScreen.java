package com.sonora.ui.screen;

import java.util.List;

public class HomeScreen extends Screen {
    public HomeScreen(int infoId, String search) {
        super("/ui/screen/HomeScreen.fxml", infoId, search);

        this.setRegions(List.of("users", "albums", "playlists"), null);
    }
}
