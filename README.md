# Snake Game – COMP2042 Coursework (Software Maintenance and Extension)

**Student:** Muhammad Fathi Bin Ahmad @ Ahmad Nasir **Student ID:** 20814284

This project is a maintained and extended version of a classic Snake game, written in Java with JavaFX.
The original code came from https://github.com/kooitt/CW2026.

> Lines marked **[TODO]** must be filled in or checked by me before I submit.

---

## 1. GitHub

https://github.com/fathi830/cw_dms

The repository is public. If it is private, the user `kooitt` is added as a collaborator.

Branches used: `main` (stable), `refactoring`, `bugFixing`, and feature branches [TODO: add feature branch names].
All work was merged into `main` with GitHub Pull Requests.

---

## 2. Compilation Instructions

**What you need**

- JDK: OpenJDK 27 (the version I used) 
- Maven 3.x (IntelliJ IDEA has it built in)
- JavaFX 25.0.1 and JUnit 5.14.0. Maven downloads them automatically, so no manual setup is needed.

**Steps**

1. Clone the project: `git clone [repository link]`
2. Open IntelliJ IDEA, choose **File → Open**, and select the `pom.xml` file. Choose **Open as Project**.
3. Wait until Maven finishes loading the dependencies.
4. Set the **Project SDK** to the JDK in the list above (**File → Project Structure → Project**).
5. Run the game with `mvn Plugins javafx:run`.
6. To run all tests: open a terminal in the project folder and run `mvn clean test`, or right-click the `src/test` folder in IntelliJ and choose **Run All Tests**.

No file path from my own computer is used. Images and sounds are loaded from the `resources` folder on the classpath.

---

## 3. How to Play

| Key | Action |
|---|---|
| Arrow keys | Move the snake (the first arrow key press starts the game) |
| `P` | Pause |
| `TAB` | Restart the game |
| `+` or `=` | Fullscreen |
| `-` | Leave fullscreen |
| `ESC` | Go back to the main menu |

Coins in the game: red (5 points), gold (15 points), rainbow (makes the game faster), blue (the snake can pass through walls for one coin), silver (adds random obstacles).

---

## 4. Implemented and Working Properly

### 4.1 Maintenance: bug fixes

| Problem | Fix | Commit |
|---|---|---|
| The snake could turn 180° back into itself (the key check compared `DOWN` with `DOWN` instead of `UP`) | Corrected the key check in `InputHandler` | `6cdec75` |
| Rainbow coin never appeared (`ran == 1` was written twice in the coin creation code) | The creation logic is in `CoinFactory` with the correct values | `6cdec75`, `ee4d57a` |
| Obstacles were placed in wrong positions (the x value was shifted by one, so they could be outside the grid and never appeared in the first column) and could overlap each other | Positions are now chosen only inside the grid and not on a used cell | `4d08fdb` |
| The snake was drawn too big in fullscreen (`fullScale` was multiplied twice) | Scale is used once | `4d08fdb` |
| The turn information was not cleared after a reset or exit | Later replaced completely (see `SnakeRenderer` in section 4.2) | `4d08fdb` |
| No sound when the snake ate a coin | Added `SoundManager` and fixed the sound path | `e136c78`, `66290e2` |
| A missing line in `resetInput()` | Added the line | `50ec8ef` |
| `Obstacle.newObstacles` could loop forever when the board was full | Choose from a list of free cells, stop when the list is empty | `0a340b7` |
| The snake could go through an obstacle after it wrapped around the border (the obstacle was checked before the wrap) | The obstacle is checked after the wrap | `84aa985` |
| After a reset the game could be won too early (the max score was not restored after silver coins) | `resetScore()` restores the max score | `8fac5b7` |
| The snake kept moving after the player won | `tick()` stops when the game is won | `6963beb` |
| `Coin` created a new `Random` object in every loop turn | One shared `Random` | `4a696a6` |
| An unknown difficulty character left the speed at 0 | The `Difficulty` enum makes invalid values impossible | `113d7ee` |

