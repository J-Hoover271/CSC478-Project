package uno.game;

import uno.cards.*;
import uno.model.Deck;
import uno.player.Player;
import uno.rules.MoveValidator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Builds rounds with a known deck so tests can control exactly what happens.
 * <p>
 * {@link #round} deals filler cards (Green 9s) to every player, turns over {@code firstDiscard},
 * and leaves {@code drawOrder} as the draw pile (the first card listed is drawn first). Tests then
 * give each player the cards they need with {@link #setHand}.
 */
final class RoundFixture {
    private RoundFixture() {
    }

    static Round round(List<Player> players, Card firstDiscard, Card... drawOrder) {
        List<Card> inDrawOrder = new ArrayList<>();
        for (int i = 0; i < players.size() * Round.HAND_SIZE; i++) {
            inDrawOrder.add(num(CardColor.GREEN, CardValue.NINE));
        }
        inDrawOrder.add(firstDiscard);
        Collections.addAll(inDrawOrder, drawOrder);
        // Deck.draw() takes from the end of the list, so reverse the draw order.
        Collections.reverse(inDrawOrder);
        return new Round(players, new MoveValidator(), new Deck(inDrawOrder));
    }

    static void setHand(Player player, Card... cards) {
        player.getHand().clear();
        for (Card card : cards) {
            player.getHand().add(card);
        }
    }

    static List<Player> players(int count) {
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            players.add(new Player("P" + i));
        }
        return players;
    }

    static Card num(CardColor color, CardValue value) {
        return new NumberCard(color, value);
    }

    static Card red(int number) {
        return num(CardColor.RED, CardValue.values()[number]);
    }

    static Card blue(int number) {
        return num(CardColor.BLUE, CardValue.values()[number]);
    }

    static Card green(int number) {
        return num(CardColor.GREEN, CardValue.values()[number]);
    }
}
