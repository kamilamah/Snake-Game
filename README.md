# Fairy Caterpillar (COMP2042 Software Maintenance Coursework)

## GitHub
**[repository link](https://github.com/kamilamah/Snake-Game.git)** 

## Compilation instructions
Requirements: JDK 21 or later as set in `pom.xml`, and an internet connection the first time (Maven downloads JavaFX 25.0.1 and JUnit 4.13.2).

| Task | Command (Windows: use `mvnw.cmd`) |
|---|---|
| Run the game | `./mvnw clean javafx:run` |
| Run the tests | `./mvnw test` |
| Build a jar | `./mvnw clean package` |
| Generate Javadoc | `./mvnw javadoc:javadoc` |

If JavaFX reports an unsupported class version, use a newer JDK.

**IntelliJ IDEA 2026.1 and JDK 25**

## Controls
Arrow keys steer, `P` pauses, `TAB` restarts, `+` / `-` enter and leave full screen, `ESC` returns to the menu.

## Implemented and working
- **Three modes:** Easy, Classic, and Adventure.
- **Adventure levels:** Sunny Meadow, Hedge Rows and Moonlit Maze, each with its own layout, target and speed.
- **Butterflies:** five species with different points and effects, replacing the coins.
- **Bushes:** obstacles that never appear within two steps of the head.
- **Input buffering:** two quick turns are both kept; U-turns are refused.
- **Records:** best score and lifetime catches are saved.
- **Sparkles** when a butterfly is collected.
- **Maximised window** with a board that resizes to fit.
- **Day and night themes, four skins, collection screen, results card**.

## Test results

| # | Test | Expected | Result |
|---|---|---|---|
| 1 | Open the game | Window opens maximised | Pass |
| 2 | Resize or full screen (`+` / `-`) | Board resizes and stays centred | Pass |
| 3 | Easy mode | Slower speed, one bush per Lavender butterfly | Pass |
| 4 | Classic mode | Normal speed, 2 to 5 bushes per Lavender butterfly | Pass |
| 5 | Adventure level 1 | Moves to level 2 after 5 butterflies | Pass |
| 6 | Adventure level 2 | Moves to level 3 after 7 butterflies | Pass |
| 7 | Adventure level 3 | Win card after 9 butterflies | Pass |
| 8 | Catch a butterfly | Sparkles, score up, caterpillar grows | Pass |
| 9 | Prism butterfly | Speed boost until the next catch | Pass |
| 10 | Hit a wall | Game over card appears | Pass |
| 11 | Hit a bush | Game over card appears | Pass |
| 12 | Hit own body | Game over card appears | Pass |
| 13 | Two quick turns | Both turns are applied | Pass |
| 14 | U-turn | Ignored | Pass |
| 15 | `P`, `TAB`, `ESC` | Pause, restart, back to menu | Pass |
| 16 | Play Again / Customize / Main Menu | Each works | Pass |
| 17 | Night mode and four skins | Display correctly | Pass |
| 18 | Close and reopen | Best score and collection kept | Pass |

## Implemented but not working properly
Known limitations:
- Easy, Classic and Adventure share one best score.
- Bushes in Easy and Classic appear only after catching a Lavender butterfly, so they are uncommon.

## Features not implemented
- Sound effects: the original coin sound was removed with the coins.
- Wrapping through walls: the original Blue Coin allowed it; walls are now always solid.
- A level editor: levels are defined in `Level.java`.

## New Java classes
All under `src/main/java/com/comp2042/`.

| Class | Purpose |
|---|---|
| `model/GameSession` | One turn of the rules, free of UI code |
| `model/Direction`, `model/DirectionQueue` | Type-safe directions and turn buffering |
| `model/GameMode`, `model/Level` | Mode settings and Adventure levels |
| `model/SnakeSkin` | Caterpillar colour schemes |
| `model/butterfly/Butterfly` and four subclasses | Species and their effects |
| `model/butterfly/ButterflyType`, `ButterflyFactory` | Species data; chooses and places butterflies |
| `persistence/ScoreStore`, `PreferencesScoreStore`, `InMemoryScoreStore` | Saving records |
| `view/Navigator`, `GameSettings` | Screen changes and player choices |
| `view/GardenRenderer`, `SnakeRenderer`, `ButterflyRenderer` | Drawing |
| `view/SparkleEffect`, `SummaryCard`, `UiStyles` | Effects and shared UI |
| `view/MainMenuView`, `CustomizeView`, `MenuOverlays` | Menu screens |

## Modified classes (from the provided code)
| Original | Change | Why |
|---|---|---|
| `Main` | Creates the window and score store, no static view manager | Remove global state |
| `Game` → `model/Game` | Modes, timer, levels, injected `ScoreStore` | Testability, new features |
| `Snake` → `model/Snake` | Movement only; sprites moved to `SnakeRenderer` | Single responsibility |
| `Obstacle` → `model/Obstacle` | Safe placement, fixed layouts, read-only list | Bug fixes, encapsulation |
| `GameController` → `controller/GameController` | Input and animation loop only | Single responsibility |
| `GameView` → `view/GameView` | Layout only; renderers split out | Single responsibility |
| `ViewManager` → `view/ViewManager` | One window, screens swapped in place | Window stays maximised |
| `MainMenuController` | Replaced by `MainMenuView` and `CustomizeView`; FXML removed | One way of building screens |
| `Coin` and four subclasses | Replaced by the butterfly classes | Theme and polymorphism |

Unused images, fonts, sound, FXML and CSS were deleted.

## Bugs found in the provided code and fixed
| Bug | Fix |
|---|---|
| `newCoin()` tested `ran == 1` twice, so the Rainbow Coin never appeared | Factory uses a distinct case per species |
| `valKey()` compared DOWN with DOWN, allowing a reversal from UP to DOWN | `DirectionQueue` checks opposites |
| Only one key press was accepted per step | Two turns are buffered |
| Obstacles used `nextInt(x) + 1`, so could be off the board and never in column 0 | Cells chosen from a list of free cells |
| Sprite size was multiplied by the full-screen scale twice | One cell size is used |
| The static direction was not reset for a new game | Direction belongs to each session |
| `decMaxScore` subtracted every obstacle minus one | `reduceCapacity` subtracts the cells actually added |
| Spawning looped forever if no cell was free | The factory throws `IllegalStateException` |


- **MVC layering:** `model` holds rules, `view` draws, `controller` handles input. The model uses JavaFX only for the `Color` value type.
- **Factory:** `ButterflyFactory` keeps species selection in one place.
- **Polymorphism:** each butterfly overrides `applyEffect`, replacing `getClass()` checks.
- **Single responsibility:** drawing, rules, saving and navigation are separate classes.
- **Open/closed:** a new species needs a subclass, an enum entry and a factory case.
- **Dependency inversion:** `Game` depends on `ScoreStore`; screens depend on `Navigator`.
- **Trade-offs:** the factory `switch` still changes for each species, and `view` and `controller` refer to each other through `ViewManager`.

## Testing
JUnit 4 tests are in `src/test/java`.

| Test class | Tests | Covers |
|---|---|---|
| `DirectionQueueTest` | 5 | Buffering, U-turns, capacity |
| `SnakeTest` | 8 | Movement, wall, bush and self collision, encapsulation |
| `ObstacleTest` | 4 | Safe placement, full board, bad input |
| `LevelTest` | 2 | Valid layouts, rising difficulty |
| `GameTest` | 6 | Records, win, level progress, reset |
| `GameSessionTest` | 4 | Catching, crashing, level change, restart |
| `ButterflyTest` | 5 | Points and effects |
| `ButterflyFactoryTest` | 4 | Placement, variety, full board |
| `InMemoryScoreStoreTest` | 2 | Read and write |
| `SparkleEffectTest` | 3 | Creation, expiry, clearing |

**run `./mvnw test`**

Run on 6 / 12 / 2026. Result: Tests run: 43, Failures: 0, Errors: 0

## Unexpected problems
- **The snake passed through the border without collecting a butterfly.**
- The original Snake class had wrap-around flags (noBorder and ignoreBorders) left over from an earlier version. The border check also mixed && and || without brackets, so it evaluated in the wrong order and the "out of bounds" condition was often false.
- Removed the wrap-around flags. Snake.move() now works out the target cell first and checks it before moving. If the target is outside the board, on a bush, or on the snake's body, the snake dies and does not move.
- **The snake turned into itself and the game did not end**
- CThe original check had three problems. It only ran when body.size() > 4, so short snakes could never hit themselves. It excluded the tail. It also ran after the snake had already moved, so the check saw the wrong position.
- The check now runs before the move against the real body cells (body.subList(1, …)), with no minimum length.
- **Sparkles did not appear when a butterfly was collected**
- The particles were being added, but they were never updated or drawn in the game's frame loop (or were drawn underneath the snake and board), so they stayed invisible and expired unseen.
- GameView now calls sparkles.update(seconds) every frame and sparkles.draw(gc, cell) after the board and snake have been drawn, so the sparkles appear on top. GameView.sparkle() starts a burst at the collected cell, and clear() removes leftover sparkles when the game restarts.
- **Wrong Scoring**
- Several bugs in the starter code: the Blue Morpho butterfly was scored twice, and the remaining-butterfly counter (decMaxScore) was miscounted, so levels ended too early or too late.
- Each butterfly now scores once through its own applyEffect method. Level and GameSession count the collected butterflies against the level target.
- **Selected mode was ignored**
- The mode chosen in the menu was never passed to the game logic, so Game always used the defaults.
- The choice is now stored in GameSettings and given to Game when it is created. GameMode defines each mode's speed and starting bushes (Easy is slower with fewer bushes).

## Use of generative AI
Used AI to draft a checklist for required and additional sections to be added in the README.md file. Followed the checklist partially and implemented features as required. Generated suggestions to mention in the presentation and highlighted one of the original bugs and how it was fixed. Given outline to divide code into folders such as model, view, persistence, and controller. Implemented folders and divided original code and additional files.
