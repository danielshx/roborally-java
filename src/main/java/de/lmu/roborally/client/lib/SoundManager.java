package de.lmu.roborally.client.lib;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Manages all sound effects and background music for the RoboRally game.
 * Provides methods to play, stop, and control volume of different sound types.
 */
public class SoundManager {
    private static final Logger logger = LogManager.getLogger(SoundManager.class);

    // Singleton instance
    private static SoundManager instance;

    // Sound file paths
    private static final String SOUND_BASE_PATH = "/de/lmu/roborally/sounds/";

    // Sound types
    public enum SoundType {
        LOBBY_MUSIC("lobbySound.mp3", true),
        LASER_FIRE("laser-fire.mp3", false),
        VICTORY("victory.mp3", false);

        private final String fileName;
        private final boolean isLooping;

        SoundType(String fileName, boolean isLooping) {
            this.fileName = fileName;
            this.isLooping = isLooping;
        }

        public String getFileName() {
            return fileName;
        }

        public boolean isLooping() {
            return isLooping;
        }
    }

    // MediaPlayer instances for each sound
    private final Map<SoundType, MediaPlayer> mediaPlayers = new HashMap<>();

    // Volume controls
    private double masterVolume = 0.7;
    private double musicVolume = 0.5;
    private double effectsVolume = 0.8;

    // Sound enabled state
    private boolean soundEnabled = true;

    /**
     * Private constructor for singleton pattern
     */
    private SoundManager() {
        // Don't initialize sounds in constructor
    }