### 4.2 Maintenance: refactoring

**Naming and structure**

- Renamed `snek` to `snake` (`2aa44cd`) and `getDead()` to `isDead()` (`be4b149`, boolean getters use `is`). Fixed typos such as `initalize` and `utill` (`50ec8ef`).
- Made public fields private and added getters (`52120cc`).
- Created the packages `model`, `view`, `controller` (`37530c5`), later also `model.coins` and `util`. This follows the MVC idea: the model has the rules, the view draws, the controller connects them.

**Code smells removed**

- Dead code removed: `calculateBonusScore`, `legacyScoreMultiplier`, `unusedObstacleCount`, unused imports and fields (`cf2e5b5`, `bfd08a3`).
- Magic numbers replaced with constants (`16bc22d`, `9232487`).
- Duplicate code: helper methods in `Snake` (`97f1267`), the same image code copied five times in `GameView` (`66ebb7d`), and coin subclasses with their own getters (`a0118b9`, they now pass values with `super`).
- Long parameter list in `GameView.drawGrid` (two unused parameters and one repeated field) (`4c9ca55`).
- Long lambda in `GameController`: logic moved into `tick()` and `handleCoinEaten()` (Extract Method) (`8d73c4f`).
- `Snake.ateCoin()` both answered a question and changed the snake. It is now `isOnCoin()` (query) and `removeTail()` (command) (`0dece4d`).
- Primitive obsession: direction as `char`/`int`/`KeyCode` became the `Direction` enum (`b472939`, `df9a814`). Difficulty as `char` became the `Difficulty` enum (`113d7ee`).
- `Snake.move()` had four almost equal `case` blocks. It is now one block that uses the `dx` and `dy` of the `Direction`.
- Global static state removed: `InputHandler` had `public static` key fields that the view also used. Now `InputHandler` keeps a `Direction` and the view does not know about it.
- Snake bends: the old code used a `turnArray` that was filled at the right moment by the input code, so it could be wrong. Now `SnakeRenderer` finds the shape of every body piece from its two neighbours. Rotated images are cached, so they are not created again in every frame.
- View data inside the model: `Color`, `Image` and `ImageView` were removed from `Snake`, `Coin`, `Obstacle` and `Game`. The cell size and colors are now in the view (`c3887a6`, `a13df9b`).
- Large class `GameView`: drawing code moved to `CoinRenderer` and `ObstacleRenderer`, like the existing `SnakeRenderer` (`bcf4530`).
- Encapsulation: `Obstacle` no longer gives out its real list. It has `add`, `contains`, `isEmpty`, `getCount`, and `getObstacles()` returns a copy (`0a6ca6a`).

### 4.3 Design principles and patterns

| Principle / pattern | Where | Why |
|---|---|---|
| **Single Responsibility** | `InputHandler` (keys only), `SnakeRenderer`, `CoinRenderer`, `ObstacleRenderer` (drawing only), `Difficulty` (difficulty rules only), `SoundManager` (sound only) | Each class has one reason to change |
| **Open/Closed + polymorphism** | `Coin.applyEffect(...)` is overridden by each coin type (`fdd192c`) | The old `powerCoin()` checked `coin.getClass()` for each type. Now a new coin type does not need a change in `GameController` |
| **Liskov Substitution** | `GoldCoin`, `BlueCoin`, `RainbowCoin`, `SilverCoin` can replace `Coin` everywhere | The controller only uses the `Coin` type |
| **Interface Segregation** | `SpeedControl` has one method. `GameObserver` has three small methods | A class only depends on what it needs |
| **Dependency Inversion** | Coins depend on `SpeedControl`, not on `GameController` (`4f009ed`). `GameController` gets the `ViewManager` in its constructor (`8d73c4f`). The model sends events through `GameObserver` | The model does not depend on the controller or the view |
| **Observer pattern** | `Game` (subject), `GameObserver`, `GameView` (observer) (`68c45c2`) | Score, game over and win messages are sent to the view without the model knowing the view |
| **Factory (simple factory)** | `CoinFactory` (`ee4d57a`) | Coin creation is in one place. The overloaded method with a `Random` parameter makes it testable (`34c539f`) |
| **MVC** | Packages `model`, `view`, `controller` | The rules are separate from the screen |
| **Encapsulation** | `Obstacle`, `Snake` (`getBody()` and `getHead()` return copies), private fields | Outside code cannot break the internal state |

