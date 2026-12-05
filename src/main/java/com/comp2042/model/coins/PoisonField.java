package com.comp2042.model.coins;

import com.comp2042.model.Obstacle;
import com.comp2042.model.level.PoisonRule;
import com.comp2042.model.Snake;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/** Keeps the poison coins that lie on the board. They disappear together after a while. */
public class PoisonField {

    /** The steps that the poison stays on the board. */
    public static final int LIFETIME_TICKS = 60;

    /** The smallest number of poison coins in one group. */
    public static final int MIN_AMOUNT = 3;

    /** The biggest number of poison coins in one group. */
    public static final int MAX_AMOUNT = 7;

    /** The chance of the poison field spawn is 1/SPAWN_CHANCE */
    private static final int SPAWN_CHANCE = 4;

    /** Maximum attempt to find free cell (to avoid infinite loop) */
    private static final int MAX_ATTEMPTS = 30;

    private final List<PoisonCoin> poisonCoins = new ArrayList<>();
    private final int width;
    private final int height;
    private final PoisonRule rule;
    private int ticksLeft = 0;

    /**
     * Creates an empty poison field.
     *
     * @param width the width of the grid
     * @param height the height of the grid
     * @param rule when poison may appear
     * @throws NullPointerException if rule is null
     */
    public PoisonField(int width, int height, PoisonRule rule) {
        this.width = width;
        this.height = height;
        this.rule = Objects.requireNonNull(rule, "rule");
    }

    /**
     * Sometimes puts new poison on the board (1 chance in SPAWN_CHANCE), if the level allows it.
     *
     * @param snake the snake to avoid
     * @param currentCoin the coin to avoid
     * @param obstacle the obstacles to avoid
     * @param random the random source (tests can use a fixed one)
     */
    public void maybeSpawn(Snake snake, Coin currentCoin, Obstacle obstacle, Random random) {
        if (!rule.allows(!obstacle.isEmpty()) || !poisonCoins.isEmpty() || random.nextInt(SPAWN_CHANCE) != 0) {
            return;
        }
        int amount = MIN_AMOUNT + random.nextInt(MAX_AMOUNT - MIN_AMOUNT + 1);
        spawn(snake, currentCoin, obstacle, amount);
    }

    /**
     * Puts the given number of poison coins on free cells and restarts the timer.
     *
     * @param snake the snake to avoid
     * @param currentCoin the coin to avoid
     * @param obstacle the obstacles to avoid
     * @param amount how many poison coins to place
     */
    public void spawn(Snake snake, Coin currentCoin, Obstacle obstacle, int amount) {
        for (int i = 0; i < amount; i++) {
            PoisonCoin poison = createOnFreeCell(snake, currentCoin, obstacle);
            if (poison != null) {
                poisonCoins.add(poison);
            }
        }
        if (!poisonCoins.isEmpty()) {
            ticksLeft = LIFETIME_TICKS;
        }
    }

    /** Call once for every game step. When the time is over, all poison disappears. */
    public void tick() {
        if (poisonCoins.isEmpty()) {
            return;
        }
        ticksLeft--;
        if (ticksLeft <= 0) {
            poisonCoins.clear();
        }
    }

    /**
     * Tells if there is poison on a cell.
     *
     * @param p the cell to check
     * @return true if there is poison on this cell
     */
    public boolean isPoisonAt(Point p) {
        for (PoisonCoin poison : poisonCoins) {
            if (poison.getPos().equals(p)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Removes the poison on this cell and gives it back.
     *
     * @param p the cell to take the poison from
     * @return the poison coin, or null if there is none on this cell
     */
    public PoisonCoin take(Point p) {
        for (int i = 0; i < poisonCoins.size(); i++) {
            if (poisonCoins.get(i).getPos().equals(p)) {
                return poisonCoins.remove(i);
            }
        }
        return null;
    }

    /** Remove all poison */
    public void clear() {
        poisonCoins.clear();
    }

    /**
     * Counts the poison coins.
     *
     * @return how many there are
     */
    public int getCount() {
        return poisonCoins.size();
    }

    /**
     * Gives all poison coins that lie on the board.
     *
     * @return a copy of the list, so the caller cannot change the real one
     */
    public List<PoisonCoin> getCoins() {
        return new ArrayList<>(poisonCoins);
    }

    /**
     * The Coin constructor already picks a random cell that is not on the snake or on an
     * obstacle. We use it and only check two more rules: not on the current coin, and not on
     * other poison. The attempts are limited, so it can never loop forever.
     *
     * @param snake the snake to avoid
     * @param currentCoin the coin to avoid
     * @param obstacle the obstacles to avoid
     * @return the new poison coin, or null if no free cell was found
     */
    private PoisonCoin createOnFreeCell(Snake snake, Coin currentCoin, Obstacle obstacle) {
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            PoisonCoin candidate = new PoisonCoin(width, height, snake, obstacle);
            Point pos = candidate.getPos();
            if (!pos.equals(currentCoin.getPos()) && !isPoisonAt(pos)) {
                return candidate;
            }
        }
        return null;
    }
}