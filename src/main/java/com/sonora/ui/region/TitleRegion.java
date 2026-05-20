package com.sonora.ui.region;

import com.sonora.ui.slot.TitleSlot;
import java.util.List;

public class TitleRegion extends Region<TitleSlot> {

    public TitleRegion() {
        super("/ui/region/TitleRegion.fxml", null);

        this.setSlots("title");
    }

    @Override
    protected List<Integer> getAllIds() {
        return List.of();
    }

    @Override
    protected List<Integer> getIdsFromId(int userId) {
        return List.of();
    }
}