    /**
     * Gets the singleton instance of SoundManager
     * @return The SoundManager instance
     */
    public static synchronized SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }

    /**
     * Lazy initialization flag
     */
    private boolean initialized = false;

    /**
     * Initializes all sound files and creates MediaPlayer instances
     */
    private void initializeSounds() {
        if (initialized) return;

        try {
            try {
                // Create a minimal test to check if media libraries are available
                new Media("dummy://test");
            } catch (UnsatisfiedLinkError e) {
                logger.warn("JavaFX media libraries not available: {}", e.getMessage());
                logger.info("Sound system disabled due to missing media libraries");
                soundEnabled = false;
                initialized = true;
                return;
            } catch (Exception e) {
                // This is expected for the dummy URL, continue with initialization
            }

            for (SoundType soundType : SoundType.values()) {
                try {
                    String soundPath = SOUND_BASE_PATH + soundType.getFileName();
                    URL soundUrl = getClass().getResource(soundPath);

                    if (soundUrl == null) {
                        logger.warn("Sound file not found: {}", soundPath);
                        continue;
                    }

                    Media media = new Media(soundUrl.toString());
                    MediaPlayer player = new MediaPlayer(media);

                    // Configure player
                    if (soundType.isLooping()) {
                        player.setCycleCount(MediaPlayer.INDEFINITE);
                    }

                    // Set initial volume
                    updatePlayerVolume(player, soundType);

                    // Error handling
                    player.setOnError(() -> {
                        logger.error("Error playing sound {}: {}", soundType, player.getError());
                    });

                    mediaPlayers.put(soundType, player);
                    logger.info("Initialized sound: {}", soundType);

                } catch (Exception e) {
                    logger.error("Failed to initialize sound {}: {}", soundType, e.getMessage());
                }
            }
            initialized = true;
            logger.info("Sound system initialized successfully");
        } catch (Exception e) {
            logger.error("Failed to initialize sound system: {}", e.getMessage());
            soundEnabled = false;
        }
    }

    /**
     * Plays a sound effect
     * @param soundType The type of sound to play
     */
    public void playSound(SoundType soundType) {
        if (!soundEnabled) {
            return;
        }

        // Initialize sounds if not done yet
        if (!initialized) {
            initializeSounds();
        }

        if (!initialized) {
            logger.warn("Sound system not initialized, cannot play sound");
            return;
        }

        MediaPlayer player = mediaPlayers.get(soundType);
        if (player == null) {
            logger.warn("No player found for sound type: {}", soundType);
            return;
        }

        try {
            // Reset to beginning for sound effects
            if (!soundType.isLooping()) {
                player.seek(Duration.ZERO);
            }

            // Only start if not already playing (for looping sounds)
            if (player.getStatus() != MediaPlayer.Status.PLAYING) {
                player.play();
                logger.debug("Playing sound: {}", soundType);
            }

        } catch (Exception e) {
            logger.error("Error playing sound {}: {}", soundType, e.getMessage());
        }
    }

    /**
     * Stops a specific sound
     * @param soundType The type of sound to stop
     */
    public void stopSound(SoundType soundType) {
        MediaPlayer player = mediaPlayers.get(soundType);
        if (player != null && player.getStatus() == MediaPlayer.Status.PLAYING) {
            player.stop();
            logger.debug("Stopped sound: {}", soundType);
        }
    }

    /**
     * Stops all currently playing sounds
     */
    public void stopAllSounds() {
        mediaPlayers.values().forEach(player -> {
            if (player.getStatus() == MediaPlayer.Status.PLAYING) {
                player.stop();
            }
        });
        logger.debug("Stopped all sounds");
    }

    /**
     * Pauses a specific sound
     * @param soundType The type of sound to pause
     */
    public void pauseSound(SoundType soundType) {
        MediaPlayer player = mediaPlayers.get(soundType);
        if (player != null && player.getStatus() == MediaPlayer.Status.PLAYING) {
            player.pause();
            logger.debug("Paused sound: {}", soundType);
        }
    }

    /**
     * Resumes a paused sound
     * @param soundType The type of sound to resume
     */
    public void resumeSound(SoundType soundType) {
        MediaPlayer player = mediaPlayers.get(soundType);
        if (player != null && player.getStatus() == MediaPlayer.Status.PAUSED) {
            player.play();
            logger.debug("Resumed sound: {}", soundType);
        }
    }

    /**
     * Sets the master volume (affects all sounds)
     * @param volume Volume level between 0.0 and 1.0
     */
    public void setMasterVolume(double volume) {
        this.masterVolume = Math.max(0.0, Math.min(1.0, volume));
        updateAllVolumes();
        logger.debug("Set master volume to: {}", this.masterVolume);
    }

    /**
     * Sets the music volume
     * @param volume Volume level between 0.0 and 1.0
     */
    public void setMusicVolume(double volume) {
        this.musicVolume = Math.max(0.0, Math.min(1.0, volume));
        updateAllVolumes();
        logger.debug("Set music volume to: {}", this.musicVolume);
    }

    /**
     * Sets the sound effects volume
     * @param volume Volume level between 0.0 and 1.0
     */
    public void setEffectsVolume(double volume) {
        this.effectsVolume = Math.max(0.0, Math.min(1.0, volume));
        updateAllVolumes();
        logger.debug("Set effects volume to: {}", this.effectsVolume);
    }

    /**
     * Enables or disables all sounds
     * @param enabled True to enable sounds, false to disable
     */
    public void setSoundEnabled(boolean enabled) {
        this.soundEnabled = enabled;
        if (!enabled) {
            stopAllSounds();
        }
        logger.info("Sound enabled: {}", enabled);
    }

    /**
     * Gets the current master volume
     * @return The master volume level
     */
    public double getMasterVolume() {
        return masterVolume;
    }

    /**
     * Gets the current music volume
     * @return The music volume level
     */
    public double getMusicVolume() {
        return musicVolume;
    }

    /**
     * Gets the current effects volume
     * @return The effects volume level
     */
    public double getEffectsVolume() {
        return effectsVolume;
    }

    /**
     * Checks if sound is enabled
     * @return True if sound is enabled
     */
    public boolean isSoundEnabled() {
        return soundEnabled;
    }

    /**
     * Updates the volume for all players
     */
    private void updateAllVolumes() {
        for (Map.Entry<SoundType, MediaPlayer> entry : mediaPlayers.entrySet()) {
            updatePlayerVolume(entry.getValue(), entry.getKey());
        }
    }

    /**
     * Updates the volume for a specific player
     * @param player The MediaPlayer to update
     * @param soundType The type of sound
     */
    private void updatePlayerVolume(MediaPlayer player, SoundType soundType) {
        double volume = masterVolume;

        if (soundType.isLooping()) {
            // Background music
            volume *= musicVolume;
        } else {
            // Sound effects
            volume *= effectsVolume;
        }

        player.setVolume(volume);
    }

    /**
     * Checks if a specific sound is currently playing
     * @param soundType The sound type to check
     * @return True if the sound is playing
     */
    public boolean isPlaying(SoundType soundType) {
        MediaPlayer player = mediaPlayers.get(soundType);
        return player != null && player.getStatus() == MediaPlayer.Status.PLAYING;
    }

    /**
     * Cleanup method to dispose of all media players
     * Should be called when the application shuts down
     */
    public void cleanup() {
        stopAllSounds();
        mediaPlayers.values().forEach(MediaPlayer::dispose);
        mediaPlayers.clear();
        logger.info("SoundManager cleanup completed");
    }
}