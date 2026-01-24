package com.minesweeper.utils;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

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
    private AudioClip goodSurpriseClip;
    private AudioClip badSurpriseClip;
    private AudioClip tileRevealClip;
    private AudioClip mineDefuseClip;
    private AudioClip badFlaggingClip;
    private AudioClip unflagClip;
    
    // Background music player (MediaPlayer supports looping)
    private MediaPlayer backgroundMusicPlayer;
    private boolean backgroundMusicPlaying = false;
    private Timeline fadeOutTimeline; // For smooth fade-out effect
    private Timeline fadeInTimeline;  // For smooth fade-in effect
    private static final double DEFAULT_MUSIC_VOLUME = 0.5;
    private static final double FADE_OUT_DURATION_SECONDS = 1.0;
    private static final double FADE_IN_DURATION_SECONDS = 2.0;
    
    // Sound paths
    private static final String SOUNDS_PATH = "/sounds/";
    private static final String BACKGROUND_MUSIC = "background_music.wav";
    private static final String EXPLOSION_SOUND = "bomb.wav";
    private static final String GAME_OVER_SOUND = "gameover.wav";
    private static final String VICTORY_SOUND = "victory.wav";
    private static final String CORRECT_ANSWER_SOUND = "correct.wav";
    private static final String INCORRECT_ANSWER_SOUND = "incorrect.wav";
    private static final String SURPRISE_SOUND = "surprise.wav";
    private static final String GOOD_SURPRISE_SOUND = "Good_Surprise.wav";
    private static final String BAD_SURPRISE_SOUND = "Bad_Surprise.wav";
    private static final String TILE_REVEAL_SOUND = "tile_Reveal.wav";
    private static final String MINE_DEFUSE_SOUND = "Mine_defuse.wav";
    private static final String BAD_FLAGGING_SOUND = "bad_Flagging.wav";
    private static final String UNFLAG_SOUND = "unflag.wav";
    
    /**
     * Private constructor - loads all sound effects and background music.
     */
    private SoundManager() {
        loadSounds();
        loadBackgroundMusic();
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
        goodSurpriseClip = loadClip(GOOD_SURPRISE_SOUND);
        badSurpriseClip = loadClip(BAD_SURPRISE_SOUND);
        tileRevealClip = loadClip(TILE_REVEAL_SOUND);
        mineDefuseClip = loadClip(MINE_DEFUSE_SOUND);
        badFlaggingClip = loadClip(BAD_FLAGGING_SOUND);
        unflagClip = loadClip(UNFLAG_SOUND);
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
     * Load the background music using MediaPlayer for looping support.
     */
    private void loadBackgroundMusic() {
        try {
            URL resource = getClass().getResource(SOUNDS_PATH + BACKGROUND_MUSIC);
            if (resource != null) {
                Media media = new Media(resource.toExternalForm());
                backgroundMusicPlayer = new MediaPlayer(media);
                backgroundMusicPlayer.setCycleCount(MediaPlayer.INDEFINITE); // Loop forever
                backgroundMusicPlayer.setVolume(DEFAULT_MUSIC_VOLUME); // Default volume for background music
                LOGGER.info("Background music loaded successfully");
            } else {
                LOGGER.warning("Background music file not found: " + BACKGROUND_MUSIC);
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to load background music: " + BACKGROUND_MUSIC, e);
        }
    }
    
    // ==================== BACKGROUND MUSIC CONTROL ====================
    
    /**
     * Start playing background music (loops indefinitely) with fade-in effect.
     * If music is already playing, does nothing (continues from current position).
     * When starting fresh (e.g., returning from game), resets mute state to unmuted.
     */
    public void playBackgroundMusic() {
        if (backgroundMusicPlayer != null) {
            // Cancel any ongoing fade-out
            if (fadeOutTimeline != null) {
                fadeOutTimeline.stop();
                fadeOutTimeline = null;
            }
            
            // Cancel any ongoing fade-in
            if (fadeInTimeline != null) {
                fadeInTimeline.stop();
                fadeInTimeline = null;
            }
            
            // If already playing, don't restart from beginning
            if (backgroundMusicPlaying) {
                return;
            }
            
            // When starting fresh, reset mute state so music always plays
            muted = false;
            backgroundMusicPlaying = true;
            
            // Start at volume 0 and fade in
            backgroundMusicPlayer.setVolume(0);
            backgroundMusicPlayer.seek(Duration.ZERO);
            backgroundMusicPlayer.play();
            
            // Create fade-in animation
            fadeInTimeline = new Timeline(
                new KeyFrame(Duration.ZERO, 
                    new KeyValue(backgroundMusicPlayer.volumeProperty(), 0)),
                new KeyFrame(Duration.seconds(FADE_IN_DURATION_SECONDS), 
                    new KeyValue(backgroundMusicPlayer.volumeProperty(), DEFAULT_MUSIC_VOLUME))
            );
            
            fadeInTimeline.setOnFinished(e -> fadeInTimeline = null);
            fadeInTimeline.play();
        }
    }
    
    /**
     * Stop the background music with a smooth fade-out effect.
     * Fades out over 2 seconds before stopping completely.
     */
    public void stopBackgroundMusic() {
        if (backgroundMusicPlayer != null && backgroundMusicPlaying) {
            backgroundMusicPlaying = false;
            
            // Cancel any existing fade-out
            if (fadeOutTimeline != null) {
                fadeOutTimeline.stop();
            }
            
            // Create fade-out animation
            fadeOutTimeline = new Timeline(
                new KeyFrame(Duration.ZERO, 
                    new KeyValue(backgroundMusicPlayer.volumeProperty(), backgroundMusicPlayer.getVolume())),
                new KeyFrame(Duration.seconds(FADE_OUT_DURATION_SECONDS), 
                    new KeyValue(backgroundMusicPlayer.volumeProperty(), 0))
            );
            
            // When fade completes, stop the player and reset volume for next time
            fadeOutTimeline.setOnFinished(e -> {
                backgroundMusicPlayer.stop();
                backgroundMusicPlayer.setVolume(DEFAULT_MUSIC_VOLUME);
                fadeOutTimeline = null;
            });
            
            fadeOutTimeline.play();
        }
    }
    
    /**
     * Check if background music is currently set to play.
     * 
     * @return true if background music is active (may be muted)
     */
    public boolean isBackgroundMusicPlaying() {
        return backgroundMusicPlaying;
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
     * Play the surprise sound effect (generic).
     * Used when a surprise tile is activated.
     */
    public void playSurprise() {
        playClip(surpriseClip);
    }
    
    /**
     * Play the good surprise sound effect.
     * Used when a positive surprise is received (hearts gained).
     */
    public void playGoodSurprise() {
        if (goodSurpriseClip != null) {
            playClip(goodSurpriseClip);
        } else {
            playSurprise(); // Fallback
        }
    }
    
    /**
     * Play the bad surprise sound effect.
     * Used when a negative surprise is received (hearts lost).
     */
    public void playBadSurprise() {
        if (badSurpriseClip != null) {
            playClip(badSurpriseClip);
        } else {
            playSurprise(); // Fallback
        }
    }
    
    /**
     * Play the tile reveal sound effect.
     * Used when a non-mine tile is revealed.
     */
    public void playTileReveal() {
        playClip(tileRevealClip);
    }
    
    /**
     * Play the mine defuse sound effect.
     * Used when correctly flagging a mine.
     */
    public void playMineDefuse() {
        playClip(mineDefuseClip);
    }
    
    /**
     * Play the bad flagging sound effect.
     * Used when incorrectly flagging a non-mine tile.
     */
    public void playBadFlagging() {
        playClip(badFlaggingClip);
    }
    
    /**
     * Play the unflag sound effect.
     * Used when removing a flag from a tile.
     */
    public void playUnflag() {
        playClip(unflagClip);
    }
    
    /**
     * Play an audio clip if it's available and not muted.
     * 
     * @param clip The AudioClip to play
     */
    private void playClip(AudioClip clip) {
        if (clip != null && !muted) {
            clip.play();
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
     * Also pauses/resumes background music accordingly.
     * 
     * @param muted true to mute, false to unmute
     */
    public void setMuted(boolean muted) {
        this.muted = muted;
        updateBackgroundMusicState();
    }
    
    /**
     * Toggle the mute state.
     * Also pauses/resumes background music accordingly.
     */
    public void toggleMute() {
        this.muted = !this.muted;
        updateBackgroundMusicState();
    }
    
    /**
     * Update background music state based on mute setting.
     * If muted, pause music; if unmuted and music should be playing, resume it.
     */
    private void updateBackgroundMusicState() {
        if (backgroundMusicPlayer != null && backgroundMusicPlaying) {
            if (muted) {
                backgroundMusicPlayer.pause();
            } else {
                backgroundMusicPlayer.play();
            }
        }
    }
}

