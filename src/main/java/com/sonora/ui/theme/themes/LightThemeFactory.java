package com.sonora.ui.theme.themes;

import com.sonora.ui.theme.ThemeFactory;

public class LightThemeFactory implements ThemeFactory {
    @Override public String getMainColor() { return "#F5F5F5"; }
    @Override public String getSecondaryColor() { return "#FFFFFF"; }
    @Override public String getTertiaryColor() { return "#EBEBEB"; }
    @Override public String getAccentColor() { return "#1DB954"; }
    @Override public String getAccentHover() { return "#19A34A"; }
    @Override public String getTextColor() { return "#121212"; }
    @Override public String getTextSecondary() { return "#5E5E5E"; }
    @Override public String getBorderColor() { return "#DCDCDC"; }
    @Override public String getCardHoverColor() { return "#F0F0F0"; }
}