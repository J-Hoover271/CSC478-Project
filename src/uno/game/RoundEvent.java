package uno.game;

import uno.cards.Card;
import uno.cards.CardColor;
import uno.player.Player;

/**
 * Something that happened during a {@link Round}. The round queues these as they happen, and
 * {@link Game} passes them on to its {@link GameListener}s after each action. Package-private:
 * the Controller only sees the {@code GameListener} methods.
 */
sealed interface RoundEvent {
    /** A card was dealt to a player at the start of the round. */
    record Dealt(Player player, Card card) implements RoundEvent {}

    /** A player chose to draw a card (penalty cards are not reported). */
    record Drawn(Player player, Card card) implements RoundEvent {}

    /** A card was flipped into the discard pile at the start of the round */
    record Flipped(Card card) implements RoundEvent {}

    /** A player played a card onto the discard pile. */
    record Played(Player player, Card card) implements RoundEvent {}

    /** A player received a card penalty */
    record Penalty(Player player, Card card) implements RoundEvent {}

    /** A player called UNO. */
    record UnoCalled(Player player) implements RoundEvent {}

    /** A player was caught not calling UNO and drew {@link Round#UNO_PENALTY} cards. */
    record UnoCaught(Player caught, Player catcher) implements RoundEvent {}

    /** It is now this player's turn. */
    record TurnChanged(Player current) implements RoundEvent {}

    /** A wild was played; the round waits for {@link Round#chooseColor}. */
    record AwaitingColor(Player player) implements RoundEvent {}

    /** A player drew a playable card; the round waits for them to play it or pass. */
    record AwaitingPlayOrPass(Player player, Card drawn) implements RoundEvent {}

    /** A player chose the color after playing a wild. */
    record ColorChosen(Player player, CardColor color) implements RoundEvent {}
}
