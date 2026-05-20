package com.sonora.model.collection;

import com.sonora.model.media.Music;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

public class ContentCollection {
    private int id;
    private String name;
    private String description;
    private String cover;
    private List<Integer> mediaIds;
    private List<Integer> userIds;
    private String releaseDate;

    public ContentCollection(int id, String name, String description, String cover, List<Integer> mediaIds, List<Integer> userIds, String releaseDate) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.cover = cover;
        this.mediaIds = mediaIds;
        this.userIds = userIds;
        this.releaseDate = releaseDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description ) {
        this.description = description;
    }

    public String getCover() {
        return cover;
    }

    public void setCover(String cover) {
        this.cover = cover;
    }

    public List<Integer> getMediaIds() {
        return Collections.unmodifiableList(mediaIds);
    }
    public void addMedia(int id) {
        if (id > 0) {
            this.mediaIds.add(id);
        }
    }
    public void removeMedia(int mediaId) {
        this.mediaIds.remove(Integer.valueOf(mediaId));
    }

    public int getTotalDuration() {
        if (mediaIds == null || mediaIds.isEmpty()) {
            return 0;
        }

        int total = 0;
        for (Integer musicId : mediaIds) {
            Music music = com.sonora.dao.json.DAOFactory.getMusicRepository().findById(musicId).orElse(null);

            if (music != null) {
                total += music.getDuration();
            }
        }

        return total;
    }

    public List<Integer> getUserIds() {
        return userIds;
    }

    public LocalDate getReleaseDate() {
        if (this.releaseDate == null) return null;
        return LocalDate.parse(this.releaseDate);
    }

    public void delete() {

    }
}
