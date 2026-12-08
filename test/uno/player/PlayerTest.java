package uno.player;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    @Test
    void playerIsHumanWithAnEmptyHand() {
        Player player = new Player("Sam");
        assertEquals("Sam", player.getName());
        assertEquals("Sam", player.toString());
        assertTrue(player.isHuman());
        assertNotNull(player.getHand());
        assertTrue(player.getHand().isEmpty());
    }

    @Test
    void aiPlayerIsNotHuman() {
        Player ai = new AIPlayer("Bot");
        assertEquals("Bot", ai.getName());
        assertFalse(ai.isHuman());
    }
}
