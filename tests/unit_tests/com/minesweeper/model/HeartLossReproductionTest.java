package com.minesweeper.model;

import com.minesweeper.controller.GameController;
import com.minesweeper.model.board.GameBoard;
import com.minesweeper.model.question.Question;
import com.minesweeper.model.question.QuestionDifficulty;
import com.minesweeper.model.tile.SurpriseTile;
import com.minesweeper.model.tile.Tile;
import com.minesweeper.model.tile.TileType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class HeartLossReproductionTest {

    @Test
    @DisplayName("Verify Fix: Mine Reveal (1 Heart Lost)")
    void testMineRevealFix() {
        // Setup: Hard Difficulty (Rate 12)
        GameManager gameManager = new GameManager();
        gameManager.startNewGame(Difficulty.HARD, "P1", "P2");
        GameController controller = new GameController(gameManager);
        
        // Find Mine
        int r = -1, c = -1;
        GameBoard board = gameManager.getBoard(1);
        for(int i=0; i<board.getRows(); i++) {
            for(int j=0; j<board.getCols(); j++) {
                if(board.getTile(i,j).getType() == TileType.MINE) {
                    r=i; c=j; break;
                }
            }
            if(r!=-1) break;
        }
        
        int startHearts = gameManager.getSharedHearts(); // 6
        controller.handleLeftClick(1, r, c);
        int endHearts = gameManager.getSharedHearts();
        
        System.out.println("Mine Reveal: Start=" + startHearts + ", End=" + endHearts);
        assertEquals(startHearts - 1, endHearts, "Mine Reveal should lose EXACTLY 1 Heart");
    }

    @Test
    @DisplayName("Verify Fix: Question Penalty (1 Heart Lost)")
    void testQuestionFix() {
        // Setup: Hard Difficulty (Rate 12)
        GameManager gameManager = new GameManager();
        gameManager.startNewGame(Difficulty.HARD, "P1", "P2");
        GameController controller = new GameController(gameManager);
        
        // Pay cost
        gameManager.modifyScore(Difficulty.HARD.getActivationCost());
        
        // Find Question
        int r = -1, c = -1;
        GameBoard board = gameManager.getBoard(1);
        for(int i=0; i<board.getRows(); i++) {
            for(int j=0; j<board.getCols(); j++) {
                if(board.getTile(i,j).getType() == TileType.QUESTION) {
                    r=i; c=j; break;
                }
            }
            if(r!=-1) break;
        }
        if (r == -1) return; // skip
        
        // Mock Question
        List<String> options = Arrays.asList("A", "B", "C", "D");
        // ID 1, Diff EASY, Prompt Q, Options, Correct 1
        Question q = new Question(1, QuestionDifficulty.EASY, "Q", options, 1);
        
        int startHearts = gameManager.getSharedHearts();
        // Answer Incorrectly (Index 2)
        // Hard/Easy -> -10pts, -1 Heart. 
        // Score 0.
        // Deficit: -10 pts. Hard Rate: 12 pts/heart. ceil(10/12) = 1 Heart lost from deficit.
        // Explicit: -1 Heart.
        // Total Expected: 2 Hearts lost.
        
        controller.activateQuestion(1, r, c, 2, q);
        
        int endHearts = gameManager.getSharedHearts();
        System.out.println("Question: Start=" + startHearts + ", End=" + endHearts);
        assertEquals(startHearts - 2, endHearts, "Question Penalty should lose Deficit (1) + Explicit (1) = 2 Hearts");
    }
    
    @Test
    @DisplayName("Verify Fix: Surprise Penalty (Accumulated Heart Lost)")
    void testSurpriseFix() {
        // Setup: Hard Difficulty (Rate 12)
        GameManager gameManager = new GameManager();
        gameManager.startNewGame(Difficulty.HARD, "P1", "P2");
        
        // Loop to find negative surprise
        boolean hitNegative = false;
             // Loop until negative found on clean state
             GameManager gm2 = new GameManager();
             gm2.startNewGame(Difficulty.HARD, "P1", "P2");
             
             for(int k=0; k<50; k++) {
                 int currentScore = gm2.getSharedScore();
                 int currentHearts = gm2.getSharedHearts();
                 
                 SurpriseTile t = new SurpriseTile(0, 0);
                 t.activate();
                 String msg = t.applyEffect(gm2.getScoreLifeManager());
                 
                 if (msg.contains("-1 Heart") && currentScore == 0) {
                     int newHearts = gm2.getSharedHearts();
                     // Hard Surprise: -16 Pts, -1 Heart.
                     // Rate: 12 pts/heart.
                     // Deficit: 16 pts -> ceil(16/12) = 2 Hearts lost.
                     // Explicit: 1 Heart.
                     // Total: 3 Hearts lost.
                     
                     System.out.println("Clean Verification Surprise: Start=" + currentHearts + ", End=" + newHearts);
                     assertEquals(currentHearts - 3, newHearts, "Surprise should lose Deficit(2) + Explicit(1) = 3 Hearts");
                     return;
                 }
                 // If positive, reset score
                 gm2.modifyScore(-gm2.getSharedScore());
                 // Reset hearts
                 gm2.modifyHearts(Difficulty.HARD.getStartingHearts() - gm2.getSharedHearts());
             }
    }
}
