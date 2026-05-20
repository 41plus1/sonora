package com.sonora.ui.theme.themes;

import com.sonora.ui.theme.ThemeFactory;

public class DarkThemeFactory implements ThemeFactory {
    @Override public String getMainColor() { return "#121212"; }
    @Override public String getSecondaryColor() { return "#181818"; }
    @Override public String getTertiaryColor() { return "#222222"; }
    @Override public String getAccentColor() { return "#1DB954"; }
    @Override public String getAccentHover() { return "#1ed760"; }
    @Override public String getTextColor() { return "#FFFFFF"; }
    @Override public String getTextSecondary() { return "#B3B3B3"; }
    @Override public String getBorderColor() { return "#282828"; }
    @Override public String getCardHoverColor() { return "#282828"; }
}