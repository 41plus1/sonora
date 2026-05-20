package com.sonora.controller;

import com.sonora.controller.history.ScreenHistory;
import com.sonora.controller.history.ScreenHistoryNode;
import com.sonora.ui.bar.PlayerBar;
import com.sonora.ui.bar.SearchBar;
import com.sonora.ui.bar.SideBar;
import com.sonora.ui.screen.*;
import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;

import java.util.Map;

public class Main extends Application {
    private static Main instance;

    interface ScreenFactory {
        Screen create(int id, String search);
    }

    private final Map<String, ScreenFactory> screenFactories = Map.of(
            "home", HomeScreen::new,
            "search", SearchScreen::new,

            "album", AlbumScreen::new,
            "playlist", PlaylistScreen::new,

            "user", UserScreen::new
    );

    @FXML private VBox screenBox;
    @FXML private HBox playerBarBox;
    @FXML private HBox searchBarBox;
    @FXML private VBox sideBarBox;

    private Scene mainScene;

    private SearchBar searchBar;
    private PlayerBar playerBar;
    private SideBar sideBar;

    @Override
    public void start(Stage stage) throws Exception {
        instance = this;

        // Show login screen first
        if (!showLoginScreen(stage)) {
            stage.close();
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/Main.fxml"));
        loader.setController(this);

        mainScene = new Scene(loader.load());

        stage.setScene(mainScene);
        stage.setTitle("Sonora - " + UserSession.getInstance().getCurrentUser().getUsername());
        stage.setMaximized(true);
        stage.show();

        renderBars();
        this.changeScreen("home", -1, "", true);
    }

    public static Main getInstance() {
        return instance;
    }

    public Scene getMainScene() { return mainScene; }

    private boolean showLoginScreen(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/LoginScreen.fxml"));
        LoginController loginController = new LoginController();
        loader.setController(loginController);

        Stage loginStage = new Stage();
        loginStage.setScene(new Scene(loader.load()));

        loginStage.setTitle("Sonora - Login");
        loginStage.setResizable(false);

        loginStage.setWidth(520);
        loginStage.setHeight(620);
        loginStage.centerOnScreen();

        loginController.setStage(loginStage);
        loginController.setMainController(this);

        loginStage.showAndWait();

        return loginController.isLoginSuccessful();
    }

    public static void main(String[] args) {
        launch(args);
    }

    public void changeScreen(String type, int id, String search, boolean newScreen) {
        //new screen
        if (newScreen) {
            if (!ScreenHistory.isEmpty()) {
                ScreenHistoryNode currentScreenNode = ScreenHistory.getCurrentScreen();

                if (type.equals(currentScreenNode.getType()) && id == currentScreenNode.getId() && search.equals(currentScreenNode.getSearch())) {
                    return;
                }
            }

            ScreenHistory.push(new ScreenHistoryNode(type, id, search));
        }
        // going back on history screen
        else {
            if (ScreenHistory.hasOneElement()) {
                return;
            }

            ScreenHistory.goBack();
        }

        //rendering "next" screen (new or not)
        renderScreen(ScreenHistory.getCurrentScreen());
    }

    public void reloadCurrentScreen() {
        renderScreen(ScreenHistory.getCurrentScreen());
    }

    public void renderScreen(ScreenHistoryNode screenHistoryNode) {
        screenBox.getChildren().clear();

        Screen screen = loadScreen(screenHistoryNode);
        Node screenRoot = screen.getRoot();

        VBox.setVgrow(screenRoot, Priority.ALWAYS);

        screenBox.getChildren().add(screenRoot);
    }

    public Screen loadScreen(ScreenHistoryNode screenHistoryNode) {
        String screenType = screenHistoryNode.getType();
        int screenIdInfo = screenHistoryNode.getId();
        String screenSearch = screenHistoryNode.getSearch();

        ScreenFactory factory = screenFactories.get(screenType);

        if (factory == null) { throw new IllegalArgumentException("Invalid type: " + screenType); }

        return factory.create(screenIdInfo, screenSearch);
    }

    public void renderBars() {
        this.searchBar = new SearchBar();
        this.playerBar = new PlayerBar();
        this.sideBar = new SideBar();

        //search
        searchBarBox.getChildren().clear();

        HBox.setHgrow(searchBar.getRoot(), Priority.ALWAYS);
        searchBarBox.getChildren().add(searchBar.getRoot());

        //player bar
        playerBarBox.getChildren().clear();

        HBox.setHgrow(playerBar.getRoot(), Priority.ALWAYS);
        playerBarBox.getChildren().add(playerBar.getRoot());

        //sidebar
        sideBarBox.getChildren().clear();

        VBox.setVgrow(sideBar.getRoot(), Priority.ALWAYS);
        sideBarBox.getChildren().add(sideBar.getRoot());
    }

    public PlayerBar getPlayerBar() {
        return playerBar;
    }

    public SideBar getSideBar() {
        return sideBar;
    }
}