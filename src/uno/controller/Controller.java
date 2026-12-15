package uno.controller;

import uno.cards.CardColor;
import uno.game.Game;
import uno.game.GameListener;
import uno.view.ViewListener;
import uno.view.View;
import uno.player.Player;
import uno.cards.Card;
import uno.player.Player;
import uno.rules.ScoreBoard;

import java.util.ArrayList;
import java.util.List;

public class Controller implements GameListener, ViewListener {
    private Game game;
    final private ControllerListener view;

    public Controller() {
        // instantiate the view first, then wait for
        // it to start the game
        this.view = new View();
        view.addListener(this);

        // wait for UI to start game
        game = null;
    }

    private void destructGame() {
        this.game = null;
    }

    private void quitToMainMenu() {
        view.showMainMenu();
        destructGame();
    }

    public View getView() {
        return (View) view;
    }

    // ---------------------------------------------------------
    // Game Listener Methods
    // ---------------------------------------------------------
    public void onStateChanged() {
        // unused at the moment
    }
    public void onRoundOver(Player winner, int pointsWon) {
        int winnerScore = game.getScoreBoard().getScore(winner);
        view.updateScore(winner, winnerScore);
        view.showRoundOver(winner, pointsWon);
    }

    public void onGameOver(Player winner) {
        view.showGameOver(winner);
    }

    public void onCardDealt(Player player, Card card) {
        view.addCardToHand(player, card);
    }

    public void onTopCardFlipped(Card card) {
        view.showTopCard(card);
    }

    public void onCardDrawn(Player player, Card card) {
        view.addCardToHand(player, card);
    }

    public void onCardPlayed(Player player, Card card) {
        view.handToDiscard(player, card);
    }

    public void onAwaitingColor(Player player) {
        view.showColorPrompt();
    }

    public void onColorChosen(Player player, CardColor color) {
        // hiding the color prompt handled by onClickChooseColor
        view.showChosenColor(); // Will be hidden after a time delay by the view
    }

    public void onAwaitingPlayOrPass(Player player, Card drawn) {
        if (player.isHuman()) {
            view.showPassPrompt();
        }
        // could also show the AI thinking here
        // something like view.showAIPlayOrPass() with a time delay
    }

    public void onUnoCalled(Player player) {
        view.showUnoCalled(player); // assumed to not need to be hidden
    }

    public void onUnoCaught(Player caught, Player catcher) {
        view.showUnoCaught(caught, catcher); // assumed not to need to be hidden
    }

    public void onTurnChanged(Player current) {
        view.updateTurn(current);
        if (!current.isHuman()) {
            game.takeAITurn();
        }
    }

    // ---------------------------------------------------------
    // View Listener Methods
    // ---------------------------------------------------------
    public void onNewGameClick(List<Player> players) {
        players = List.copyOf(players);
        view.showNewGameState(players); // view should go first so that it doesn't miss any updates
        game = new Game(players);
        game.addListener(this);
        game.start();
    }

    public void onQuitFromGame() {
        quitToMainMenu();
    }

    public void onQuitFromNextRoundMenu() {
        view.hideRoundOver();
        quitToMainMenu();
    }

    public void onQuitFromGameOverMenu() {
        view.hideGameOver();
        quitToMainMenu();
    }


    public void onNextRoundClick() {
        try {
            game.startNextRound();
            view.hideRoundOver();
            view.showNewRoundState();
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    public void onResetGameClick() {
        try {
            game.newGame();
            view.hideGameOver();
            view.showNewGameState(game.getPlayers());
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    public void onClickCard(Card card) {
        try {
            game.playCard(card);
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    public void onClickDrawPile() {
        try {
            game.drawCard();
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    public void onClickPass() {
        try {
            game.pass();
            view.hidePassPrompt();
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    public void onClickChooseColor(CardColor color) {
        try {
            game.chooseColor(color);
            view.hideColorPrompt();
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    public void onUnoClick() {
        Player unoAtRisk = game.getCurrentRound().getUnoAtRisk();
        Player human = game.getHumanPlayer();

        try {
            if (unoAtRisk.isHuman()) {
                game.callUno(human);
            }
            game.catchUno(human);
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }
}