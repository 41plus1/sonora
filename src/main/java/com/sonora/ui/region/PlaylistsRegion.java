package com.sonora.ui.region;

import com.sonora.dao.json.DAOFactory;
import com.sonora.model.person.User;
import com.sonora.ui.slot.PlaylistSlot;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import java.util.ArrayList;
import java.util.List;

public class PlaylistsRegion extends Region<PlaylistSlot> {
    @FXML
    private Label labelName;

    private String regionName;

    public PlaylistsRegion(String regionName, List<Integer> filteredIds) {
        super("/ui/region/PlaylistsRegion.fxml", (filteredIds == null) ? new ArrayList<>() : filteredIds);

        this.setInfos(regionName);
        this.setSlots("playlist");
    }

    public void setInfos(String regionName) {
        this.regionName = regionName;
        labelName.setText(this.regionName);
    }

    @Override
    protected List<Integer> getAllIds() {
        return DAOFactory.getPlaylistRepository().findAllIds();
    }

    @Override
    protected List<Integer> getIdsFromId(int userId) {
        return DAOFactory.getUserRepository().findById(userId)
                .map(User::getPlaylistIds)
                .orElse(new ArrayList<>());
    }
}