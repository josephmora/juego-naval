package com.cvc.batalla_naval.test;

import com.cvc.batalla_naval.Model.*;
import com.cvc.batalla_naval.persistence.GamePersistenceManager;
import com.cvc.batalla_naval.exceptions.GameException;
import org.junit.jupiter.api.*;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PersistenceTest {
    private static final String TEST_SAVE_FILE = "test_game_state.ser";
    private static final String TEST_STATS_FILE = "test_player_stats.csv";

    private GamePersistenceManager persistenceManager;

    @BeforeEach
    void setUp() {
        // Use test file names
        System.setProperty("save.file", TEST_SAVE_FILE);
        System.setProperty("stats.file", TEST_STATS_FILE);
    }

    @Test
    @Order(1)
    void testSaveGame() throws GameException {
        GameState state = createTestGameState();
        persistenceManager = new GamePersistenceManager();

        persistenceManager.saveGame(state);

        File saveFile = new File(TEST_SAVE_FILE);
        assertTrue(saveFile.exists());
        assertTrue(saveFile.length() > 0);
    }

    @Test
    @Order(2)
    void testLoadGame() throws GameException {
        persistenceManager = new GamePersistenceManager();

        GameState loadedState = persistenceManager.loadGame();
        assertNotNull(loadedState);
        assertEquals("TestPlayer", loadedState.getHumanPlayer().getNickname());
    }

    @Test
    @Order(3)
    void testSavePlayerStats() throws GameException {
        persistenceManager = new GamePersistenceManager();

        persistenceManager.savePlayerStats("TestPlayer", 1000, 1, 1, 75.5);

        File statsFile = new File(TEST_STATS_FILE);
        assertTrue(statsFile.exists());
    }

    private GameState createTestGameState() {
        Player human = new Player("TestPlayer");
        ComputerPlayer computer = new ComputerPlayer();
        return new GameState(human, computer,
                GameState.GamePhase.BATTLE, true, 10);
    }

    @AfterAll
    static void cleanUp() {
        // Delete test files
        new File(TEST_SAVE_FILE).delete();
        new File(TEST_STATS_FILE).delete();
        new File("game_log.txt").delete();
    }
}