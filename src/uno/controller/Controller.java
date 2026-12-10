package uno.controller;

import uno.game.Game;
import uno.game.GameListener;
import uno.player.AIPlayer;
import uno.player.Player;
import uno.cards.Card;
import uno.cards.CardColor;

import java.util.ArrayList;
import java.util.List;

class Controller implements GameListener, ViewListener {
    Game game;
    GameView view;

    Controller(View view) {
        // instantiate the view first, then wait for
        // it to start the game
        this.view = new View();
        view.addListener(this); // maybe?

        // get the number of players from the view
        List<Player> players = new ArrayList<Player>();
        int totalPlayers = 4; // this should be passed from the View
        Player player = new Player("Customize Player Later");
        players.add(player);

        for (int numPlayers = 1; numPlayers < totalPlayers; numPlayers++) {
            players.add(new AIPlayer("customizeAIPlayer name Later"));
        }


        // wait for UI to start game
        game = new Game(players);
        game.addListener(this);
    }

    public void pass() {
        try {
            game.pass();
        } catch (Exception e) {
            view.displayError("You can't pass!" + e.getMessage());
        }
    }

    public void chooseColor(CardColor color) {
        try {
            game.chooseColor(color);
        } catch (Exception e) {
            view.displayError("You can't choose a color!" + e.getMessage());
        }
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