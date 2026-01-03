package com.minesweeper.utils;

import javafx.scene.media.AudioClip;

import java.net.URL;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Singleton utility class for managing and playing game sound effects.
 * Uses JavaFX AudioClip for low-latency playback of short sounds.
 * 
 * Sound files are loaded from /sounds/ directory in resources.
 * Pre-loads sounds at initialization for instant playback during gameplay.
 */
public class SoundManager {
    
    private static final Logger LOGGER = Logger.getLogger(SoundManager.class.getName());
    
    // Singleton instance
    private static SoundManager instance;
    
    // Mute state
    private boolean muted = false;
    
    // Sound effect clips
    private AudioClip explosionClip;
    private AudioClip gameOverClip;
    private AudioClip victoryClip;
    private AudioClip correctAnswerClip;
    private AudioClip incorrectAnswerClip;
    private AudioClip surpriseClip;
    
    // Sound paths
    private static final String SOUNDS_PATH = "/sounds/";
    private static final String EXPLOSION_SOUND = "bomb.wav";
    private static final String GAME_OVER_SOUND = "gameover.wav";
    private static final String VICTORY_SOUND = "victory.wav";
    private static final String CORRECT_ANSWER_SOUND = "correct.wav";
    private static final String INCORRECT_ANSWER_SOUND = "incorrect.wav";
    private static final String SURPRISE_SOUND = "surprise.wav";
    
    /**
     * Private constructor - loads all sound effects.
     */
    private SoundManager() {
        loadSounds();
    }
    
    /**
     * Get the singleton instance of SoundManager.
     * 
     * @return The SoundManager instance
     */
    public static synchronized SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }
    
    /**
     * Load all sound effect files.
     * Errors are logged but don't crash the application - sounds are optional.
     */
    private void loadSounds() {
        explosionClip = loadClip(EXPLOSION_SOUND);
        gameOverClip = loadClip(GAME_OVER_SOUND);
        victoryClip = loadClip(VICTORY_SOUND);
        correctAnswerClip = loadClip(CORRECT_ANSWER_SOUND);
        incorrectAnswerClip = loadClip(INCORRECT_ANSWER_SOUND);
        surpriseClip = loadClip(SURPRISE_SOUND);
    }
    
    /**
     * Load a single audio clip from resources.
     * 
     * @param filename The sound file name (in /sounds/ directory)
     * @return AudioClip if loaded successfully, null otherwise
     */
    private AudioClip loadClip(String filename) {
        try {
            URL resource = getClass().getResource(SOUNDS_PATH + filename);
            if (resource != null) {
                AudioClip clip = new AudioClip(resource.toExternalForm());
                LOGGER.info("Loaded sound: " + filename);
                return clip;
            } else {
                LOGGER.warning("Sound file not found: " + filename);
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to load sound: " + filename, e);
        }
        return null;
    }
    
    /**
     * Play the explosion sound effect.
     * Used when a player clicks on a mine.
     */
    public void playExplosion() {
        playClip(explosionClip);
    }
    
    /**
     * Play the game over sound effect.
     * Used when the game ends in a loss.
     */
    public void playGameOver() {
        playClip(gameOverClip);
    }
    
    /**
     * Play the victory sound effect.
     * Used when the player wins the game.
     */
    public void playVictory() {
        playClip(victoryClip);
    }
    
    /**
     * Play the correct answer sound effect.
     * Used when a question is answered correctly.
     */
    public void playCorrectAnswer() {
        playClip(correctAnswerClip);
    }
    
    /**
     * Play the incorrect answer sound effect.
     * Used when a question is answered incorrectly.
     */
    public void playIncorrectAnswer() {
        playClip(incorrectAnswerClip);
    }
    
    /**
     * Play the surprise sound effect.
     * Used when a surprise tile is activated.
     */
    public void playSurprise() {
        playClip(surpriseClip);
    }
    
    /**
     * Play an audio clip if it's available and not muted.
     * 
     * @param clip The AudioClip to play
     */
    private void playClip(AudioClip clip) {
        LOGGER.info("playClip called - clip: " + (clip != null ? "loaded" : "NULL") + ", muted: " + muted);
        if (clip != null && !muted) {
            clip.play();
            LOGGER.info("Sound played!");
        }
    }
    
    // ==================== MUTE CONTROL ====================
    
    /**
     * Check if sounds are muted.
     * 
     * @return true if muted, false otherwise
     */
    public boolean isMuted() {
        return muted;
    }
    
    /**
     * Set the mute state.
     * 
     * @param muted true to mute, false to unmute
     */
    public void setMuted(boolean muted) {
        this.muted = muted;
    }
    
    /**
     * Toggle the mute state.
     */
    public void toggleMute() {
        this.muted = !this.muted;
    }
}

