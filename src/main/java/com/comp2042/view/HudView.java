package com.comp2042.view;

import com.comp2042.model.Game;
import com.comp2042.model.GameObserver;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** The labels on top of the board. It listens to the game and updates them. */
public class HudView implements GameObserver {
    private static final String STYLESHEET = "resources/views/styling.css";

    // The same sizes as in styling.css
    private static final double BIG_FONT_SIZE = 30;
    private static final double SMALL_FONT_SIZE = 14;
    private static final double COUNTDOWN_FONT_SIZE = 60;

    private final Game game;
    private final Label gameOverLabel;
    private final Label gameWonLabel;
    private final Label scoreLabel;
    private final Label coinsEatenLabel;
    private final Label highScoreLabel;
    private final Label countdownLabel;
    private final VBox statsBox;

    public HudView(Game game) {
        this.game = game;

        gameOverLabel = createLabel("gameOverLabel", "GAME OVER");
        gameOverLabel.setVisible(false);

        gameWonLabel = createLabel("gameWonLabel", "YOU WON!");
        gameWonLabel.setVisible(false);

        scoreLabel = createLabel("scoreLabel", "Score: " + game.getScorePoints());
        coinsEatenLabel = createLabel("coinsEatenLabel", coinsText(game.getCoinsEaten()));

        highScoreLabel = createLabel("highScoreLabel", "Best: " + game.getHighScore());
        highScoreLabel.setMouseTransparent(true);

        countdownLabel = createLabel("countdownLabel", "");
        countdownLabel.setVisible(false);
        countdownLabel.setMouseTransparent(true);

        // the coins label is above the score label, both in the bottom right corner
        statsBox = new VBox(coinsEatenLabel, scoreLabel);
        statsBox.setAlignment(Pos.CENTER_RIGHT);
        statsBox.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        statsBox.setMouseTransparent(true);

        game.addObserver(this);
    }

    /** Puts the labels in the pane and sets where each one goes. */
    public void addTo(StackPane pane) {
        pane.getChildren().addAll(gameOverLabel, gameWonLabel, highScoreLabel, statsBox, countdownLabel);
        StackPane.setAlignment(gameOverLabel, Pos.TOP_CENTER);
        StackPane.setAlignment(gameWonLabel, Pos.TOP_CENTER);
        StackPane.setAlignment(highScoreLabel, Pos.BOTTOM_LEFT);
        StackPane.setAlignment(statsBox, Pos.BOTTOM_RIGHT);
    }

    public void showCountdown(int seconds) {
        countdownLabel.setText(String.valueOf(seconds));
        countdownLabel.setVisible(true);
    }

    public void hideCountdown() {
        countdownLabel.setVisible(false);
    }

    /** Makes the text bigger or smaller, like the board. 1 is the normal size. */
    public void setScale(double scale) {
        gameOverLabel.setStyle(fontSize(BIG_FONT_SIZE, scale));
        gameWonLabel.setStyle(fontSize(BIG_FONT_SIZE, scale));
        scoreLabel.setStyle(fontSize(SMALL_FONT_SIZE, scale));
        coinsEatenLabel.setStyle(fontSize(SMALL_FONT_SIZE, scale));
        highScoreLabel.setStyle(fontSize(SMALL_FONT_SIZE, scale));
        countdownLabel.setStyle(fontSize(COUNTDOWN_FONT_SIZE, scale));
    }

    @Override
    public void onScoreChanged(int newScore) {
        scoreLabel.setText("Score: " + newScore);
    }

    @Override
    public void onGameWon(boolean won) {
        gameWonLabel.setVisible(won);
    }

    @Override
    public void onGameOver(boolean isOver) {
        gameOverLabel.setVisible(isOver);
    }

    @Override
    public void onCoinsEatenChanged(int coinsEaten) {
        coinsEatenLabel.setText(coinsText(coinsEaten));
    }

    @Override
    public void onHighScoreChanged(int highScore) {
        highScoreLabel.setText("Best: " + highScore);
    }

    private Label createLabel(String id, String text) {
        Label label = new Label(text);
        label.setId(id);
        label.getStylesheets().add(STYLESHEET);
        return label;
    }

    private String coinsText(int coinsEaten) {
        int goal = game.getCoinsToWin();
        if (goal <= 0) {
            return "Coins: " + coinsEaten;          // no win goal in this level
        }
        return "Coins: " + coinsEaten + "/" + goal;
    }

    private String fontSize(double baseSize, double scale) {
        return "-fx-font-size: " + (baseSize * scale) + ";";
    }
}