# Snake Game – COMP2042 Coursework (Software Maintenance and Extension)

**Student:** Muhammad Fathi Bin Ahmad @ Ahmad Nasir **Student ID:** 20814284

This project is a maintained and extended version of a classic Snake game, written in Java with JavaFX.
The original code came from https://github.com/kooitt/CW2026.


---

## 1. GitHub

https://github.com/fathi830/cw_dms

The repository is public. If it is private, the user `kooitt` is added as a collaborator.

All work was done on branches and merged into `main` with GitHub Pull Requests (see section 11).

---

## 2. Compilation Instructions

**What you need**

- JDK: OpenJDK 27 (the version I used)
- Maven 3.x (IntelliJ IDEA has it built in)
- JavaFX 25.0.1 and JUnit 5.14.0. Maven downloads them automatically, so no manual setup is needed.

**Steps**

1. Clone the project: `git clone [repository link]`
2. Open IntelliJ IDEA, choose **File → Open**, select the `pom.xml` file and choose **Open as Project**.
3. Wait until Maven finishes loading the dependencies.
4. Set the **Project SDK** to the JDK above (**File → Project Structure → Project**).
5. Launch the game using the javafx:run on maven (`mvn clean javafx:run`).
6. To run all tests: open a terminal in the project folder and run `mvn clean test`, or right-click `src/test` in IntelliJ and choose **Run All Tests**.


No path from my own computer is used. Images and sounds are loaded from the `resources` folder on the classpath.

---

## 3. How to Play

### Controls

| Key | Action |
|---|---|
| Arrow keys | Turn the snake (you can choose the first direction during the countdown) |
| `P` or `ESC` | Open or close the pause box (Resume, Restart, Menu, Exit) |
| `TAB` | Restart the round |
| `+` or `=` | Fullscreen |
| `-` | Leave fullscreen |
| `M` | Mute or unmute all sounds |

A key that is held down does not repeat pause, mute or restart.

### Levels

The main menu has five levels. The goal is to eat a number of coins. Points do not change the win.

| Level | Speed | Walls | Poison | Obstacles | Coin goal |
|---|---|---|---|---|---|
| Easy | 7.0 | No walls (the snake comes out on the other side) | Never | None | 15 |
| Medium | 8.5 | Walls | Only when obstacles exist | None at the start | 25 |
| Hard | 13.0 | Walls | At any time | None at the start | 35 |
| Extreme | 16.0, then +0.75 after every 5 coins | Walls | At any time | 8 hidden, blinking, moving obstacles from the start | 40 |
| Custom | Chosen: 4 to 25 | Chosen: walls or wrapping | Chosen: never, with obstacles, always (off if power-ups are off) | Chosen: none, or the Extreme type | No goal (play until the snake dies) |

Special coins (power-ups) are on in every fixed level. In the custom level the player can turn them off. Then only red coins appear, and there is no poison.

### Coins

| Coin | Effect |
|---|---|
| Red | 5 points |
| Gold | 15 points |
| Rainbow | 5 points. The game is faster until the next coin is eaten |
| Blue | 5 points. The snake can go through the walls until the next coin is eaten |
| Silver | 5 points. Puts random obstacles on the board. It only appears when there are no obstacles |
| Bonus | 5 points, and it counts as **2 coins** for the goal. It disappears after 40 steps and blinks in the last 15 steps |
| Poison coin | Takes 10 points (never below 0) and makes the snake 3 pieces shorter. It counts as 0 coins. It disappears after 40 steps and blinks in the last 15 steps |

**Poison field:** when the level allows it, after the player eats a coin there is a 1 in 4 chance that 3 to 7 poison coins appear on the board for 60 steps. New poison does not appear while old poison is still there. Poison does not kill the snake, but eating it has the same cost as the poison coin. Hitting poison is better than hitting an obstacle.

**Extreme obstacles:** they are visible for 6 steps, hidden for 14 steps, and then repeat. Hidden obstacles still kill the snake. Every 150 steps they move to new places (never within 5 cells of the head), and they are visible again at once. When the snake dies, all obstacles are shown.

---

## 4. Implemented and Working Properly

