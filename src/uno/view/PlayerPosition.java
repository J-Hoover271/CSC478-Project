package uno.view;

import uno.cards.CardColor;

import java.util.List;

public enum PlayerPosition {
    BOTTOM("You"),
    LEFT("Left"),
    TOP("Top"),
    RIGHT("Right");

    private final String label;

    PlayerPosition(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static final List<PlayerPosition> PLAYER_POSITIONS = List.of(BOTTOM, LEFT, TOP, RIGHT);
}
