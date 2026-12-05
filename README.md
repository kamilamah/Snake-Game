# Fairy Caterpillar (COMP2042 Software Maintenance Coursework)

## GitHub
**TODO: paste your repository link here.** Without it the Git marks are zero. If the repository is private, add `kooitt` as a collaborator.

## Compilation instructions
Requirements: JDK 21 or later as set in `pom.xml`, and an internet connection the first time (Maven downloads JavaFX 25.0.1 and JUnit 4.13.2).

| Task | Command (Windows: use `mvnw.cmd`) |
|---|---|
| Run the game | `./mvnw clean javafx:run` |
| Run the tests | `./mvnw test` |
| Build a jar | `./mvnw clean package` |
| Generate Javadoc | `./mvnw javadoc:javadoc` |

If JavaFX reports an unsupported class version, use a newer JDK.

**TODO: state the IDE and JDK version you actually used.**

## Controls
Arrow keys steer, `P` pauses, `TAB` restarts, `+` / `-` enter and leave full screen, `ESC` returns to the menu.

## Implemented and working
Verified by unit tests (rules) unless marked *(check by playing)*.

- **Four modes:** Easy, Classic, Quick (60 s) and Adventure.
- **Adventure levels:** Sunny Meadow, Hedge Rows and Moonlit Maze, each with its own layout, target and speed.
- **Butterflies:** five species with different points and effects, replacing the coins.
- **Bushes:** obstacles that never appear within two steps of the head.
- **Input buffering:** two quick turns are both kept; U-turns are refused.
- **Records:** best score, Quick Mode best and lifetime catches are saved *(saving between runs: check by playing)*.
- **Sparkles** when a butterfly is collected *(drawing: check by playing)*.
- **Maximised window** with a board that resizes to fit *(check by playing)*.
- **Day and night themes, four skins, collection screen, results card** *(check by playing)*.

**TODO: play every item above and move anything that fails to the next section.**

## Implemented but not working properly
**TODO after testing.** Known limitations:
- Easy, Classic and Adventure share one best score.
- Bushes in Easy, Classic and Quick appear only after catching a Lavender butterfly, so they are uncommon.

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

## Design
See `Design.pdf`.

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
| `GameTest` | 9 | Records, timer, win, level progress, reset |
| `GameSessionTest` | 4 | Catching, crashing, level change, restart |
| `ButterflyTest` | 5 | Points and effects |
| `ButterflyFactoryTest` | 4 | Placement, variety, full board |
| `InMemoryScoreStoreTest` | 2 | Read and write |
| `SparkleEffectTest` | 3 | Creation, expiry, clearing |

**TODO: run `./mvnw test` and add a screenshot of the result.**

## Unexpected problems
**TODO: write these in your own words from your own experience.**

## Use of generative AI
Generative AI (Claude) was used substantially: it wrote or restructured code, tests, Javadoc, the class diagram and a draft of this README. **TODO: describe what you checked and changed, and complete the COMP2042 AI Use Declaration Form.**
