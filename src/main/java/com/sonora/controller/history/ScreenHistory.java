package com.sonora.controller.history;

import java.util.ArrayList;
import java.util.List;

public final class ScreenHistory {

    private static final List<ScreenHistoryNode> history = new ArrayList<>();

    private ScreenHistory() {}

    public static void push(ScreenHistoryNode node) {
        history.add(node);
    }

    public static void goBack() {
        history.removeLast();
    }

    public static boolean isEmpty() {
        return history.isEmpty();
    }

    public static boolean hasOneElement() {
        return history.size() == 1;
    }

    public static ScreenHistoryNode getCurrentScreen() {
        return history.getLast();
    }
}

