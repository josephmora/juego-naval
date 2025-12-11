package com.cvc.batalla_naval.test;

import com.cvc.batalla_naval.Model.*;
import com.cvc.batalla_naval.exceptions.InvalidShotException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameModelTest {
    private GameModel gameModel;

    @BeforeEach
    void setUp() {
        gameModel = new GameModel("TestPlayer");
    }

    @Test
    void testInitialGameState() {
        assertEquals(GameState.GamePhase.SHIP_PLACEMENT, gameModel.getCurrentPhase());
        assertTrue(gameModel.isHumanTurn());
        assertEquals(0, gameModel.getTurnCount());
        assertFalse(gameModel.isGameOver());
    }

    @Test
    void testHumanFireShot() throws InvalidShotException {
        // Note: This test requires the game to be in BATTLE phase
        // In practice, you'd need to place ships first
        // This is a simplified test

        // We'll test that the method throws when not in battle phase
        assertThrows(IllegalStateException.class, () ->
                gameModel.humanFireShot(new Position(0, 0)));
    }

    @Test
    void testGetGameState() {
        GameState state = gameModel.getGameState();
        assertNotNull(state);
        assertEquals("TestPlayer", state.getHumanPlayer().getNickname());
        assertEquals(GameState.GamePhase.SHIP_PLACEMENT, state.getCurrentPhase());
    }
}