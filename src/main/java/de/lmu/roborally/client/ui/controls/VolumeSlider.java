package de.lmu.roborally.client.ui.controls;

import de.lmu.roborally.client.lib.SoundManager;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.util.Duration;

/**
 * A custom JavaFX control for adjusting game volume.
 * It consists of a label and a slider, and controls the master volume
 * via the SoundManager singleton with debouncing to prevent rapid updates.
 * This component is compatible with SceneBuilder.
 */
public class VolumeSlider extends HBox {

    private final Slider volumeSlider;
    private Timeline debounceTimer;
    private static final double DEBOUNCE_DELAY_MS = 150.0;

    // JavaFX property for SceneBuilder compatibility
    private final DoubleProperty volume = new SimpleDoubleProperty(0.5);

    /**
     * Default constructor for SceneBuilder compatibility.
     */
    public VolumeSlider() {
        this(0.5); // Default volume
    }

    /**
     * Constructor with initial volume.
     * @param initialVolume The initial volume value (0.0 to 1.0)
     */
    public VolumeSlider(double initialVolume) {
        super(10); // Spacing between elements
        this.setAlignment(Pos.CENTER_LEFT);

        Label volumeLabel = new Label("Volume:");

        // Initialize with provided volume or try to get from SoundManager if available
        double startVolume = getSafeInitialVolume(initialVolume);
        volumeSlider = new Slider(0, 1, startVolume);
        volume.set(startVolume);

        HBox.setHgrow(volumeSlider, Priority.ALWAYS);

        // Bind the slider's value to our volume property
        volumeSlider.valueProperty().bindBidirectional(volume);

        // Listen for volume changes and debounce updates to SoundManager
        volume.addListener((obs, oldVal, newVal) ->
            debounceVolumeUpdate(newVal.doubleValue())
        );

        this.getChildren().addAll(volumeLabel, volumeSlider);
    }

    /**
     * Safely gets initial volume, handling cases where SoundManager might not be available
     * (such as in SceneBuilder design time).
     */
    private double getSafeInitialVolume(double fallback) {
        try {
            SoundManager soundManager = SoundManager.getInstance();
            return soundManager != null ? soundManager.getMasterVolume() : fallback;
        } catch (Exception e) {
            // SoundManager not available (design time), use fallback
            return fallback;
        }
    }

    /**
     * Debounces volume updates to prevent rapid successive calls to SoundManager.
     * @param newVolume The new volume value to set after the debounce delay.
     */
    private void debounceVolumeUpdate(double newVolume) {
        // Cancel any existing timer
        if (debounceTimer != null) {
            debounceTimer.stop();
        }

        // Create a new timer that will update the volume after the delay
        debounceTimer = new Timeline(new KeyFrame(
                Duration.millis(DEBOUNCE_DELAY_MS),
                event -> updateSoundManager(newVolume)
        ));
        debounceTimer.play();
    }

    /**
     * Safely updates SoundManager, handling cases where it might not be available.
     */
    private void updateSoundManager(double newVolume) {
        try {
            SoundManager soundManager = SoundManager.getInstance();
            if (soundManager != null) {
                soundManager.setMasterVolume(newVolume);
            }
        } catch (Exception e) {
            // SoundManager not available (design time), ignore
        }
    }

    // JavaFX Properties for SceneBuilder

    /**
     * Gets the volume property.
     * @return The volume property (0.0 to 1.0)
     */
    public DoubleProperty volumeProperty() {
        return volume;
    }

    /**
     * Gets the current volume value.
     * @return The volume value (0.0 to 1.0)
     */
    public double getVolume() {
        return volume.get();
    }

    /**
     * Sets the volume value.
     * @param value The volume value (0.0 to 1.0)
     */
    public void setVolume(double value) {
        volume.set(value);
    }

    /**
     * Gets the underlying Slider control.
     * @return The Slider instance.
     */
    public Slider getSlider() {
        return volumeSlider;
    }
}