package com.sonora.model.media;

public class Media {
    private int id;
    private String name;
    private int duration;
    private String cover;
    private String filePath;

    public Media(int id, String name, int duration, String cover, String filePath) {
        this.id = id;
        this.name = name;
        this.duration = duration;
        this.cover = cover;
        this.filePath = filePath;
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

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public String getCover() {
        return cover;
    }

    public void setCover(String cover) {
        this.cover = cover;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
}
