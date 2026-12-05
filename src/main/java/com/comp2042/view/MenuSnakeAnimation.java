package com.comp2042.view;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

/** A small snake that crawls up the main menu again and again. */
public class MenuSnakeAnimation {
    private static final int SEGMENT_SIZE = 30;
    private static final int BODY_PIECES = 6;
    private static final double SECONDS_TO_CROSS = 4.0;
    private static final int FACING_UP_ANGLE = 0;       // head and tail look up
    private static final int VERTICAL_BODY_ANGLE = 0;   // same angle as SnakeRenderer uses

    private final Group snake = new Group();
    private final TranslateTransition crawl;

    /**
     * Creates the snake and its movement.
     *
     * @param paneHeight the height of the menu, where the snake comes in from below
     * @param x          the horizontal place of the snake in the menu
     */
    public MenuSnakeAnimation(double paneHeight, double x) {
        buildSnake();
        snake.setLayoutX(x);
        snake.setMouseTransparent(true);   // the snake never blocks the mouse

        double snakeLength = (BODY_PIECES + 2) * SEGMENT_SIZE;
        crawl = new TranslateTransition(Duration.seconds(SECONDS_TO_CROSS), snake);
        crawl.setFromY(paneHeight);        // starts completely below the bottom edge
        crawl.setToY(-snakeLength);        // ends completely above the top edge
        crawl.setInterpolator(Interpolator.LINEAR);   // same speed all the time
        crawl.setCycleCount(Animation.INDEFINITE);    // forever
    }

    /**
     * Gives the snake.
     *
     * @return the node to put in the menu
     */
    public Node getNode() {
        return snake;
    }

    /** Starts the movement. */
    public void start() {
        crawl.play();
    }

    /** Stops the snake where it is. */
    public void pause() {
        crawl.pause();
    }

    /** Continues from the place where the snake stopped. */
    public void resume() {
        crawl.play();
    }

    /** [private]  Makes the head, the body pieces and the tail. */
    private void buildSnake() {
        // The head is at the top, the tail at the bottom, because the snake goes up.
        addPiece("resources/views/res/snakehead.png", FACING_UP_ANGLE, 0);
        for (int i = 1; i <= BODY_PIECES; i++) {
            addPiece("resources/views/res/snakebody.png", VERTICAL_BODY_ANGLE, i);
        }
        addPiece("resources/views/res/snaketail.png", FACING_UP_ANGLE, BODY_PIECES + 1);
    }

    /**
     * Adds one piece.
     *
     * @param imagePath the image
     * @param angle the rotation in degrees
     * @param position the place in the snake, 0 is the first
     */
    private void addPiece(String imagePath, int angle, int position) {
        ImageView piece = new ImageView(new Image(imagePath));
        piece.setFitWidth(SEGMENT_SIZE);
        piece.setFitHeight(SEGMENT_SIZE);
        piece.setRotate(angle);
        piece.setLayoutY(position * SEGMENT_SIZE);   // pieces are under each other
        snake.getChildren().add(piece);
    }
}