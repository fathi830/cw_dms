package com.comp2042.view;

import com.comp2042.model.coins.Coin;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.HashMap;
import java.util.Map;

/** Draws the coin. It keeps loaded images so the same file is not loaded again and again. */
public class CoinRenderer {
    private final Map<String, Image> imageCache = new HashMap<>();

    public void draw(GraphicsContext gc, Coin coin, double cellSize, double fullScale) {
        if (!coin.isVisible()) return;

        Image image = getImage(coin.getImagePath());
        double size = cellSize * fullScale - 3 * fullScale;   // a little smaller than a cell

        gc.drawImage(image,
                coin.getPos().x * cellSize * fullScale,
                coin.getPos().y * cellSize * fullScale,
                size,
                size);
    }

    private Image getImage(String path) {
        Image image = imageCache.get(path);
        if (image == null) {
            image = new Image(path);
            imageCache.put(path, image);
        }
        return image;
    }
}