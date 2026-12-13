package uno.controller;

import uno.game.Game;
import uno.game.GameListener;
import uno.view.ViewListener;
import uno.view.View;
import uno.player.Player;
import uno.cards.Card;

import java.util.ArrayList;

class Controller implements GameListener, ViewListener {
    Game game;
    ControllerListener view;

    Controller(ControllerListener view) {
        // instantiate the view first, then wait for
        // it to start the game
        this.view = new View();
        view.addListener(this);

        // wait for UI to start game
        game = null;
    }
    void destructGame() {
        this.game = null;
    }

    // ---------------------------------------------------------
    // Game Listener Methods
    // ---------------------------------------------------------
    public void onStateChanged() {
        view.update();
    }

    public void onRoundOver(Player winner, int pointsWon) {
        view.roundOver();
    }

    public void onGameOver(Player winner) {
        view.gameOver();
    }
    // ---------------------------------------------------------
    // View Listener Methods
    // ---------------------------------------------------------
    public void onNewGameClick(ArrayList<Player> players) {
        game = new Game(players);
        game.addListener(this);
        game.start();
        view.showNewGameState();
    }

    public void onQuitClick() {
        destructGame();
        view.showMainMenu();
    }




    void onCardClick(Card card) {
        try {
            game.playCard(card);
        } catch (Exception e) {
            view.displayError("You can't play this card! " + e.getMessage());
        }
    }

    void onGameStart() {
        try {
            game.newGame();
        } catch (Exception e) {
            view.displayError("You can't start a new game!" + e.getMessage());
        }
    }

    void onGameQuit() {
        try {
            game.newGame();
        } catch (Exception e) {
            view.displayError("You can't start a new game!" + e.getMessage());
        }
    }

    void onDrawClick() {
        try {
            game.drawCard();
        } catch (Exception e) {
            view.displayError("You can't draw a card!" + e.getMessage());
        }
    }

    void onUnoClick();
}