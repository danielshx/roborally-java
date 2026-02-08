package de.lmu.roborally.client.ui.game;

import de.lmu.roborally.client.ClientGameModel;
import de.lmu.roborally.client.lib.CardTypeRessource;
import de.lmu.roborally.client.lib.UIFramework.CommonApplicationCoordinator;
import de.lmu.roborally.client.ui.Util;
import de.lmu.roborally.client.ui.types.GameUI;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Objects;

/**
 * Controls the player board UI, displaying information about the player's status,
 * cards, and robot. It updates the UI in response to changes in the ClientGameModel.
 */
public class PlayerBoardController implements GameUI {
    private static final Logger logger = LogManager.getLogger(PlayerBoardController.class);

    // Replace container references with labels
    /**
     * Displays the player's current energy cube count.
     */
    public Label energyLabel;
    /**
     * Displays the number of checkpoints the player has reached.
     */
    public Label checkpointLabel;

    /**
     * Container for the programming card slots (registers).
     */
    public HBox programmingContainer;
    /**
     * ImageView for the drawing stack. Shows the top card.
     */
    public ImageView drawingStack;
    /**
     * ImageView for the discard stack. Shows the top card.
     */
    public ImageView discardStack;
    /**
     * Displays the image of the player's robot.
     */
    public ImageView robotImage;
    /**
     * Displays the player's name.
     */
    public Label playerNameLabel;

    /**
     * Indicates whether it is the current player's turn.
     */
    public Label yourTurnLabel;

    /**
     * A progress bar that shows the remaining time for a turn.
     */
    public ProgressBar timerProgressBar;
    private final int TIMER_DURATION_SECONDS = 30;

    private ClientGameModel clientGameModel;

    /**
     * Sets the client game model and initializes listeners for UI updates.
     * This method is called when the UI is initialized and the model is available.
     * It binds UI components to the game state data in the model.
     *
     * @param model The client game model.
     */
    @Override
    public void setClientGameModel(ClientGameModel model) {
        this.clientGameModel = model;

        // Initialize timer progress listener
        setupTimerProgressBar();

        // Update the energy display when the energy cubes change
        clientGameModel.energyCubes.onChange(a -> {
            Platform.runLater(this::updateEnergyDisplay);
        });
        Platform.runLater(this::updateEnergyDisplay);

        // Update the checkpoint display when the checkpoint count changes
        clientGameModel.checkpointCount.onChange(a -> {
            Platform.runLater(this::updateCheckpointDisplay);
        });
        Platform.runLater(this::updateCheckpointDisplay);

        // Update the turn display when the active phase or our turn changes
        clientGameModel.ourTurn.onChange(a -> {
            Platform.runLater(this::updateTurnDisplay);
        });
        Platform.runLater(this::updateTurnDisplay);

        // Update the programming container with the current registers and played cards
        clientGameModel.registers.onChange(unused -> updateCardsContainer());
        clientGameModel.activePhase.onChange(unused -> updateCardsContainer());
        clientGameModel.playedCards.onChange(unused -> updateCardsContainer());
        clientGameModel.activeRegisters.onChange(unused -> updateCardsContainer());
        clientGameModel.ourTurn.onChange(unused -> updateCardsContainer());
        updateCardsContainer();

        // Add player name and robot name updates if needed
        clientGameModel.username.onChange(unused -> {
            Platform.runLater(this::updateNameDisplay);
        });
        Platform.runLater(this::updateNameDisplay);

        clientGameModel.robots.onChange(unused -> {
            Platform.runLater(this::updateRobotImage);
        });
        Platform.runLater(this::updateRobotImage);
    }

