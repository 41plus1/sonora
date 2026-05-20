package com.sonora.ui.screen;

import java.util.List;

public class PlaylistScreen extends Screen {
    public PlaylistScreen(int infoId, String search) {
        super("/ui/screen/PlaylistScreen.fxml", infoId, search);

        this.setRegions(List.of("title", "songs"), null);
    }
}
