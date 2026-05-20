package com.sonora.ui.region;

import com.sonora.dao.json.DAOFactory;
import com.sonora.ui.slot.UserSlot;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import java.util.ArrayList;
import java.util.List;

public class UsersRegion extends Region<UserSlot> {
    @FXML
    private Label labelName;

    private String regionName;

    public UsersRegion(String regionName, List<Integer> filteredIds) {
        super("/ui/region/UsersRegion.fxml", (filteredIds == null) ? new ArrayList<>() : filteredIds);

        this.setInfos(regionName);
        this.setSlots("user");
    }

    public void setInfos(String regionName) {
        this.regionName = regionName;
        labelName.setText(this.regionName);
    }

    @Override
    protected List<Integer> getAllIds() {
        return DAOFactory.getUserRepository().findAllIds();
    }

    @Override
    protected List<Integer> getIdsFromId(int userId) {
        return new ArrayList<>();
    }
}