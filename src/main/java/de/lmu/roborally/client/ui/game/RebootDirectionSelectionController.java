package de.lmu.roborally.client.ui.game;

import de.lmu.roborally.client.ClientGameModel;
import de.lmu.roborally.client.lib.UIFramework.CommonApplicationCoordinator;
import de.lmu.roborally.client.ui.Util;
import de.lmu.roborally.client.ui.types.GameUI;
import de.lmu.roborally.common.types.Direction;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Objects;

public class RebootDirectionSelectionController implements GameUI {

    private static final Logger logger = LogManager.getLogger(RebootDirectionSelectionController.class);

    @FXML
    public ImageView robotImage;
    @FXML
    public Label playerNameLabel;
    @FXML
    public Label yourTurnLabel;
    @FXML
    public Label instructionLabel;
    @FXML
    public FlowPane rebootDirectionContainer;
    @FXML
    public Button confirmButton;
    public ProgressBar timerProgressBar;

    private ClientGameModel clientGameModel;
    private Direction selectedDirection;


    @Override
    public void setClientGameModel(ClientGameModel model) {
        this.clientGameModel = model;

        // Update player information
        clientGameModel.username.onChange(unused -> Platform.runLater(this::updatePlayerInfo));
        clientGameModel.robots.onChange(unused -> Platform.runLater(this::updateRobotInfo));

        // Initialize displays
        Platform.runLater(() -> {
            updatePlayerInfo();
            updateRobotInfo();
            setupDirectionSelection();
        });

        setupTimerProgressBar();
    }
    private void setupTimerProgressBar() {
        Platform.runLater(() -> {
            timerProgressBar.setVisible(true);

            clientGameModel.countdown.onChange(newVal -> {
                Platform.runLater(() -> {
                    if (newVal <= 0) {
                        timerProgressBar.setProgress(0);
                        timerProgressBar.setVisible(false);
                        return;
                    }

                    double progress = (double) newVal / 30;
                    timerProgressBar.setProgress(progress);

                    if (newVal <= 10) {
                        timerProgressBar.setStyle("-fx-accent: darkred;");
                    } else if (newVal <= 20) {
                        timerProgressBar.setStyle("-fx-accent: orange;");
                    } else {
                        timerProgressBar.setStyle("-fx-accent: green;");
                    }
                });
            });

            int currentCountdown = clientGameModel.countdown.get();
            if (currentCountdown > 0) {
                double progress = (double) currentCountdown / 30;
                timerProgressBar.setProgress(progress);
            }
        });
    }

    private void updatePlayerInfo() {
        if (clientGameModel.username.get() != null) {
            playerNameLabel.setText(clientGameModel.username.get());
            playerNameLabel.setStyle("-fx-text-fill: gold; -fx-font-weight: bold; -fx-font-size: 24px;");
        }
    }

    private void updateRobotInfo() {
        try {
            if (clientGameModel.robots.get(clientGameModel.playerID.get()) != null) {
                var robot = clientGameModel.robots.get(clientGameModel.playerID.get());

                String robotImagePath = "/" + Util.ROBOT_IMAGE_PATHS[robot.getFigure().ordinal()];
                robotImage.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream(robotImagePath))));
            }
        } catch (Exception e) {
            logger.warn("Could not update robot image", e);
        }
    }

    public List<Direction> getAvailableDirections() {
        return List.of(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST);
    }

    private void setupDirectionSelection() {
        rebootDirectionContainer.getChildren().clear();
        List<Direction> availableDirections = getAvailableDirections();

        yourTurnLabel.setText("Your Turn - Select a Reboot Direction");
        yourTurnLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");

        for (Direction dir : availableDirections) {
            StackPane directionView = createDirectionView(dir);
            rebootDirectionContainer.getChildren().add(directionView);
        }
    }

    private StackPane createDirectionView(Direction direction) {
        StackPane directionPane = new StackPane();
        directionPane.setPrefSize(100, 50);
        directionPane.setStyle("-fx-background-color: rgba(255,255,255,0); -fx-border-color: #999999; -fx-border-width: 2px; -fx-border-radius: 5px; -fx-cursor: hand;");

        Label directionLabel = new Label(direction.toString());
        directionLabel.setStyle("-fx-font-weight: bold;");
        directionPane.getChildren().add(directionLabel);

        directionPane.setOnMouseClicked(event -> {
            selectDirection(direction, directionPane);
        });

        return directionPane;
    }

    private void selectDirection(Direction direction, StackPane selectedPane) {
        // Reset style of all other panes
        for (javafx.scene.Node node : rebootDirectionContainer.getChildren()) {
            node.setStyle("-fx-background-color: rgba(224,224,224,0); -fx-border-color: #999999; -fx-border-width: 2px; -fx-border-radius: 5px; -fx-cursor: hand;");
        }

        // Highlight the selected pane
        selectedPane.setStyle("-fx-background-color: rgba(160,224,160,0); -fx-border-color: #006400; -fx-border-width: 2px; -fx-border-radius: 5px; -fx-cursor: hand;");

        this.selectedDirection = direction;
        confirmButton.setDisable(false);
    }

    @FXML
    private void confirmSelection() {
        if (selectedDirection != null) {
            clientGameModel.sendRebootDirection(selectedDirection);
            confirmButton.setDisable(true);
            instructionLabel.setText("Reboot direction selected. Waiting for game to continue...");
            clientGameModel.showRebootDirectionSelection.set(false);
        }
    }

    public void resetForNewRound() {
        Platform.runLater(() -> {
            selectedDirection = null;
            confirmButton.setDisable(true);
            instructionLabel.setText("Select your reboot direction:");
            setupDirectionSelection();
        });
    }

    @Override
    public void setCoordinator(CommonApplicationCoordinator coordinator) {
        // Not needed for this controller
    }

    @Override
    public String getResourcePath() {
        return "/de/lmu/roborally/view/RebootDirectionSelection.fxml";
    }

    public void initialize() {
        // Initialization logic
    }
}

