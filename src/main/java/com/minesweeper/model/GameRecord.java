package com.minesweeper.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single game history record.
 * Implements data object for FR-HIST-002.
 */
public class GameRecord {
    private String timestamp;
    private String player1;
    private String player2;
    private String difficulty;
    private String finalScore;
    private String outcome;
    
    // Formatter for display
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public GameRecord(String timestamp, String player1, String player2, String difficulty, String finalScore, String outcome) {
        this.timestamp = timestamp;
        this.player1 = player1;
        this.player2 = player2;
        this.difficulty = difficulty;
        this.finalScore = finalScore;
        this.outcome = outcome;
    }

    // Constructor for creating new records
    public GameRecord(String player1, String player2, String difficulty, int finalScore, String outcome) {
        this.timestamp = LocalDateTime.now().format(FORMATTER);
        this.player1 = player1;
        this.player2 = player2;
        this.difficulty = difficulty;
        this.finalScore = String.valueOf(finalScore);
        this.outcome = outcome;
    }

    public String getTimestamp() { return timestamp; }
    public String getPlayer1() { return player1; }
    public String getPlayer2() { return player2; }
    public String getDifficulty() { return difficulty; }
    public String getFinalScore() { return finalScore; }
    public String getOutcome() { return outcome; }
    
    /**
     * Convert to CSV format.
     */
    public String toCsvRow() {
        return String.join(",", 
            escape(timestamp), 
            escape(player1), 
            escape(player2), 
            escape(difficulty), 
            escape(finalScore), 
            escape(outcome)
        );
    }
    
    private String escape(String field) {
        if (field == null) return "";
        // Basic CSV escaping if needed (though names shouldn't contain commas usually, better safe)
        if (field.contains(",")) {
            return "\"" + field + "\"";
        }
        return field;
    }
    
    public static GameRecord fromCsvRow(String row) {
        String[] parts = row.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)"); // Split by comma ignoring quotes
        if (parts.length >= 6) {
            return new GameRecord(
                parts[0].replace("\"", ""),
                parts[1].replace("\"", ""),
                parts[2].replace("\"", ""),
                parts[3].replace("\"", ""),
                parts[4].replace("\"", ""),
                parts[5].replace("\"", "")
            );
        }
        return null;
    }
}