    /**
     * Updates the robot image based on the player's assigned robot figure.
     */
    public void updateRobotImage() {
        Platform.runLater(() -> {
            try {
                var s = "/" + Util.ROBOT_IMAGE_PATHS[clientGameModel.robots.get(clientGameModel.playerID.get()).getFigure().ordinal()];
                logger.info(s);
                robotImage.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream(s))));
            } catch (Exception e) {
                // do nothing if the image is not found
            }
        });
    }

    /**
     * Updates the player's name and robot's name on the display.
     */
    public void updateNameDisplay() {
        Platform.runLater(() -> {
            if (clientGameModel.username.get() != null) {
                playerNameLabel.setText(clientGameModel.username.get());
                playerNameLabel.setStyle("-fx-text-fill: gold; -fx-font-weight: bold; -fx-font-size: 24px;");
            }
        });
    }


    /**
     * Updates the turn indicator label to show whether it's the player's turn.
     */
    public void updateTurnDisplay() {
        if (clientGameModel.ourTurn.get()) {
            yourTurnLabel.setText("Your Turn");
            yourTurnLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: green; -fx-font-weight: bold;");
        } else {
            yourTurnLabel.setText("Waiting for other players...");
            yourTurnLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: yellow;");
        }
    }

    /**
     * Updates the programming card registers.
     * This method displays the cards in the registers. During the programming phase,
     * it shows the selected cards. During the activation phase, it shows played cards
     * and highlights the currently active register.
     */
    public void updateCardsContainer() {
        var r = clientGameModel.registers.get();
        Platform.runLater(() -> {
            programmingContainer.getChildren().forEach(c -> {
                // Update the image of the image view in the programmingContainer
                if (c instanceof javafx.scene.image.ImageView imageView) {
                    int index = programmingContainer.getChildren().indexOf(c);
                    var ref = new Object() {
                        String style = "-fx-background-color: #f0f0f0;";
                    };

                    imageView.setOnMouseClicked(event -> {
                        if (clientGameModel.activePhase.get() == 3 && clientGameModel.ourTurn.get()) {
                            if (index == clientGameModel.playedCards.size()) {
                                clientGameModel.sendPlayCard(clientGameModel.activeRegisters.get(clientGameModel.playerID.get()));
                            }
                        }
                    });
                    if (index < r.size()) {
                        String res = CardTypeRessource.fromCardType(r.get(index)).ressourcePath;

                        if (clientGameModel.activePhase.get() == 3) {

                            // If not in programming phase, show a placeholder or empty image
                            res = "Unknown.png"; // Use a placeholder image if needed
                            if (clientGameModel.playedCards.size() > index) {
                                // If in programming phase, use the played card's resource path
                                res = CardTypeRessource.valueOf(clientGameModel.playedCards.get(index).name()).ressourcePath;
                            }
                            if (index == clientGameModel.playedCards.size() && clientGameModel.ourTurn.get()) {
                                // Add a green border to the last register if it's the active one
                                ref.style = "-fx-border-color: green; -fx-border-width: 2px;";

                                var activeRegister = clientGameModel.activeRegisters.get(clientGameModel.playerID.get());
                                if (activeRegister != null) {
                                    res = CardTypeRessource.valueOf(activeRegister.name()).ressourcePath;
                                }
                            }
                        }

                        String finalRes = res;
                        imageView.setStyle(ref.style);
                        Platform.runLater(() -> imageView.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/de/lmu/roborally/assets/cards/" + finalRes)))));
                    } else {
                        Platform.runLater(() -> {
                            imageView.setImage(null);
                            imageView.setStyle(ref.style);
                        });
                    }
                }
            });
        });
    }

    /**
     * Sets up the timer progress bar, binding it to the countdown property in the game model.
     * The progress bar's color changes based on the remaining time.
     */
    public void setupTimerProgressBar() {
        Platform.runLater(() -> {
            timerProgressBar.setVisible(true);

            // Set up countdown change listener
            clientGameModel.countdown.onChange(newVal -> {
                Platform.runLater(() -> {
                    if (newVal <= 0) {
                        // Timer expired
                        timerProgressBar.setProgress(0);
                        timerProgressBar.setVisible(false);
                        return;
                    }

                    // Calculate progress (assuming 30 seconds total)
                    double progress = (double) newVal / TIMER_DURATION_SECONDS;
                    timerProgressBar.setProgress(progress);

                    // Change color based on time left
                    if (newVal <= 10) {
                        timerProgressBar.setStyle("-fx-accent: darkred;");
                    } else if (newVal <= 20) {
                        timerProgressBar.setStyle("-fx-accent: orange;");
                    } else {
                        timerProgressBar.setStyle("-fx-accent: green;");
                    }
                });
            });

            // Initialize with current countdown value
            int currentCountdown = clientGameModel.countdown.get();
            if (currentCountdown > 0) {
                double progress = (double) currentCountdown / TIMER_DURATION_SECONDS;
                timerProgressBar.setProgress(progress);

                if (currentCountdown <= 10) {
                    timerProgressBar.setStyle("-fx-accent: darkred;");
                } else if (currentCountdown <= 20) {
                    timerProgressBar.setStyle("-fx-accent: orange;");
                } else {
                    timerProgressBar.setStyle("-fx-accent: green;");
                }
            }
        });
    }

    /**
     * Sets the application coordinator.
     *
     * @param coordinator The application coordinator.
     * @throws IllegalArgumentException if the coordinator is not of type ApplicationCoordinator.
     */
    @Override
    public void setCoordinator(CommonApplicationCoordinator coordinator) {

    }

    @Override
    public String getResourcePath() {
        return "/de/lmu/roborally/view/PlayerBoard.fxml";
    }

    public void initialize() {
        // Initialization logic for PlayerBoardController
    }

    private void updateEnergyDisplay() {
        Platform.runLater(() -> {
            energyLabel.setText("Energy: " + clientGameModel.energyCubes.get());
            energyLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: orange;");
        });
    }

    /**
     * Updates the checkpoint display with the current number of reached checkpoints.
     */
    private void updateCheckpointDisplay() {
        Platform.runLater(() -> {
            checkpointLabel.setText("Checkpoints: " + clientGameModel.checkpointCount.get());
            checkpointLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: gold; -fx-font-weight: bold;");
        });
    }
}
