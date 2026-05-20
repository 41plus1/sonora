package com.sonora.ui.screen;

import com.sonora.ui.region.*;
import com.sonora.ui.slot.Slot;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.VBox;

import java.util.List;

public abstract class Screen {
    @FXML
    protected VBox regionsBox;

    private Parent root;
    private List<Region> regions;

    private int infoId;
    private String search;

    public interface RegionFactory {
        Region<? extends Slot> create(String type, List<Integer> ids);
    }

    public Screen(String path, int infoId, String search) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
            loader.setController(this);
            this.root = loader.load();
        } catch (Exception e) {
            e.printStackTrace();
        }

        this.infoId = infoId;
        this.search = search;
    }

    public Parent getRoot() {
        return root;
    }

    protected void setRegions(List<String> types, List<Integer> ids) {
        RegionFactory factory = (type, data) -> switch (type.toLowerCase()) {
            case "title" -> new TitleRegion();
            case "users" -> new UsersRegion("Users", data);
            case "albums" -> new AlbumsRegion("Albums", data);
            case "playlists" -> new PlaylistsRegion("Playlists", data);
            case "songs" -> new SongsRegion(data);
            default -> null;
        };

        for (String type : types) {
            Region<? extends Slot> region = factory.create(type, ids);
            if (region != null) {
                regionsBox.getChildren().add(region.getRoot());
            }
        }
    }

    public List<Region> getRegions() {
        return regions;
    }

    public String getSearch() { return search; }

    public int getInfoId() { return infoId; }

}
