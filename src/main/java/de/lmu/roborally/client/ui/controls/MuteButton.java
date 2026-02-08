package de.lmu.roborally.client.controls;

import de.lmu.roborally.client.lib.SoundManager;
import javafx.scene.control.ToggleButton;

/**
 * A custom ToggleButton to mute and unmute the game's sound.
 * It interacts with the SoundManager singleton.
 */
public class MuteButton extends ToggleButton {

    private final SoundManager soundManager = SoundManager.getInstance();

    public MuteButton() {
        // The 'selected' property represents the "muted" state.
        // Initialize the button's state from the SoundManager.
        boolean isMuted = !soundManager.isSoundEnabled();
        setSelected(isMuted);
        updateText(isMuted);

        // Add a listener to handle state changes when the button is clicked.
        selectedProperty().addListener((obs, wasMuted, isMutedNow) -> {
            // When selected, sound is disabled (muted).
            soundManager.setSoundEnabled(!isMutedNow);
            updateText(isMutedNow);
        });
    }

    /**
     * Updates the button's text based on its mute state.
     * @param isMuted True if the sound is currently muted.
     */
    private void updateText(boolean isMuted) {
        setText(isMuted ? "Unmute" : "Mute");
    }
}