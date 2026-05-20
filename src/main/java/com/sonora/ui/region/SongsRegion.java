package com.sonora.ui.region;

import com.sonora.controller.UserSession;
import com.sonora.controller.history.ScreenHistory;
import com.sonora.dao.json.DAOFactory;
import com.sonora.model.collection.Album;
import com.sonora.model.collection.ContentCollection;
import com.sonora.model.person.User;
import com.sonora.service.UserFeatureProxy;
import com.sonora.ui.dialog.AddMusicDialog;
import com.sonora.ui.slot.SongSlot;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;

import java.util.ArrayList;
import java.util.List;

public class SongsRegion extends Region<SongSlot> {
    private Integer infoId;
    private ContentCollection contentCollection;

    @FXML
    private Button addMusicButton;

    public SongsRegion(List<Integer> filteredIds) {
        super("/ui/region/SongsRegion.fxml", filteredIds);

        this.infoId = ScreenHistory.getCurrentScreen().getId();

        addMusicButton.setDisable(true);
        addMusicButton.setVisible(false);

        if (infoId != -2) {
            String screenType = ScreenHistory.getCurrentScreen().getType();

            if (screenType.equals("album")) {
                this.contentCollection = DAOFactory.getAlbumRepository().findById(this.infoId).orElse(null);

                if (this.contentCollection.getUserIds().contains(UserSession.getInstance().getCurrentUser().getId())) {
                    addMusicButton.setVisible(true);

                    User currentUser = UserSession.getInstance().getCurrentUser();
                    boolean canAddMusic = UserFeatureProxy.getInstance().canAddMusicToAlbum(currentUser, (Album) this.contentCollection);
                    addMusicButton.setDisable(!canAddMusic);
                    if (!canAddMusic) {
                        addMusicButton.setTooltip(new Tooltip("Free: limite de musicas por album atingido (" + UserFeatureProxy.MAX_FREE_SONGS_PER_ALBUM + ")."));
                    } else {
                        addMusicButton.setTooltip(null);
                        this.setAddMusicButtonAction();
                    }
                }
            }
            else {
                this.contentCollection = DAOFactory.getPlaylistRepository().findById(this.infoId).orElse(null);
            }
        }

        this.setSlots("song");
    }

    private void setAddMusicButtonAction() {
        if (infoId != null) {
            addMusicButton.setOnAction(event -> {
                AddMusicDialog dialog = new AddMusicDialog();
                dialog.setAlbumContext((Album) contentCollection);
                dialog.setOnMusicAdded(this::reloadFromPlaylist);
                dialog.show();
            });
        }
    }

    private void reloadFromPlaylist() {
        slotsBox.getChildren().clear();
        this.setSlots("song");
    }

    @Override
    protected List<Integer> getAllIds() {
        return DAOFactory.getMusicRepository().findAllIds();
    }

    @Override
    protected List<Integer> getIdsFromId(int userId) {
        if (this.contentCollection != null) {
            return this.contentCollection.getMediaIds();
        }
        return new ArrayList<>();
    }
}