### 4.1 Maintenance: bug fixes

| Problem | Fix | Commit |
|---|---|---|
| The snake could turn 180° into itself (the key check compared `DOWN` with `DOWN` instead of `UP`) | Corrected the key check | `6cdec75` |
| Rainbow coin never appeared (`ran == 1` was written twice) | Corrected in the coin creation code | `6cdec75`, `ee4d57a` |
| Obstacles were placed in wrong positions (shifted by one, so they could be outside the grid) and could overlap | Obstacles are only placed on free cells inside the grid | `4d08fdb` |
| The snake was drawn too big in fullscreen (`fullScale` was used twice) | The scale is used once | `4d08fdb` |
| Old turn data was not cleared after reset or exit | Replaced completely by a renderer that finds each bend from the neighbour pieces | `4d08fdb`, `b472939` |
| No sound when the snake ate a coin | Fixed the sound path | `e136c78` |
| A missing line in `resetInput()` | Added the line | `50ec8ef` |
| `Obstacle.newObstacles` could loop forever on a full board | Chooses from a list of free cells | `0a340b7` |
| The snake could go through an obstacle after it wrapped around the border | The obstacle is checked after the wrap | `84aa985` |
| The snake kept moving after the player won | The game loop stops when the game is won | `6963beb` |
| `Coin` created a new `Random` in every loop turn | One shared `Random` | `4a696a6` |
| An unknown difficulty character left the speed at 0 | The `Difficulty` enum makes this impossible | `113d7ee` |
| Poison field did not disappear after `TAB` | `poisonField.clear()` in the reset | `6d6c5c3` |
| Poison groups piled up and kept the old poison alive | No new poison while poison is on the board | `7521b60` |
| Labels got smaller after leaving fullscreen | One scale method for all labels | `ba9b055` |
| The main menu became fullscreen and messy after a fullscreen game | Leave fullscreen before the menu, and `ESC` does not leave fullscreen | `9c4261c` |
| The coins label kept the old number after a restart | `Game.resetScore()` also tells the coins | `76c6307` |
| A single poison coin ignored the poison rule of the level | One `PoisonRule.allows` method used by the factory and the field | `0379d07` |
| The start obstacles were not visible during the first countdown | The board is drawn before the countdown | `cd72a1f` |
| A crash left an extra body piece, and the board was drawn twice | `crash` removes the piece, and the board is drawn once per step | `282908a` |
| Holding `P`, `ESC`, `M` or `TAB` repeated the command | Held keys count once until they are released | `2fdc165` |
| The obstacle list was copied on every step | `Obstacle.contains` | `f7fd0a8` |
| A missing menu or sound file gave a confusing error | Clear error messages | `f3dac69` |
| A speed limit that could never be reached | Removed the dead code | `c87d37c` |

### 4.2 Maintenance: refactoring

**Structure and names**

- `snek` to `snake` (`2aa44cd`), `getDead` to `isDead` (`be4b149`), typos and package names (`50ec8ef`).
- Public fields made private with getters (`52120cc`).
- Packages `model`, `view`, `controller` (`37530c5`), then `model.level` and `model.coins` (`76d44b4`), and `util` renamed to `audio` (`45d3c9a`).

**Code smells removed**

- Dead code: `cf2e5b5`, `bfd08a3`, `5668e6e`, `74c3dce`.
- Magic numbers: `16bc22d`, `9232487`, `d1ad4f9`.
- Duplicate code: `97f1267` (Snake helpers), `66ebb7d` (image code copied five times), `a0118b9` (coin subclasses use `super`), `67086ef` (menu hover methods), `1f33b7a` (`TimedCoin` for `BonusCoin` and `PoisonCoin`).
- Long parameter list in `drawGrid`: `4c9ca55`.
- Long lambda in `GameController`: `8d73c4f`.
- `Snake.ateCoin` changed the snake while its name sounded like a question: split into `isOnCoin` and `removeTail`: `0dece4d`.
- Primitive obsession: direction (`char`, `int`, `KeyCode`) became the `Direction` enum (`b472939`, `df9a814`). Difficulty (`char`) became the `Difficulty` enum (`113d7ee`).
- Global static key state removed from the input code, and key handling moved into `InputHandler` (`b9233e3`, `b472939`).
- Model classes had view data (`Color`, `Image`, cell size): moved to the view (`c3887a6`, `a13df9b`).
- Encapsulation: `Obstacle` no longer gives out its list (`0a6ca6a`). `Coin` fields are final (`f786237`). `Snake.getBody` returns a `List` (`4fcdc59`).
- Hidden link in `MainMenuController`: `buildGameScene` returns the scene (`aa21c6a`).
- `Game` owns the game over state and tells observers only when it changes (`1b6c36d`).

