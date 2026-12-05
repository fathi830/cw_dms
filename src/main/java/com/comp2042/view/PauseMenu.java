package com.comp2042.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** The box that opens when the game is paused. */
public class PauseMenu extends VBox {
    private static final String STYLESHEET = "resources/views/styling.css";

    /**
     * Builds the box with its four buttons.
     *
     * @param actions what the buttons do
     */
    public PauseMenu(PauseActions actions) {
        getStylesheets().add(STYLESHEET);
        setAlignment(Pos.CENTER);
        setSpacing(12);
        setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);   // only as big as its content
        setStyle("-fx-background-color: #feffe4; -fx-border-color: #3a3a3a;"
                + " -fx-border-width: 3; -fx-padding: 20;");
        setVisible(false);

        Label title = new Label("PAUSED");
        title.setId("pauseTitle");

        Button resumeButton = createButton("Resume");
        resumeButton.setOnAction(event -> actions.onResume());

        Button restartButton = createButton("Restart");
        restartButton.setOnAction(event -> actions.onRestart());

        Button menuButton = createButton("Menu");
        menuButton.setOnAction(event -> actions.onQuitToMenu());

        Button exitButton = createButton("Exit");
        exitButton.setOnAction(event -> actions.onExit());

        getChildren().addAll(title, resumeButton, restartButton, menuButton, exitButton);
    }

    /**
     * [private]
     * Makes a button of the menu size.
     *
     * @param text the text on the button
     * @return the button
     */
    private Button createButton(String text) {
        Button button = new Button(text);
        button.setPrefSize(115, 39);          // same size as the main menu buttons
        button.setFocusTraversable(false);    // keys cannot select a button, only the mouse
        return button;
    }
}