### 4.4 Tests (JUnit 5)

All tests are in `src/test/java/com/comp2042/...` and do not need the JavaFX window. [TODO: confirm that `mvn clean test` is green before you submit, and write the number of tests here.]

| Test class | What is tested |
|---|---|
| `DirectionTest` | `isOpposite`, `fromDelta` (also invalid values and `null`), angles |
| `SnakeTest` | Start state, moving in all four directions, `null` direction, `isOnCoin`, `removeTail`, growth, wall crash, obstacle crash, border wrap in all directions, `ignoreBorders`, hitting its own body, short snake (no crash), obstacle after a wrap, defensive copies |
| `GameTest` | Difficulty settings, score and observers, win condition, `decMaxScore`, restoring the max score after reset |
| `ObstacleTest` | Start state, count and positions, the 50 obstacle limit, zero amount, `reset`, full board (with a timeout), copy of the list, duplicate and outside-grid `add` |
| `CoinTest` | Coin spawn rules, points and images of each coin, effects of blue, rainbow (with a fake `SpeedControl`) and silver coin |
| `CoinFactoryTest` | Power-up on/off, no silver coin when obstacles exist, `null` game, exact coin type for each `Random` value |

[TODO: also list `DifficultyTest` and `BoardViewTest` only if these files exist in your project.]

Classes that need JavaFX objects (`GameController`, `GameView` and the renderers) were checked by playing the game: moving, eating every coin type, pause, reset, fullscreen and `ESC` to the menu.

### 4.5 Extensions (new features)

[TODO: fill this in after the features are finished. For each feature write: what it does, which classes it uses, why it is a good design, and which tests cover it. Example:]

- **[Feature name]**: [short description]. Classes: [list]. Tests: [list]. Branch: `feature/[name]`.

---

## 5. Implemented but Not Working Properly

[TODO: write "None that I know of" or list every feature that has a problem, and explain the problem.]

---

## 6. Features Not Implemented

[TODO: list the ideas that you did not finish, and say why (for example: not enough time).]

---

## 7. New Java Classes

Main code (`src/main/java/com/comp2042/...`)

| Class | Package | Purpose |
|---|---|---|
| `Direction` | `model` | Enum for UP, DOWN, LEFT, RIGHT with movement values, image angle and `isOpposite` / `fromDelta` |
| `Difficulty` | `model` | Enum for EASY, NORMAL, HARD with speed and border rule |
| `SpeedControl` | `model` | Small interface so coins can change the game speed without knowing the controller |
| `GameObserver` | `model` | Interface for the Observer pattern (score, win, game over) |
| `CoinFactory` | `model.coins` | Creates coins (normal or power-up) |
| `InputHandler` | `controller` | Reads the keys and keeps the current `Direction` |
| `SnakeRenderer` | `view` | Draws the snake (head, body, bends, tail) |
| `CoinRenderer` | `view` | Draws the coin and keeps loaded images |
| `ObstacleRenderer` | `view` | Draws the obstacles |
| `SoundManager` | `util` | Plays the coin sound |

Test code (`src/test/java/com/comp2042/...`): `DirectionTest`, `SnakeTest`, `GameTest`, `ObstacleTest`, `CoinTest`, `CoinFactoryTest` [TODO: add other test classes and the classes of the new features].

---

## 8. Modified Java Classes

