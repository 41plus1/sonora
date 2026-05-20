package com.sonora.ui.region;

import com.sonora.dao.json.DAOFactory;
import com.sonora.model.person.User;
import com.sonora.ui.slot.AlbumSlot;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import java.util.ArrayList;
import java.util.List;

public class AlbumsRegion extends Region<AlbumSlot> {
    @FXML
    private Label labelName;

    private String regionName;

    public AlbumsRegion(String regionName, List<Integer> filteredIds) {
        super("/ui/region/AlbumsRegion.fxml", filteredIds);

        this.setInfos(regionName);
        this.setSlots("album");
    }

    public void setInfos(String regionName) {
        this.regionName = regionName;
        labelName.setText(this.regionName);
    }

    @Override
    protected List<Integer> getAllIds() {
        return DAOFactory.getAlbumRepository().findAllIds();
    }

    @Override
    protected List<Integer> getIdsFromId(int userId) {
        return DAOFactory.getUserRepository().findById(userId)
                .map(User::getAlbumIds).orElse(new ArrayList<>());
    }
}