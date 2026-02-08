package de.lmu.roborally.client.ui.game;

import de.lmu.roborally.client.ClientGameModel;
import de.lmu.roborally.client.RRClientMessageDispatcher;
import de.lmu.roborally.client.lib.UIFramework.CommonApplicationCoordinator;
import de.lmu.roborally.client.ui.Util;
import de.lmu.roborally.client.ui.types.GameUI;
import de.lmu.roborally.common.types.Position;
import de.lmu.roborally.game.board.Tile;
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

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class StartPositionSelectionController implements GameUI {

    private static final Logger logger = LogManager.getLogger(StartPositionSelectionController.class);

    @FXML
    public ImageView robotImage;
    @FXML
    public Label playerNameLabel;
    @FXML
    public Label yourTurnLabel;
    @FXML
    public Label instructionLabel;
    @FXML
    public FlowPane startPositionContainer;
    @FXML
    public Button confirmButton;
    @FXML
    public ProgressBar timerProgressBar;

    private ClientGameModel clientGameModel;
    private Position selectedPosition;
    private final int TIMER_DURATION_SECONDS = 30;


    @Override
    public void setClientGameModel(ClientGameModel model) {
        this.clientGameModel = model;

        // Initialize timer progress listener
        setupTimerProgressBar();

        // Update player information
        clientGameModel.username.onChange(unused -> Platform.runLater(this::updatePlayerInfo));
        clientGameModel.robots.onChange(unused -> Platform.runLater(this::updateRobotInfo));
        clientGameModel.ourTurn.onChange(unused -> Platform.runLater(this::updateTurnDisplay));

        // Initialize displays
        Platform.runLater(() -> {
            updatePlayerInfo();
            updateRobotInfo();
            updateTurnDisplay();
            setupStartPositionSelection();
        });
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

                    double progress = (double) newVal / TIMER_DURATION_SECONDS;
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
                double progress = (double) currentCountdown / TIMER_DURATION_SECONDS;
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

    private void updateTurnDisplay() {
        if (clientGameModel.ourTurn.get()) {
            yourTurnLabel.setText("Your Turn - Select a Starting Position");
            yourTurnLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: green; -fx-font-weight: bold;");
        } else {
            yourTurnLabel.setText("Waiting for other players...");
            yourTurnLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: yellow;");
        }
    }

    public List<Position> getAvailableSpawns() {
        if (clientGameModel.board.get() == null) {
            return List.of();
        }
        return Arrays.stream(clientGameModel.board.get().getSpawnTiles())
                .map(Tile::getPosition)
                .filter(p -> !clientGameModel.startingPositions.containsValue(p))
                .collect(Collectors.toList());
    }

    private void setupStartPositionSelection() {
        startPositionContainer.getChildren().clear();
        List<Position> availablePositions = getAvailableSpawns();

        for (Position pos : availablePositions) {
            StackPane positionView = createPositionView(pos);
            startPositionContainer.getChildren().add(positionView);
        }
    }

    private StackPane createPositionView(Position position) {
        StackPane positionPane = new StackPane();
        positionPane.setPrefSize(100, 50);
        positionPane.setStyle("-fx-background-color: rgba(255,255,255,0); -fx-border-color: #999999; -fx-border-width: 2px; -fx-border-radius: 5px; -fx-cursor: hand;");

        Label positionLabel = new Label(String.format("(%d, %d)", position.x(), position.y()));
        positionLabel.setStyle("-fx-font-weight: bold;");
        positionPane.getChildren().add(positionLabel);

        positionPane.setOnMouseClicked(event -> {
            selectPosition(position, positionPane);
        });

        return positionPane;
    }

    private void selectPosition(Position position, StackPane selectedPane) {
        // Reset style of all other panes
        for (javafx.scene.Node node : startPositionContainer.getChildren()) {
            node.setStyle("-fx-background-color: rgba(224,224,224,0); -fx-border-color: #999999; -fx-border-width: 2px; -fx-border-radius: 5px; -fx-cursor: hand;");
        }

        // Highlight the selected pane
        selectedPane.setStyle("-fx-background-color: rgba(160,224,160,0); -fx-border-color: #ffd700; -fx-border-width: 2px; -fx-border-radius: 5px; -fx-cursor: hand;");


        if (clientGameModel.clientNetworkService.getMessageDispatcher() instanceof RRClientMessageDispatcher dispatcher) {
            if (dispatcher.getBoardController() != null) {
                // Clear previous highlights
                dispatcher.getBoardController().clearAllHighlights();
                // Highlight the selected tile on the board
                dispatcher.getBoardController().highlightTile(position.x(), position.y());
            }
        }

        this.selectedPosition = position;
        confirmButton.setDisable(false);
    }

    @FXML
    private void confirmSelection() {
        if (selectedPosition != null) {
            clientGameModel.sendSelectSpawnMessage(selectedPosition.x(), selectedPosition.y());
            confirmButton.setDisable(true);
            instructionLabel.setText("Starting position selected. Waiting for game to start...");

            if (clientGameModel.clientNetworkService.getMessageDispatcher() instanceof RRClientMessageDispatcher dispatcher) {
                if (dispatcher.getBoardController() != null) {
                    dispatcher.getBoardController().clearAllHighlights();
                }
            }
        }
    }

    public void resetForNewRound() {
        Platform.runLater(() -> {
            selectedPosition = null;
            confirmButton.setDisable(true);
            instructionLabel.setText("Select your starting position:");
            setupStartPositionSelection();
        });
    }

    @Override
    public void setCoordinator(CommonApplicationCoordinator coordinator) {
        // Not needed for this controller
    }

    @Override
    public String getResourcePath() {
        return "/de/lmu/roborally/view/StartPositionSelection.fxml";
    }

    public void initialize() {
        // Initialization logic
    }
}