**Large classes split**

- `GameView` (`bcf4530`, `69efba3`): drawing moved to `CoinRenderer`, `ObstacleRenderer` and `SnakeRenderer`. Then `BoardView` (the board) and `HudView` (the labels) were extracted, and `GameView` is now a thin class.
- `GameController` (`a6639fa`, `69efba3`): the rules of one game step moved into the model class `GameWorld`, which returns a `StepResult`. The controller only plays the sound and draws. Its constructor went from 8 to 5 parameters.

### 4.3 Design principles and patterns

| Principle / pattern | Where | Why |
|---|---|---|
| **Single Responsibility** | `GameWorld` (rules), `BoardView` (drawing), `HudView` (labels), `GameView` (screen and fullscreen), `InputHandler` (keys), `SoundManager` (sound), `Countdown`, `BlinkSchedule` | Each class has one reason to change |
| **Open/Closed + polymorphism** | `Coin.applyEffect`, `tick`, `isVisible`, `getCoinCount`, `isHarmful` are overridden by each coin (`fdd192c`). A new level is one new line in `Difficulty` | The old code checked `coin.getClass()` in the controller. Now the controller does not know the coin types |
| **Liskov Substitution** | All coin types replace `Coin`. `CustomLevel` and `Difficulty` replace each other as `LevelSettings` | `Game` and `GameWorld` use only the base type |
| **Interface Segregation** | `SpeedControl`, `GameCommands`, `PauseActions`, `CustomLevelActions` have only a few methods | A class only depends on what it needs |
| **Dependency Inversion** | The world and the coins use `SpeedControl`, not the controller. The views use `PauseActions` and `CustomLevelActions`. `InputHandler` uses `GameCommands`. `Game` uses `LevelSettings`. The controller gets `GameWorld` and `SoundManager` from outside | The model does not depend on the controller or the view |
| **Observer** | `Game` (subject), `GameObserver`, `HudView` (observer) (`68c45c2`) | Score, coins, best score, win and game over reach the screen without the model knowing the view |
| **Factory (simple factory)** | `CoinFactory` (`ee4d57a`). The overload with a `Random` parameter makes it testable (`34c539f`) | Coin creation is in one place |
| **MVC** | `model`, `view`, `controller` packages. The model has no JavaFX code | The rules are separate from the screen |
| **Facade** | `GameView` hides the board, the labels and the pause box behind a few methods | The controller does not know the drawing details |
| **Strategy-style rules** | `LevelSettings`, `PoisonRule`, `ObstacleRule`: the level gives the rules as data | No `if (level == HARD)` in the code |
| **Encapsulation** | `Obstacle`, `Snake` (copies of the head and body), `PoisonField`, final fields | Outside code cannot break the inner state |

### 4.4 Tests (JUnit 5)

All tests are in `src/test/java/com/comp2042/...` and run without a JavaFX window. 

`Tests run: 168, Failures: 0, Errors: 0, Skipped: 0`

