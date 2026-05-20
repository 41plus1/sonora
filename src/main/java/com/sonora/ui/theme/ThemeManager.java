package com.sonora.ui.theme;

import com.sonora.ui.theme.themes.DarkThemeFactory;
import com.sonora.ui.theme.themes.LightThemeFactory;
import com.sonora.ui.theme.themes.MidnightThemeFactory;
import javafx.scene.Parent;

public class ThemeManager {
    public enum ThemeType {
        DARK(new DarkThemeFactory()),
        LIGHT(new LightThemeFactory()),
        MIDNIGHT(new MidnightThemeFactory());

        private final ThemeFactory factory;

        ThemeType(ThemeFactory factory) { this.factory = factory; }

        public ThemeFactory getFactory() { return factory; }
    }

    private static ThemeManager instance;
    private ThemeType currentTheme = ThemeType.DARK;

    private ThemeManager() {}

    public static ThemeManager getInstance() {
        if (instance == null) instance = new ThemeManager();
        return instance;
    }

    public void nextTheme() {
        ThemeType[] themes = ThemeType.values();
        currentTheme = themes[(currentTheme.ordinal() + 1) % themes.length];
        applyCurrentTheme();
    }

    public void applyCurrentTheme() {
        javafx.scene.Scene scene = com.sonora.controller.Main.getInstance().getMainScene();
        if (scene == null) return;

        ThemeFactory f = currentTheme.getFactory();

        StringBuilder style = new StringBuilder();
        style.append("-fx-main-bg: ").append(f.getMainColor()).append("; ");
        style.append("-fx-secondary-bg: ").append(f.getSecondaryColor()).append("; ");
        style.append("-fx-tertiary-bg: ").append(f.getTertiaryColor()).append("; ");
        style.append("-fx-accent-color: ").append(f.getAccentColor()).append("; ");
        style.append("-fx-accent-hover: ").append(f.getAccentHover()).append("; ");
        style.append("-fx-text-primary: ").append(f.getTextColor()).append("; ");
        style.append("-fx-text-secondary: ").append(f.getTextSecondary()).append("; ");
        style.append("-fx-border-main: ").append(f.getBorderColor()).append("; ");
        style.append("-fx-card-hover-bg: ").append(f.getCardHoverColor()).append("; ");

        scene.getRoot().setStyle(style.toString());
    }

    public void setupThemedComponent(Parent root) {
        ThemeFactory f = currentTheme.getFactory();

        root.setStyle(String.format(
                "-fx-main-bg: %s; -fx-secondary-bg: %s; -fx-tertiary-bg: %s; " +
                        "-fx-accent-color: %s; -fx-text-primary: %s; -fx-text-secondary: %s; " +
                        "-fx-border-main: %s; -fx-card-hover-bg: %s;",
                f.getMainColor(), f.getSecondaryColor(), f.getTertiaryColor(),
                f.getAccentColor(), f.getTextColor(), f.getTextSecondary(),
                f.getBorderColor(), f.getCardHoverColor()
        ));

        String css = getClass().getResource("/ui/style.css").toExternalForm();
        if (!root.getStylesheets().contains(css)) {
            root.getStylesheets().add(css);
        }
    }
}