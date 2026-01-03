package com.minesweeper.model.observer;

import com.minesweeper.model.Difficulty;
import com.minesweeper.model.GameManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Observer Pattern implementation.
 * Verifies that GameManager correctly notifies observers of state changes.
 */
public class GameObserverTest {

    private GameManager gameManager;
    private MockObserver observer;

    // Inner class mock observer for testing
    private static class MockObserver implements GameObserver {
        boolean scoreChanged = false;
        boolean livesChanged = false;
        boolean turnChanged = false;
        boolean messageReceived = false;
        
        int lastSharedScore = -1;
        int lastCurrentHearts = -1;
        int lastActivePlayer = -1;

        @Override
        public void onScoreChanged(int distinctScore, int sharedScore) {
            scoreChanged = true;
            lastSharedScore = sharedScore;
        }

        @Override
        public void onLivesChanged(int currentHearts, int maxHearts) {
            livesChanged = true;
            lastCurrentHearts = currentHearts;
        }

        @Override
        public void onTurnChanged(int activePlayer) {
            turnChanged = true;
            lastActivePlayer = activePlayer;
        }

        @Override
        public void onGameMessage(String message) {
            messageReceived = true;
        }
        
        void reset() {
            scoreChanged = false;
            livesChanged = false;
            turnChanged = false;
            messageReceived = false;
        }
    }

    @BeforeEach
    public void setUp() {
        gameManager = new GameManager();
        observer = new MockObserver();
        gameManager.addObserver(observer);
        
        // Start a game to initialize ScoreLifeManager
        gameManager.startNewGame(Difficulty.EASY, "P1", "P2");
        observer.reset(); // Reset signals from startup
    }

    @Test
    public void testScoreNotification() {
        // Assume initial score is 0
        gameManager.modifyScore(10);
        
        assertTrue(observer.scoreChanged, "Observer should be notified of score change");
        assertEquals(10, observer.lastSharedScore, "Score should match update");
    }

    @Test
    public void testLivesNotification() {
        // Assume initial hearts are 3 (EASY) or based on difficulty
        int initialHearts = gameManager.getSharedHearts();
        
        gameManager.modifyHearts(-1);
        
        assertTrue(observer.livesChanged, "Observer should be notified of hearts change");
        assertEquals(initialHearts - 1, observer.lastCurrentHearts, "Hearts count should match update");
    }

    @Test
    public void testTurnNotification() {
        int initialPlayer = gameManager.getActivePlayerNum();
        
        gameManager.switchTurn();
        
        assertTrue(observer.turnChanged, "Observer should be notified of turn switch");
        assertNotEquals(initialPlayer, observer.lastActivePlayer, "Active player should change");
    }
}