| Test class | What is tested |
|---|---|
| `DirectionTest` | `isOpposite`, `fromDelta` (also invalid values and `null`), angles |
| `SnakeTest` | Start state, all directions, `null` direction, `isOnCoin`, `removeTail`, `shrink`, wall crash, obstacle crash, no extra body piece after a crash, wrapping in all directions, `ignoreBorders`, hitting its own body, defensive copies |
| `GameTest` | Level settings, points and observers, coin goal and win, bonus amount (never above the goal), high score, game over state, speed growth, custom level |
| `GameWorldTest` | One game step: moving, eating a coin, eating poison, winning, dying, nothing happens after the end, reset |
| `ObstacleTest` | Count and positions, the limit, full board (with a timeout), copy of the list, `add` rules, start obstacles, blinking, moving, reveal, reset |
| `ObstacleRuleTest`, `BlinkScheduleTest` | Rules and the pattern of visible and hidden steps, wrong values |
| `CoinTest`, `TimedCoinTest` | Each coin type, expiry, blinking, harmful coin, coin count |
| `CoinFactoryTest` | Power-up on and off, exact coin for each roll, poison rule of each level, `null` game |
| `PoisonFieldTest`, `PoisonRuleTest` | Spawning, lifetime, taking poison, rules |
| `DifficultyTest`, `CustomLevelTest`, `HighScoreTest` | Settings of each level, custom level limits and names, records for each level |
| `CountdownTest` | Counting down, finishing, restart, wrong values |
| `InputHandlerTest` | Directions, opposite direction, one turn for each step, paused, held keys, commands (with a fake `GameCommands`) |
| `BoardViewTest` | Cell size for small and big grids |

`RecordingObserver` is a small helper that the tests use.

The screen classes that need JavaFX objects (`GameView`, `BoardView.draw`, `HudView`, the renderers, the menus, `MenuSnakeAnimation`, `GameController`) are checked by playing the game: all levels, every coin, pause, restart, menu, fullscreen, mute.

### 4.5 Extensions (new features)

| Feature | What it does | Main classes | Commits |
|---|---|---|---|
| **Level select** | The menu has Easy, Medium, Hard, Extreme and Custom, with a description when the mouse is over a button | `Difficulty`, `LevelSettings`, `MainMenuController`, `MainMenu.fxml` | `f08e3c3`, `90aeb34`, `97a9e9e` |
| **Coin goal and score display** | Each level has a goal in coins. The board shows `Coins: 7/25`, `Score` and `Best` | `Game`, `HudView` | `6317bea`, `d93614e` |
| **High score for each level** | The best score of each level (and each custom setting) is kept until the program closes | `HighScore` | `d93614e`, `a416114` |
| **Extreme level** | Faster, speeds up every 5 coins, with hidden, blinking, moving obstacles. The player must remember where they are | `BlinkSchedule`, `ObstacleRule`, `Obstacle` | `885fbd1`, `b667278`, `02d9a3f` |
| **Custom level** | The player chooses speed, power-ups on or off, poison, blinking obstacles, and walls or wrapping. There is no win | `CustomLevel`, `CustomLevelMenu`, `CustomLevelActions` | `a416114`, `9b27dce`, `a6753ec`, `5e714c9` |
| **Poison coin and poison field** | A bad coin and groups of poison on the board that do not kill the snake | `PoisonCoin`, `PoisonField`, `PoisonRule` | `7b8c967`, `598d14a`, `90aeb34` |
| **Bonus coin** | Counts as 2 coins, disappears after a time and blinks | `BonusCoin`, `TimedCoin` | `15e7523`, `d049ee9`, `d1f5c57` |
| **Pause box and countdown** | Pause with Resume, Restart, Menu and Exit. A 3, 2, 1 countdown at the start, after Resume and after Restart | `PauseMenu`, `PauseActions`, `Countdown` | `4cf7040`, `546cbdc`, `2beb0f5` |
| **Sounds and mute** | Start, coin, poison, game over and game won sounds. `M` mutes everything, also for the next games | `SoundManager`, `GameSound` | `0f875de`, `b827d3f`, `3c91120`, `09ad52d` |
| **Animated menu snake** | A snake crawls up the menu. It stops when the mouse is on a button | `MenuSnakeAnimation` | `f0cf19c` |
| **Better fullscreen** | The board and all labels scale together. The menu is never fullscreen | `GameView`, `BoardView`, `HudView` | `ba9b055`, `9c4261c` |

### 4.6 Two achievements I am most proud of

1. Learning how to commit, push to a remote repository on GitHub, review changes, discuss issues, and merge into main showed me how developers manage code safely, like keeping main clean for a live app used by many people.
2. Before this, I focused mostly on learning different programming languages and making code run. Now I know how to spot code smells, follow coding conventions, and apply OOP and SOLID principles to organize and structure code properly.
---

