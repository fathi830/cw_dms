package com.comp2042.view;

import com.comp2042.controller.Direction;
import com.comp2042.model.Snake;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;

import java.awt.Point;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SnakeRenderer {
    private final ImageView imageHead = new ImageView(new Image("resources/views/res/snakehead.png"));
    private final ImageView imageBody = new ImageView(new Image("resources/views/res/snakebody.png"));
    private final ImageView imageTurn = new ImageView(new Image("resources/views/res/snaketurnleft.png"));
    private final ImageView imageTail = new ImageView(new Image("resources/views/res/snaketail.png"));

    // Rotated sprites are rendered once and reused
    private final Map<String, Image> spriteCache = new HashMap<>();

    public SnakeRenderer(int width, int height) {
        // size no longer needed; constructor kept so callers don't change
    }

    public void draw(GraphicsContext gc, Snake snake, double cellSize, double fullScale) {
        double size = cellSize * fullScale;
        List<Point> body = snake.getBody();   // copy once, not per segment
        Point head = snake.getHead();

        for (int i = 0; i < body.size(); i++) {
            Point p = body.get(i);
            gc.drawImage(spriteForSegment(body, head, i), p.x * size, p.y * size, size, size);
        }

        Image headSprite = sprite("head", imageHead, snake.getDirection().getAngle());
        gc.drawImage(headSprite, head.x * size, head.y * size, size, size);
    }

    private Image spriteForSegment(List<Point> body, Point head, int i) {
        Point cur = body.get(i);
        Point towardHead = (i == body.size() - 1) ? head : body.get(i + 1);
        Direction toHead = dirTo(cur, towardHead);

        // Tail: points at the segment in front of it
        if (i == 0) {
            return sprite("tail", imageTail, toHead == null ? 0 : toHead.getAngle());
        }

        Direction toTail = dirTo(cur, body.get(i - 1));

        // Straight piece (also the fallback if neighbours are unknown, e.g. right after a crash)
        if (toTail == null || toHead == null || toTail.isOpposite(toHead)) {
            boolean vertical = toTail == Direction.UP || toTail == Direction.DOWN;
            return sprite("body", imageBody, vertical ? 0 : 270);
        }

        return sprite("turn", imageTurn, bendAngle(toTail, toHead));
    }

    /** snaketurnleft.png at 0° connects DOWN + LEFT; rotate clockwise from there. */
    private int bendAngle(Direction a, Direction b) {
        boolean up = a == Direction.UP || b == Direction.UP;
        boolean left = a == Direction.LEFT || b == Direction.LEFT;
        boolean down = a == Direction.DOWN || b == Direction.DOWN;

        if (down && left) return 0;
        if (up && left) return 90;
        if (up) return 180;   // up + right
        return 270;           // down + right
    }

    /** Direction from one cell to an adjacent cell, handling border wrapping. */
    private Direction dirTo(Point from, Point to) {
        int dx = to.x - from.x;
        int dy = to.y - from.y;
        if (dx > 1) dx = -1; else if (dx < -1) dx = 1;
        if (dy > 1) dy = -1; else if (dy < -1) dy = 1;
        return Direction.fromDelta(dx, dy);
    }

    private Image sprite(String name, ImageView view, double angle) {
        return spriteCache.computeIfAbsent(name + angle, k -> {
            view.setRotate(angle);
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            return view.snapshot(params, null);
        });
    }
}