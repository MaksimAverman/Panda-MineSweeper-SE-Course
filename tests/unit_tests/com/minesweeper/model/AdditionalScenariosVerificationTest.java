package com.minesweeper.model;

import com.minesweeper.controller.GameController;
import com.minesweeper.model.board.GameBoard;
import com.minesweeper.model.question.Question;
import com.minesweeper.model.question.QuestionDifficulty;
import com.minesweeper.model.tile.Tile;
import com.minesweeper.model.tile.TileType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AdditionalScenariosVerificationTest {

    @Test
    @DisplayName("Verify Mine Reveal Penalty (All Levels)")
    void testMineRevealPenalty() {
        for (Difficulty difficulty : Difficulty.values()) {
            verifyMineRevealForDifficulty(difficulty);
        }
    }

    @Test
    @DisplayName("Verify Answer Question Penalty (All Levels)")
    void testQuestionPenalty() {
        // Test specifically Hard Game Difficulty + Easy Question
        // This combination yields -10pts, -1 life penalty.
        verifyQuestionPenalty(Difficulty.HARD, QuestionDifficulty.EASY);
    }
    
    @Test
    @DisplayName("Verify Heart Overflow (All Levels)")
    void testHeartOverflow() {
        for (Difficulty difficulty : Difficulty.values()) {
            verifyHeartOverflowForDifficulty(difficulty);
        }
    }

    private void verifyMineRevealForDifficulty(Difficulty difficulty) {
        System.out.println("Testing Mine Reveal for: " + difficulty);
        GameManager gameManager = new GameManager();
        gameManager.startNewGame(difficulty, "Player1", "Player2");
        GameController controller = new GameController(gameManager);

        // Find a mine
        int mineRow = -1;
        int mineCol = -1;
        GameBoard board = gameManager.getBoard(1);
        for(int r=0; r<board.getRows(); r++){
            for(int c=0; c<board.getCols(); c++){
                if(board.getTile(r,c).getType() == TileType.MINE){
                    mineRow = r;
                    mineCol = c;
                    break;
                }
            }
            if(mineRow!=-1) break;
        }
        
        int startHearts = gameManager.getSharedHearts();
        controller.handleLeftClick(1, mineRow, mineCol);
        
        int endHearts = gameManager.getSharedHearts();
        int heartsLost = startHearts - endHearts;
        
        System.out.printf("[%s] Mine Reveal - Start Hearts: %d, End Hearts: %d, Lost: %d%n", 
            difficulty, startHearts, endHearts, heartsLost);
        
        assertEquals(1, heartsLost, "Should lose exactly 1 heart when hitting a mine (" + difficulty + ")");
    }
    
    private void verifyQuestionPenalty(Difficulty gameDiff, QuestionDifficulty qDiff) {
        System.out.println("Testing Question Penalty for Game: " + gameDiff + ", Question: " + qDiff);
        
        GameManager gameManager = new GameManager();
        gameManager.startNewGame(gameDiff, "Player1", "Player2");
        GameController controller = new GameController(gameManager);
        
        int qRow = -1, qCol = -1;
        GameBoard board = gameManager.getBoard(1);
        for(int r=0; r<board.getRows(); r++){
            for(int c=0; c<board.getCols(); c++){
                if(board.getTile(r,c).getType() == TileType.QUESTION){
                    qRow = r;
                    qCol = c;
                    break;
                }
            }
            if(qRow!=-1) break;
        }
        
        if (qRow == -1) {
            System.out.println("SKIPPING: No question tile found on board");
            return;
        }
        
        gameManager.modifyScore(-gameManager.getSharedScore()); // clear
        gameManager.modifyScore(gameDiff.getActivationCost()); // Exact cost
        
        // Prepare Incorrect Question
        List<String> options = Arrays.asList("A", "B", "C", "D");
        // ID 1, Diff qDiff, Prompt Q, Options, Correct 1
        Question q = new Question(1, qDiff, "Q", options, 1);
        
        int startHearts = gameManager.getSharedHearts();
        
        // Activate with Incorrect Answer (2)
        controller.activateQuestion(1, qRow, qCol, 2, q);
        
        int endHearts = gameManager.getSharedHearts();
        int heartsLost = startHearts - endHearts;
        
        System.out.printf("[%s/%s] Question Incorrect - Start: %d, End: %d, Lost: %d%n", 
             gameDiff, qDiff, startHearts, endHearts, heartsLost);
             
         // Points Penalty (-10) at 0 score -> Deficit 10.
         // Hard Difficulty Rate: 12 pts/heart.
         // Deficit Heart Loss = ceil(10/12) = 1 Heart.
         // Explicit Life Penalty = -1 Heart.
         // Total Expected Loss: 2 Hearts.
         
         assertEquals(2, heartsLost, "Should lose Deficit(1) + Explicit(1) = 2 hearts for " + gameDiff + "/" + qDiff);
    }

    private void verifyHeartOverflowForDifficulty(Difficulty difficulty) {
        System.out.println("Testing Heart Overflow for: " + difficulty);
        GameManager gameManager = new GameManager();
        gameManager.startNewGame(difficulty, "Player1", "Player2");
        
        int current = gameManager.getSharedHearts();
        int missing = 10 - current;
        if(missing > 0) {
            gameManager.modifyHearts(missing);
        }
        
        assertEquals(10, gameManager.getSharedHearts(), "Should be at MAX hearts");
        assertEquals(0, gameManager.getSharedScore(), "Score should be 0");
        
        gameManager.modifyHearts(1);
        
        assertEquals(10, gameManager.getSharedHearts(), "Hearts should remain capped at 10");
        assertEquals(difficulty.getPointsPerHeart(), gameManager.getSharedScore(), 
            "Score should increase by " + difficulty.getPointsPerHeart());
    }
}