## 5. Implemented but Not Working Properly

None that I know of.

---

## 6. Features Not Implemented

These were ideas that I did not build, because of time or because they were too big:

- Pay to revive and different colours for the snake and the walls (cosmetic, and there is no payment system).
- A boss level, a story mode with a bigger map, and checkpoints.
- Saving the high score on disk (the spec warns about file paths, so it stays in memory).
- Dark and light theme.
- Volume control and a mute button on the screen (mute is the `M` key).
- A confirmation box before closing the game.
- Temporary shield and jump power-ups.

---

## 7. New Java Classes

Main code is in `src/main/java/com/comp2042/...`.

| Class | Package | Purpose |
|---|---|---|
| `GameWorld` | `model` | The snake, the coin, the obstacles and the poison. Runs one game step |
| `StepResult` | `model` | What happened in a step (moved, ate a coin, ate poison, won, died) |
| `Direction` | `model` | The four directions with their step and image angle |
| `HighScore` | `model` | The best score of each level |
| `Countdown` | `model` | Counts 3, 2, 1 |
| `BlinkSchedule` | `model` | The pattern of visible and hidden steps |
| `GameObserver` | `model` | Interface for the Observer pattern |
| `SpeedControl` | `model` | Interface so coins can change the game speed |
| `LevelSettings` | `model.level` | Interface for the rules of a level |
| `Difficulty` | `model.level` | The four fixed levels |
| `CustomLevel` | `model.level` | The level chosen by the player |
| `PoisonRule` | `model.level` | When poison may appear |
| `ObstacleRule` | `model.level` | How obstacles behave in a level |
| `TimedCoin` | `model.coins` | A coin that disappears and blinks (parent of two coins) |
| `PoisonCoin`, `BonusCoin` | `model.coins` | The two new coins |
| `CoinFactory` | `model.coins` | Makes the next coin |
| `PoisonField` | `model.coins` | The poison on the board |
| `GameCommands` | `controller` | Interface: what the keyboard can ask the game |
| `InputHandler` | `controller` | Turns key presses into directions and commands |
| `BoardView` | `view` | Draws the board |
| `HudView` | `view` | The labels, and listens to the game |
| `SnakeRenderer`, `CoinRenderer`, `ObstacleRenderer` | `view` | Draw the snake, a coin and the obstacles |
| `PauseMenu`, `PauseActions` | `view` | The pause box and its interface |
| `CustomLevelMenu`, `CustomLevelActions` | `view` | The box for the custom level and its interface |
| `MenuSnakeAnimation` | `view` | The snake in the main menu |
| `SoundManager`, `GameSound` | `audio` | Loads and plays the sounds, with mute |

Test code is in `src/test/java/com/comp2042/...` (see section 4.4).

New resources: coin images (`poisoncoin.png`, `bonuscoin.png`) and the sound files.

---

## 8. Modified Java Classes

| Class | What changed | Why |
|---|---|---|
| `Main` | Fixed a method name typo | Readability |
| `ViewManager` | Typo fixes, clear error if the menu cannot load, the game window has a fixed size | Readability, fail fast |
| `MainMenuController` | Five levels with descriptions, the custom box, the menu snake, a shared `HighScore` and `SoundManager`, short `buildGameScene` | New features, less code in one place |
| `Game` | Uses `LevelSettings`, coin goal, coins eaten, points never below 0, high score, observers, game over state, speed from coins | New rules, no `char` and no `if` chain |
| `Snake` | Uses `Direction`, no images or colors, `isOnCoin`, `removeTail`, `shrink`, obstacle checked after a wrap, crash removes the extra piece | Fewer smells, bug fixes |
| `Obstacle` | Free cell search, encapsulated list, blinking, moving, start obstacles, reveal | Bug fixes, new level rules |
| `Coin` | Moved to `model.coins`, points and image path, `applyEffect`, `tick`, `isExpired`, `isVisible`, `isHarmful`, `getCoinCount`, final fields | Polymorphism, no JavaFX in the model |
| `GoldCoin`, `BlueCoin`, `RainbowCoin`, `SilverCoin` | Moved, use `super`, each has its own effect | No class checks in the controller |
| `GameController` | Only connects input, loop, sound and screen. Countdown, pause, mute, fullscreen | The rules moved to `GameWorld` |
| `GameView` | Thin class: builds the scene, fullscreen, uses `BoardView`, `HudView`, `PauseMenu` | Large class split |
| `MainMenu.fxml`, `styling.css` | Level buttons and descriptions, new styles | New menu |

