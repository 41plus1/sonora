package com.sonora.ui.bar;

import com.sonora.controller.Main;
import com.sonora.ui.theme.ThemeFactory;
import com.sonora.ui.theme.ThemeManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

public class SearchBar extends Bar {
    @FXML private TextField inputSearch;
    @FXML private Button themeButton;

    public SearchBar() {
        super("/ui/bar/SearchBar.fxml");
    }

    @Override
    public void setInfos() {
        ThemeManager.getInstance().applyCurrentTheme();
    }

    @Override
    public void setButtons() {
        inputSearch.setOnAction(event -> {
            String searchText = inputSearch.getText().trim();

            if (!searchText.isBlank()) {
                Main.getInstance().changeScreen("search", -2, searchText, true);
                inputSearch.setText("");
            }
        });

        themeButton.setOnAction(e -> ThemeManager.getInstance().nextTheme());
    }
}