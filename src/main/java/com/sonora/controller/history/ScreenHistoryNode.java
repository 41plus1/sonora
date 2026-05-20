package com.sonora.controller.history;

import com.sonora.controller.Main;

public class ScreenHistoryNode {
    private Main main;
    private String type;
    private int id;
    private String search;

    public ScreenHistoryNode(String type, int id, String search) {
        this.main = main;
        this.type = type;
        this.id = id;
        this.search = search;
    }

    public String getType() {
        return type;
    }

    public int getId() {
        return id;
    }

    public String getSearch() {
        return search;
    }
}
