package com.sonora.ui.theme;

public interface ThemeFactory {
    String getMainColor();         //deepest background layer
    String getSecondaryColor();    //surface color for cards, sidebars, and containers
    String getTertiaryColor();     //accent background for headers and input fields
    String getAccentColor();       //branding color for buttons, progress, and active states
    String getAccentHover();       //brighter/different shade for button hover effects
    String getTextColor();         //primary text color (titles and main labels)
    String getTextSecondary();     //muted text color (artist names and metadata)
    String getBorderColor();       //lines, dividers, and component outlines
    String getCardHoverColor();    //feedback color when hovering over list items
}