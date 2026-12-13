package uno.cards;

import java.util.ArrayList;
import java.util.List;

/**
 * Test double for {@link CardEffectContext}: records every effect a card asks for.
 */
class RecordingContext implements CardEffectContext {
    int skips;
    int reverses;
    final List<Integer> draws = new ArrayList<>();

    @Override
    public void skipNextPlayer() {
        skips++;
    }

    @Override
    public void reverseDirection() {
        reverses++;
    }

    @Override
    public void nextPlayerDraws(int count) {
        draws.add(count);
    }
}
