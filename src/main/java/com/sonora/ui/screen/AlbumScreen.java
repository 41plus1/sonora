package com.sonora.ui.screen;

import java.util.List;

public class AlbumScreen extends Screen {
    public AlbumScreen(int infoId, String search) {
        super("/ui/screen/AlbumScreen.fxml", infoId, search);

        this.setRegions(List.of("title", "songs"), null);
    }
}
