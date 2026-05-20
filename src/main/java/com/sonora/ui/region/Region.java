package com.sonora.ui.region;

import com.sonora.controller.history.ScreenHistory;
import com.sonora.ui.slot.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.Pane;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Region<T> {
    private Parent root;
    private List<T> slots;
    private List<Integer> filteredIds;

    @FXML protected Pane slotsBox;

    public interface SlotFactory {
        Slot create(String type, int id);
    }

    public Region(String path, List<Integer> filteredIds) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
            loader.setController(this);
            this.root = loader.load();
        } catch (Exception e) {
            e.printStackTrace();
        }

        this.filteredIds = filteredIds;
    }

    protected void setSlots(String type) {
        if (slotsBox == null) return;

        List<Integer> ids;
        if (type.equalsIgnoreCase("title")) {
            ids = List.of(ScreenHistory.getCurrentScreen().getId());
        } else {
            ids = fetchTargetIds();
        }

        SlotFactory factory = (slotType, id) -> switch (slotType.toLowerCase()) {
            case "title" -> new TitleSlot(id);
            case "song" -> new SongSlot(id);
            case "album" -> new AlbumSlot(id);
            case "playlist" -> new PlaylistSlot(id);
            case "user" -> new UserSlot(id);
            default -> null;
        };

        for (Integer id : ids) {
            Slot slot = factory.create(type, id);
            if (slot != null) {
                slotsBox.getChildren().add(slot.getRoot());
            }
        }
    }

    public List<T> getSlots() {
        return slots;
    }

    public Parent getRoot() {
        return root;
    }

    protected List<Integer> fetchTargetIds() {
        int infoId = ScreenHistory.getCurrentScreen().getId();

        if (infoId == -1) {
            List<Integer> allIds = new ArrayList<>(getAllIds());

            if (allIds.isEmpty()) return allIds;

            Collections.shuffle(allIds);

            return new ArrayList<>(allIds.subList(0, Math.min(allIds.size(), 15)));

        } else if (infoId == -2) {
            return new ArrayList<>(filteredIds != null ? filteredIds : new ArrayList<>());
        } else {
            return getIdsFromId(infoId);
        }
    }

    protected abstract List<Integer> getAllIds();
    protected abstract List<Integer> getIdsFromId(int userId);
}