---

## 9. Unexpected Problems

- **Snake bends broke after the `Direction` change.** The old bends depended on static key state and on the time of `turnDir()`. When the input changed, the turn array stayed empty and the body looked cut at each turn. Solution: remove the array and find each bend from the neighbour pieces.
- **Wrong tests.** One test used the wrong number of steps to reach the bottom (9, not 10), and another used a value that changed inside its own loop. I fixed the tests by saving the number before the loop.
- **`move(null)` changed the snake before it failed.** Solution: check `null` first.
- **`Direction` was in the wrong package.** It was in `controller`, but the model needs it. I moved it to `model`.
- **Fullscreen on the Mac.** The menu became fullscreen after a fullscreen game, and `ESC` left fullscreen without telling the game. Solution: leave fullscreen before going to the menu, switch off the `ESC` exit, and use one scale method for the board and the labels.
- **Poison groups piled up** because one shared timer was restarted by every new group. Solution: no new poison while poison is on the board.
- **Big text in the custom box.** The CSS rule for `.label` also changed the labels inside the choice box. Solution: a more exact CSS rule.
- **Held keys repeated commands.** Solution: remember held keys until they are released.
- **IntelliJ shows 3 errors in `styling.css`.** They come from `:pressed`, which is JavaFX CSS and not normal CSS. They are false alarms, and the game works.
- **Testing JavaFX code.** Moving game rules into the model (`GameWorld`) made them testable without a window.

---

## 10. Known Limitations

- `GameController` still has the countdown, the pause state and the sound choice. These could be moved into small classes of their own.
- `Game` gets both the power-up flag and the level. The menu fills the flag from the level, and the tests use the flag to get red coins.
- `CoinFactory` uses an `if / else if` chain, so a new coin type means editing it.
- The `Coin` constructor picks random cells in a loop. On a completely full board (only possible in the endless custom level) it would never stop.
- `Difficulty` has a constructor with six values, and `CustomLevel` has three constructors that call each other. A builder would be cleaner if more options came.
- The font sizes are written in both `styling.css` and `HudView`.
- If the window loses focus while a key is held, the release is not seen, and that key is ignored until it is pressed and released once more.
- The blink time of the obstacles counts game steps, so it is shorter in real time when the game is faster. This is on purpose for Extreme.
- A new coin can appear on a cell with poison, and moving obstacles can land on poison (rare, and harmless).
- The high score is not saved on disk, so it is lost when the program closes.
- The main menu has a fixed size and no fullscreen. The Mac system shortcut for fullscreen is not handled.
- The custom level box uses the normal JavaFX style, not the pixel font.
- The model uses `java.awt.Point`, and `Main.getViewManager()` is a static global.
- The JavaFX screen classes have no unit tests.

---

## 11. Git Workflow

- `main` has the stable version. Every change was made on a branch (for example `feature/extreme-level`, `refactor/game-world`, `bug/bug-pass`, `docs/javadocs`, `test/...`) and merged with a Pull Request: #1 to #31.
- Total number of commits: 136.
- Commit messages say what the problem was and what the fix is.

---

## 12. AI Use

I used generative AI (Gemini at the start of the project, and Claude later) for ideas, explanations, refactoring suggestions, test code and checking my code. I read, changed and tested the code myself. The details are in the COMP2042 AI Use Declaration Form.

---

## 13. Other Deliverables

- `Design.pdf`: class diagram of the final code (packages `controller`, `model`, `model.level`, `model.coins`, `view`, `audio`)
- `Javadoc/`: generated Javadoc for all classes and methods
- `Demo.mp4`: demonstration video (maximum 3 minutes, my own voice)