| Class | What changed | Why |
|---|---|---|
| `Main` | Fixed a method name typo | Readability |
| `ViewManager` | Fixed the typo `initalizeMainMenu` and made the game window resizable | Readability and fullscreen |
| `MainMenuController` | Uses the `Difficulty` enum, gets the cell size from `GameView`, gives `ViewManager` to `GameController` | Remove `char` and view data from the model, clear dependencies |
| `Game` | Uses `Difficulty`, sends events to observers, restores the max score on reset, no `Color` or cell size | Remove the if/else chain and bugs, keep the model free of JavaFX |
| `Snake` | Uses `Direction`, no images or colors, `isOnCoin` and `removeTail`, obstacle checked after a wrap, `null` check, private helper methods | Remove duplicate code and hidden side effects, fix bugs |
| `Obstacle` | Chooses from free cells, constants, encapsulated list with small methods, no `Color` | Fix the endless loop, protect the data |
| `Coin` | Moved to `model.coins`, takes points and image path, has `applyEffect`, one shared `Random`, no `Image` | Polymorphism, no JavaFX in the model |
| `GoldCoin`, `BlueCoin`, `RainbowCoin`, `SilverCoin` | Moved to `model.coins`, pass values to the parent with `super`, each one has its own effect | Remove repeated getters and the class checks in the controller |
| `GameController` | Game loop in `tick()`, `handleCoinEaten()`, `Timeline` built in the constructor, `final` fields, `ViewManager` injected, implements `SpeedControl`, key handling moved out, stops after a win | Smaller methods, clear dependencies |
| `GameView` | Implements `GameObserver`, private fields with getters, uses the three renderers, owns colors and cell size, fullscreen label sizes moved here, clearer variable names | SRP, encapsulation |

---

## 9. Unexpected Problems

- **Snake bends broke after the `Direction` change.** The old bends depended on `InputHandler` static keys and on the timing of `turnDir()`. When the input changed, the turn array stayed empty and the body looked cut at every turn. Solution: remove the turn array and calculate each bend from the neighbour pieces.
- **A test of mine was wrong.** The "wrap down" test used the wrong number of steps (the snake reaches the bottom row after 9 steps, not 10). I fixed the test by calculating the steps from the grid size.
- **`null` direction changed the snake.** `move(null)` added a body piece before it failed. Solution: check `null` as the first line.
- **`Direction` was in the wrong package.** It was first in `controller`, but `Snake` (model) needs it. I moved it to `model` so dependencies go from controller and view to the model.
- **Testing without JavaFX.** Many classes had JavaFX types, so tests could not run easily. Removing `Color`, `Image` and controller types from the model made it possible to test it in a normal JUnit test.

---

## 10. Known Limitations

- `CoinFactory` still uses an `if / else if` chain, so adding a new coin means editing the factory (the Open/Closed Principle is only partly followed there).
- `GameView` still creates the labels and handles fullscreen, besides observing the game.
- `Direction.getAngle()` is a drawing detail inside the model. A cleaner design would keep the angles in the renderer.
- `ateCoin` was split, but the snake code still uses `java.awt.Point` inside a JavaFX project.
- The `Coin` constructor picks a random free cell in a loop. This is safe in normal play because the game is won before the board is full.
- `SoundManager` is a concrete class without an interface.
- `GameController` and the renderers have no unit tests because they need JavaFX objects.

---

## 11. Git Workflow

- `main` holds the stable version. Work was done on branches (`refactoring`, `bugFixing`, [TODO: feature branches]) and merged with Pull Requests (#1 to #[TODO: last number]).
- Commit messages say what the problem was and what the fix is.

---

## 12. AI Use

I used generative AI (Gemini and Claude) for ideas, explanations, refactoring suggestions and test code. I checked, changed and tested the code myself, and I can explain every class. The full details are in the COMP2042 AI Use Declaration Form. [TODO: make sure that this section and the form say the same thing.]

---

## 13. Other Deliverables

- `Design.pdf`: class diagram of the final code
- `Javadoc/`: generated Javadoc
- `Demo.mp4`: demonstration video (maximum 3 minutes)