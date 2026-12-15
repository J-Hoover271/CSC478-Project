# Requirements Documentation

UNO, CSC 478 Group 3. Copied from the team's Requirements Documentation (Google Doc) on 2026-12-15.

## 1 Introduction

### 1.2 Scope

#### 1.2.1 Overview

A 2 - 4 player desktop version of the card game UNO, written in Java. The player plays against 1 - 3 AI opponents. The project is a learning and school project piece.

#### 1.2.2 Objectives

- Deliver a fully playable game of UNO from the deal to the final hand.
- Implement the standard rules correctly, including wild cards, draw cards, skip cards and reverse cards.
- Provide AI opponents that play legal, reasonable moves.
- Keep the game logic separate from the user interface so the UI can be swapped later.

#### 1.2.3 In scope

- 108-card deck, 2 to 4 players, 10 cards dealt per hand. A player who cannot play draws a card (see requirement 2.3.0).
- Scoring: when a player discards their last card, the round ends and that player scores the cards left in the other hands. Play continues to 500 points. Number cards count face value; Draw Two, Skip and Reverse 20 each; Wild and Wild Draw Four 50 each.
- Players: 1 human and 1 to 3 AI players.
- A basic GUI showing the player's hand, the draw pile, the discard pile and the scores.
- Game flow: new game, play a hand, view scores and an end-of-game screen with a play-again option.
- Unit tests for the deck, legality checks and scoring.

#### 1.2.4 Out of scope

- Online play
- Accounts, saved games or statistics
- UNO rule variants
- Advanced AI
- Animations, sound and custom art
- Mobile or web versions

### 1.3 Definitions, acronyms and abbreviations

| Term | Meaning |
| :---- | :---- |
| AI | Artificial intelligence: here, a computer-controlled opponent |
| GUI | Graphical user interface |
| JAR | Java archive, a packaged Java program |
| JDK | Java Development Kit |
| MVC | Model, view, controller: a design that separates game logic from the screen |
| Draw pile | The face-down cards players draw from |
| Discard pile | The face-up cards already played; its top card decides what may be played |
| Active color | The color the next card must match, set by the top card or by a Wild |
| Round | One deal, ending when a player has no cards |
| Calling UNO | Announcing that you have one card left |

### 1.4 References

- Group 3 UNO scope statement, in the UNO Programmer's Reference Manual.
- CSC 478 Group Project assignment.
- Official UNO game instructions. UNO is a trademark of Mattel.
- IEEE Std 830-1998, Recommended Practice for Software Requirements Specifications.

## 2 General description

### 2.1 Product perspective

UNO is a standalone desktop game that runs on one computer. It needs no server, database or network connection while being played. The code is organized as model, view and controller, so the game rules work independently of the screen.

### 2.2 Product functions

The game sets up a match between one person and one to three computer opponents, shuffles and deals, enforces whose turn it is and which cards may be played, applies the effects of action and Wild cards, handles calling UNO, scores each round and declares a winner at 500 points.

### 2.3 User characteristics

The user is a casual player who can use a mouse or touchpad and install a Windows program. No programming knowledge is needed. The scope statement assumes the player knows the rules of UNO; the user manual and the Rules button summarize them for players who do not.

### 2.4 General constraints

- The game is written in Java (JDK 25) with JavaFX for the window.
- Desktop only. The delivered product must install on Windows 10.
- The installer must include third-party dependencies.
- Development must be completed within 12 weeks.

### 2.5 Assumptions and dependencies

- One person plays at a time on one computer.
- The player already knows the rules of UNO.
- The game depends on the Java runtime and the JavaFX library.
- JUnit 5 is needed to run the tests, not to play.

## 3 Specific requirements

Each requirement has a unique ID. The test cases refer to these IDs.

### 3.1 Game setup

- **1.1.0** The player shall choose 1, 2 or 3 computer opponents, with 1 selected by default.
- **1.2.0** The game shall use a shuffled 108-card deck: in each of 4 colors one 0 and two each of 1–9, Skip, Reverse and Draw Two; plus 4 Wild and 4 Wild Draw Four.
- **1.3.0** Each player shall be dealt 10 cards at the start of each round.
- **1.4.0** The first discard shall never be a Wild card, and an action card flipped first shall have no effect.
- **1.5.0** The human player shall take the first turn of each round.

### 3.2 Turns

- **2.1.0** A card shall be playable if it matches the active color or the top card's number or symbol, or is a Wild.
- **2.2.0** The game shall reject an illegal play, leave the game unchanged and tell the player.
- **2.3.0** A player may draw one card instead of playing.
- **2.3.1** A playable drawn card may be played or kept; no other card may be played that turn.
- **2.3.2** An unplayable drawn card shall end the turn.
- **2.4.0** An empty draw pile shall be refilled by shuffling the discards, except the top card.

### 3.3 Special cards

- **3.1.0** Skip shall make the next player lose a turn.
- **3.2.0** Reverse shall change the direction of play, and act as a Skip with two players.
- **3.3.0** Draw Two shall make the next player draw 2 cards and lose a turn.
- **3.4.0** Wild shall let the player choose the active color.
- **3.5.0** Wild Draw Four shall let the player choose the color and make the next player draw 4 cards and lose a turn.
- **3.6.0** A Draw Two or Wild Draw Four played as the last card shall still make the next player draw.

### 3.4 Calling UNO

- **4.1.0** A player left with one card may call UNO until the next card is played or drawn.
- **4.2.0** A player caught before calling shall draw 2 cards.
- **4.3.0** Computer players shall sometimes forget to call (they call 50% of the time).
- **4.4.0** A computer player shall catch a human who has not called when the computer's turn starts.

### 3.5 Scoring

- **5.1.0** A round shall end when a player has no cards left.
- **5.2.0** The round winner shall score the cards left in other hands: numbers at face value, action cards 20, Wilds 50.
- **5.3.0** The game shall end when a player reaches 500 points.

### 3.6 Computer players

- **6.1.0** Computer players shall make only legal moves.
- **6.2.0** After a Wild, a computer player shall choose the color it holds most.
- **6.3.0** Computer players shall take their turns without input from the user.

### 3.7 User interface

- **7.1.0** The screen shall show the player's hand, both piles, the active color, the current turn and all scores.
- **7.2.0** A Rules button shall display the rules.
- **7.3.0** A Quit button shall return to the start screen.
- **7.4.0** The game shall offer to play again when it ends.
- **7.5.0** The game shall show the scores when each round ends.
- **7.6.0** After a Wild, the screen shall offer the four colors.
- **7.7.0** After a playable card is drawn, the screen shall offer to play or keep it.

### 3.8 System

- **8.1.0** The game shall run on Windows 10.
- **8.2.0** An installer shall include all dependencies.
- **8.3.0** A full game shall be playable to 500 points without crashing.
- **8.4.0** The game logic shall be separate from the user interface.
