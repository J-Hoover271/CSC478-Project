package uno.cards;

/**
 * The round-level operations a card may use when it is played.
 * <p>
 * {@code uno.game.Round} implements this interface. Cards only see these three operations, so the
 * {@code uno.cards} package does not depend on the game package.
 */
public interface CardEffectContext {
    /**
     * The next player in turn order loses their turn. Calls add up: two calls skip two players.
     */
    void skipNextPlayer();

    /**
     * Reverses the direction of play. With exactly two players this also acts as a skip.
     */
    void reverseDirection();

    /**
     * The next player in turn order draws cards from the deck.
     *
     * @param count how many cards the next player draws
     */
    void nextPlayerDraws(int count);
}
