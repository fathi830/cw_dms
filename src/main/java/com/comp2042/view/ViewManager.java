package com.comp2042.view;

import com.comp2042.Main;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;

/** Makes and keeps the two windows of the program: the main menu and the game. */
public class ViewManager {

    private final Stage primaryStage = new Stage();

    private Stage gameStage;

    private final Image snakeLogo = new Image("resources/views/res/SnakeLogoWhite.png");

    /** Creates the manager. The windows are made later. */
    public ViewManager() {}

    /**
     * Loads the main menu and shows it.
     *
     * @throws IllegalStateException if the FXML file cannot be loaded
     */
    public void initializeMainMenu() {
        AnchorPane root;
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(Main.class.getResource("/resources/views/MainMenu.fxml"));
            root = loader.load();
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot load MainMenu.fxml", exception);
        }

        Scene mainScene = new Scene(root);

        primaryStage.setScene(mainScene);
        primaryStage.setResizable(false);
        primaryStage.getIcons().add(snakeLogo);
        primaryStage.setTitle("Snake Game");
        primaryStage.show();
    }

    /**
     * Gives the window of the main menu.
     *
     * @return the menu window
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    /** Makes a new window for a game. */
    public void initGameStage() {
        gameStage = new Stage();
        gameStage.setTitle("Snake Game");
        gameStage.getIcons().add(snakeLogo);
        gameStage.setResizable(false);
    }

    /**
     * Gives the window of the game.
     *
     * @return the game window, or null before the first game
     */
    public Stage getGameStage() {
        return gameStage;
    }
}
