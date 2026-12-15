# Course Project: UNO (Java)

A 2–4 player desktop version of the card game UNO, written in Java with JavaFX. You play against 1–3 AI opponents in a basic graphical interface. Built as a class project for CSC 478 by Group 3.

## Features

- Complete game flow: new game, play a hand, view scores, end-of-game screen with a play-again option
- Standard UNO cards, including Wild, Wild Draw Four, Draw Two, Skip, and Reverse
- 1 human player against 1–3 AI opponents that make legal, reasonable moves
- Calling UNO, and catching an opponent who forgot to
- Illegal moves (not matching color or number/symbol) are rejected with a message
- Basic GUI showing your hand, the draw pile, the discard pile, whose turn it is, and all players' scores, with a Rules button
- Game logic kept separate from the user interface (model, view, controller) so the UI can be swapped out later

## Rules Summary

| Setting | Value |
|---|---|
| Deck | 108 cards |
| Players | 2–4 (1 human + 1–3 AI) |
| Starting hand | 10 cards each |
| Winning score | 500 points |

**Playing a turn.** On your turn, play a card that matches the top card of the discard pile by color or by number/symbol, or play a Wild card. If you can't (or don't want to) play, draw one card: if it can be played you may play it or keep it, otherwise your turn ends.

**Calling UNO.** When a play leaves you with one card, call UNO before the next play or draw. If someone catches you first, you draw 2 cards. The AI always catches a human who doesn't call in time, and sometimes forgets to call itself, so watch for your chance to catch it.

**Rounds.** A round ends as soon as a player discards their last card. Every other player's remaining cards are given to the winner and counted as points. Rounds continue until a player reaches 500 points.

**Card values:**

| Card | Points |
|---|---|
| Number cards (0–9) | Face value |
| Draw Two / Skip / Reverse | 20 each |
| Wild / Wild Draw Four | 50 each |

## Requirements

- **JDK 25.** The view code uses statements before `super(...)` in constructors, which is standard Java only from version 25; it does not compile on 21 or earlier.
- **JavaFX 25 SDK** for your platform, from <https://gluonhq.com/products/javafx/>. The examples below assume it is unzipped to `%USERPROFILE%\javafx\javafx-sdk-25.0.2`.
- [IntelliJ IDEA](https://www.jetbrains.com/idea/)
- Git

## Getting Started

1. Clone the repository:
   ```bash
   git clone https://github.com/J-Hoover271/CSC478-Project.git
   ```
2. In IntelliJ, choose **File → Open** and select the cloned folder.
3. Under **File → Project Structure → Project**, set the SDK to a JDK 25.
4. Add JavaFX as a project library. The module expects a library named `javafx`, which is not shared in the repository because its path differs on each computer: **File → Project Structure → Libraries → + → Java**, select the JavaFX SDK's `lib` folder, and name the library `javafx`.
5. Create a run configuration: **Run → Edit Configurations → + → Application**.
   - Main class: `uno.app.App`
   - VM options, with the full path to your SDK's `lib` folder (IntelliJ does not expand `%USERPROFILE%` here):
     ```
     --module-path "C:\Users\<you>\javafx\javafx-sdk-25.0.2\lib" --add-modules javafx.controls
     ```
   Without these VM options Java stops with "JavaFX runtime components are missing".
6. Run it. The start screen asks how many opponents you want; press **Start**.

`uno.app.main` is a console test that plays one round with the model only (no window). It does not need JavaFX.

## Building the Windows App and Installer

`packaging/build-installer.ps1` compiles the game and uses `jpackage` to build a version that bundles its own Java and JavaFX runtime, so players don't need anything installed. From the project folder:

```
# A folder you can run directly: dist\UNO\UNO.exe
powershell -ExecutionPolicy Bypass -File packaging\build-installer.ps1

# An installer: dist\UNO-1.0.0.msi (needs WiX)
powershell -ExecutionPolicy Bypass -File packaging\build-installer.ps1 -Type msi -Version 1.0.0
```

See [packaging/README.md](packaging/README.md) for the one-time setup (JDK 25, the JavaFX SDK and jmods, and WiX) and release notes. Don't commit anything from `dist\` or `build\`.

## Testing

JUnit 5 tests live in the `test/` folder, which mirrors the packages in `src/`. They cover the cards, deck, hands, discard pile, move legality, scoring, the AI's choices, turn order, every round phase, the listener events, calling UNO, and complete AI-only games (165 tests).

To run them in IntelliJ, right-click the `test` folder and choose **Run 'All Tests'**. The module file marks `test/` as a test source root and uses the shared `junit.jupiter` (5.11.4) library in `.idea/libraries/`. If IntelliJ reports the library as missing, open **File → Project Structure → Libraries** and let it download, or right-click `test` → **Mark Directory as → Test Sources Root** and accept the "Add JUnit 5 to classpath" fix.

## Project Structure

| Package | Contents |
|---|---|
| `uno.cards` | Cards, colors, values, points, and card effects |
| `uno.model` | Deck, discard pile, and hands |
| `uno.player` | Human and AI players |
| `uno.rules` | Move validation and the scoreboard |
| `uno.game` | `Game` (the model's entry point), rounds, turn order, and `GameListener` events |
| `uno.controller` | `Controller`, which connects the game to the screen |
| `uno.view` | The JavaFX screens: start menu, card table, hands, piles, and dialogs |
| `uno.app` | `App` (JavaFX entry point) and `main` (console test) |

## Documentation

- [Requirements Documentation](docs/Requirements.md): the numbered requirements (1.1.0–8.4.0). Code that implements a requirement is tagged with a `// Requirement x.y.z` comment.
- [UML.puml](UML.puml): class diagram of every package
- [TurnStates.puml](TurnStates.puml): state diagram of a turn (`RoundPhase`)
- [Gantt.puml](Gantt.puml): project timeline
- JavaDoc on every public class and method. Generate it in IntelliJ with **Tools → Generate JavaDoc**.

The `.puml` files are [PlantUML](https://plantuml.com/); open them with IntelliJ's PlantUML plugin or at <https://www.plantuml.com/plantuml>.

## Project Scope

**In scope:** the standard 108-card game with wild, draw, skip, and reverse cards; scoring to 500; 1 human and 1–3 AI players; a basic GUI; unit tests for core game logic.

**Out of scope:** online play, accounts/saved games/statistics, rule variants, advanced AI, animations/sound/custom art, and mobile or web versions.

## Team Workflow

- Keep `main` in a working state: it should always build and pass tests.
- Create a branch for each feature or fix (for example, `feature/deck` or `fix/scoring`).
- Open a pull request and get at least one teammate to review it before merging.
- Pull the latest `main` before starting new work.

## Team

- Jacob Hoover ([J-Hoover271](https://github.com/J-Hoover271))
- Samantha Flores ([SamiSosa02](https://github.com/SamiSosa02))
- Sophie Hatch
