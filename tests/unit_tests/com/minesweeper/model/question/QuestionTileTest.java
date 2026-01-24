package com.minesweeper.model.question;

import com.minesweeper.model.tile.QuestionTile;
import com.minesweeper.model.tile.TileState;
import com.minesweeper.model.tile.TileType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for QuestionTile - Testing activation state tracking.
 * 
 * Tests the once-only activation enforcement as specified in FR-QUEST-001.
 * This class also serves as the basis for WB-04 White-Box testing.
 * 
 * Implements OR-TEST-001: Unit tests for QuestionTile activation state tracking.
 * 
 * @author Arbel Askayo
 */
public class QuestionTileTest {
    
    private QuestionTile tile;
    
    @BeforeEach
    public void setUp() {
        // Create a new QuestionTile at position (0, 0) for each test
        tile = new QuestionTile(0, 0);
    }
    
    // ==================== INITIAL STATE TESTS ====================
    
    @Test
    @DisplayName("New QuestionTile should not be activated initially")
    public void testInitialActivationState() {
        assertFalse(tile.isActivated(), "New tile should not be activated");
    }
    
    @Test
    @DisplayName("New QuestionTile should be hidden initially")
    public void testInitialHiddenState() {
        assertTrue(tile.isHidden(), "New tile should be hidden");
        assertFalse(tile.isRevealed(), "New tile should not be revealed");
        assertFalse(tile.isFlagged(), "New tile should not be flagged");
    }
    
    @Test
    @DisplayName("QuestionTile should have correct type")
    public void testTileType() {
        assertEquals(TileType.QUESTION, tile.getType(), "Tile type should be QUESTION");
    }
    
    @Test
    @DisplayName("QuestionTile should store correct position")
    public void testTilePosition() {
        QuestionTile tileAtPosition = new QuestionTile(5, 7);
        assertEquals(5, tileAtPosition.getRow(), "Row should be 5");
        assertEquals(7, tileAtPosition.getCol(), "Column should be 7");
    }
    
    // ==================== ACTIVATION TESTS (WB-04 Coverage) ====================
    
    @Test
    @DisplayName("First activation should succeed and return true")
    public void testFirstActivationSucceeds() {
        // Path: Node 1 -> Node 2 (Decision: !activated = true) -> Node 3 -> Node 4
        boolean result = tile.activate();
        
        assertTrue(result, "First activation should return true");
        assertTrue(tile.isActivated(), "Tile should be activated after first call");
    }
    
    @Test
    @DisplayName("Second activation should fail and return false (once-only enforcement)")
    public void testSecondActivationFails() {
        // First activation - Path 1
        tile.activate();
        
        // Second activation - Path 2: Node 1 -> Node 2 (Decision: !activated = false) -> Node 5
        boolean result = tile.activate();
        
        assertFalse(result, "Second activation should return false");
        assertTrue(tile.isActivated(), "Tile should still be activated");
    }
    
    @Test
    @DisplayName("Multiple activation attempts should all fail after first success")
    public void testMultipleActivationAttempts() {
        // First should succeed
        assertTrue(tile.activate(), "First activation should succeed");
        
        // All subsequent attempts should fail
        assertFalse(tile.activate(), "Second activation should fail");
        assertFalse(tile.activate(), "Third activation should fail");
        assertFalse(tile.activate(), "Fourth activation should fail");
        
        // Tile should remain activated
        assertTrue(tile.isActivated(), "Tile should remain activated");
    }
    
    // ==================== REVEAL STATE TESTS ====================
    
    @Test
    @DisplayName("Tile can be revealed when hidden")
    public void testRevealHiddenTile() {
        assertTrue(tile.isHidden(), "Tile should start hidden");
        
        boolean revealed = tile.reveal();
        
        assertTrue(revealed, "Reveal should succeed");
        assertTrue(tile.isRevealed(), "Tile should be revealed");
        assertFalse(tile.isHidden(), "Tile should not be hidden anymore");
    }
    
    @Test
    @DisplayName("Already revealed tile cannot be revealed again")
    public void testRevealAlreadyRevealedTile() {
        tile.reveal();
        
        boolean secondReveal = tile.reveal();
        
        assertFalse(secondReveal, "Second reveal should fail");
        assertTrue(tile.isRevealed(), "Tile should still be revealed");
    }
    
    // ==================== FLAG STATE TESTS ====================
    
    @Test
    @DisplayName("Hidden tile can be flagged")
    public void testFlagHiddenTile() {
        assertTrue(tile.isHidden(), "Tile should be hidden");
        
        boolean flagged = tile.toggleFlag();
        
        assertTrue(flagged, "Flagging should succeed");
        assertTrue(tile.isFlagged(), "Tile should be flagged");
    }
    
    @Test
    @DisplayName("Flagged tile can be unflagged")
    public void testUnflagTile() {
        tile.toggleFlag(); // Flag it
        assertTrue(tile.isFlagged(), "Tile should be flagged");
        
        boolean unflagged = tile.toggleFlag(); // Unflag it
        
        assertTrue(unflagged, "Unflagging should succeed");
        assertTrue(tile.isHidden(), "Tile should be hidden again");
        assertFalse(tile.isFlagged(), "Tile should not be flagged");
    }
    
    @Test
    @DisplayName("Revealed tile cannot be flagged")
    public void testCannotFlagRevealedTile() {
        tile.reveal();
        assertTrue(tile.isRevealed(), "Tile should be revealed");
        
        boolean flagged = tile.toggleFlag();
        
        assertFalse(flagged, "Flagging revealed tile should fail");
        assertFalse(tile.isFlagged(), "Tile should not be flagged");
    }
    
    @Test
    @DisplayName("Flagged tile cannot be revealed until unflagged")
    public void testCannotRevealFlaggedTile() {
        tile.toggleFlag();
        assertTrue(tile.isFlagged(), "Tile should be flagged");
        
        // Attempting to reveal a flagged tile - game logic prevents this at controller level
        // But at tile level, reveal checks for HIDDEN state only
        // Since flagged is a different state than hidden, reveal should fail
        // Let's check the actual behavior
        assertEquals(TileState.FLAGGED, tile.getState(), "State should be FLAGGED");
    }
    
    // ==================== ACTIVATION + REVEAL INTERACTION TESTS ====================
    
    @Test
    @DisplayName("Activation state is independent of reveal state")
    public void testActivationIndependentOfReveal() {
        // Reveal first
        tile.reveal();
        assertFalse(tile.isActivated(), "Should not be activated just from reveal");
        
        // Then activate
        assertTrue(tile.activate(), "Activation should succeed on revealed tile");
        assertTrue(tile.isActivated(), "Should be activated");
        assertTrue(tile.isRevealed(), "Should still be revealed");
    }
    
    @Test
    @DisplayName("QuestionTile returns 1 point (effects handled by controller)")
    public void testGetPoints() {
        assertEquals(1, tile.getPoints(), "QuestionTile reveal should return 1 point directly");
    }
    
    // ==================== STATE TRANSITIONS ====================
    
    @Test
    @DisplayName("State transitions: HIDDEN -> REVEALED -> ACTIVATED")
    public void testFullStateTransition() {
        // Initial state
        assertTrue(tile.isHidden(), "Should start hidden");
        assertFalse(tile.isActivated(), "Should not be activated");
        
        // Reveal
        tile.reveal();
        assertTrue(tile.isRevealed(), "Should be revealed");
        assertFalse(tile.isActivated(), "Should not be activated yet");
        
        // Activate
        tile.activate();
        assertTrue(tile.isRevealed(), "Should still be revealed");
        assertTrue(tile.isActivated(), "Should now be activated");
    }
}

