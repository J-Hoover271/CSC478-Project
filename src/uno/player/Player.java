package uno.player;

import uno.model.Hand;

/**
 * A player in the game: a name and a {@link Hand}.
 * <p>
 * A plain {@code Player} is a human, whose moves come from the user interface through the
 * Controller. Computer-controlled players use the {@link AIPlayer} subclass.
 */
public class Player {
    private final String name;
    private final Hand hand;

    /**
     * Creates a player with an empty hand.
     *
     * @param name the name shown in the user interface
     */
    public Player(String name) {
        this.name = name;
        this.hand = new Hand();
    }

    /**
     * Returns the player's display name.
     *
     * @return the player's display name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the player's hand. The hand belongs to the model; the View should only read it.
     *
     * @return the player's hand
     */
    public Hand getHand() {
        return hand;
    }

    /**
     * Returns {@code true} for a human player; {@link AIPlayer} returns {@code false}.
     *
     * @return {@code true} for a human player; {@link AIPlayer} returns {@code false}
     */
    public boolean isHuman() {
        return true;
    }

    /**
     * Returns the player's name.
     *
     * @return the player's name
     */
    @Override
    public String toString() {
        return name;
    }
}
