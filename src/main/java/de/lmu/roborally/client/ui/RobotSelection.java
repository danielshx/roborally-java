package de.lmu.roborally.client.ui;

import de.lmu.roborally.client.ApplicationCoordinator;
import de.lmu.roborally.client.ClientGameModel;
import de.lmu.roborally.client.lib.GameStage;
import de.lmu.roborally.client.lib.UIFramework.CommonApplicationCoordinator;
import de.lmu.roborally.client.ui.types.GameUI;
import de.lmu.roborally.network.message.payload.special.ErrorPayload;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import javafx.geometry.Insets;
import javafx.scene.layout.GridPane;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static de.lmu.roborally.client.ui.Util.ROBOT_IMAGE_PATHS;

public class RobotSelection implements GameUI {

    private static final Logger logger = LogManager.getLogger(RobotSelection.class);

    private final Map<StackPane, Integer> robotMap = new HashMap<>();
    private ClientGameModel clientGameModel;
    private ApplicationCoordinator coordinator;

    @FXML
    private GridPane robotGrid;

    @FXML
    private StackPane scalingGroup;

    @FXML
    private StackPane rootPane;

    @FXML
    private Button pickRobotButton;

    @FXML
    private Button backButton;

    @FXML
    private Label selectedError;

    private int selectedRobotIndex = -1;


    public void initialize() {
        logger.info("Initializing RobotSelection controller");
        setupRobotSelectionUI();

        Platform.runLater(() -> {
            if (scalingGroup.getScene() != null) {
                double w = scalingGroup.getScene().getWidth();
                double h = scalingGroup.getScene().getHeight();
                if (w > 0 && h > 0) {
                    double scale = Math.min(w / 600.0, h / 400.0);
                    scalingGroup.setScaleX(scale);
                    scalingGroup.setScaleY(scale);
                }
            }
        });


        backButton.setOnAction(event -> clientGameModel.viewStage.set(GameStage.Login));
    }

    /**
     * Event handler for the pick robot button
     * Called by FXML when the button is clicked
     */
    @FXML
    public void onPickRobotClick() {
        clientGameModel.sendHelloServerMessage("BlindeBonbons", false, "Version 1.0");
        clientGameModel.sendUserValues(clientGameModel.username.get(), selectedRobotIndex);
        startGame();
    }

    /**
     * Set the application coordinator
     *
     * @param coordinator the application coordinator
     */
    public void setCoordinator(ApplicationCoordinator coordinator) {
        this.coordinator = coordinator;
        logger.info("Coordinator set in RobotSelection");
        coordinator.getStage().setResizable(false);
    }



    @Override
    public <T extends CommonApplicationCoordinator> void setCoordinator(T coordinator) {
        if (coordinator instanceof ApplicationCoordinator appCoordinator) {
            this.coordinator = appCoordinator;

            logger.info("Coordinator set in RobotSelection");

            javafx.stage.Stage stage = appCoordinator.getStage();


            javafx.geometry.Rectangle2D screenBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
            stage.setX(screenBounds.getMinX());
            stage.setY(screenBounds.getMinY());
            stage.setWidth(screenBounds.getWidth());
            stage.setHeight(screenBounds.getHeight());

            stage.setResizable(false);
        } else {
            logger.error("Invalid coordinator type: {}", coordinator.getClass().getName());
        }
    }

    /**
     * Set the client game model
     *
     * @param model the client game model
     */
    public void setClientGameModel(ClientGameModel model) {
        this.clientGameModel = model;
        logger.info("ClientGameModel set in RobotSelection");

        clientGameModel.messages.onChange(p -> {
            Platform.runLater(() -> {
                p.stream().filter(payload -> payload instanceof ErrorPayload).forEach(l ->
                        selectedError.setText(((ErrorPayload) l).getError())
                );
            });
        });
    }


    @Override
    public String getResourcePath() {
        return "/de/lmu/roborally/view/RobotSelection.fxml";
    }

    /**
     * Set up the robot selection UI with robot images
     */
    private void setupRobotSelectionUI() {
        logger.debug("Setting up robot selection UI");

        int columns = 3;
        for (int i = 0; i < ROBOT_IMAGE_PATHS.length; i++) {
            StackPane robotPane = createRobotSelectionPane(i);

            int col = i % columns;
            int row = i / columns;


            robotGrid.add(robotPane, col, row);

            // renders images higher
            if (row == 0) {
                GridPane.setMargin(robotPane, new Insets(-10, 0, 0, 0));
            } else if (row == 1) {
                GridPane.setMargin(robotPane, new Insets(-30, 0, 0, 0));
            }
        }


    }

    /**
     * Create a robot selection pane with the robot image
     *
     * @param index the index of the robot in the ROBOT_IMAGE_PATHS array
     *
     * @return a StackPane with the robot image
     */
    private StackPane createRobotSelectionPane(int index) {
        StackPane pane = new StackPane();
        pane.setPrefSize(150, 150);

        // Selectionframe
        Rectangle highlight = new Rectangle(120, 120);
        highlight.setFill(Color.TRANSPARENT);
        highlight.setStroke(Color.DARKGOLDENROD);
        highlight.setStrokeWidth(4);
        highlight.setVisible(false);

        try {
            Image robotImage = new Image(Objects.requireNonNull(
                    getClass().getClassLoader().getResourceAsStream(ROBOT_IMAGE_PATHS[index])));
            ImageView imageView = new ImageView(robotImage);

            // skalable
            imageView.setPreserveRatio(true);
            imageView.setFitWidth(110);
            imageView.setFitHeight(110);

            pane.getChildren().addAll(imageView, highlight);
            robotMap.put(pane, index);

            pane.setOnMouseClicked(event -> selectRobot(pane, index));
            return pane;
        } catch (Exception e) {
            logger.error("Failed to load robot image: " + ROBOT_IMAGE_PATHS[index], e);
            return pane;
        }
    }


    /**
     * Handle robot selection
     *
     * @param selectedPane the pane that was selected
     * @param robotIndex   the index of the selected robot
     */
    private void selectRobot(StackPane selectedPane, int robotIndex) {
        logger.info("Robot selected: " + ROBOT_IMAGE_PATHS[robotIndex]);

        // Clear previous selection
        for (StackPane pane : robotMap.keySet()) {
            Rectangle highlight = (Rectangle) pane.getChildren().get(1);
            highlight.setVisible(false);
        }

        // Highlight the selected robot
        Rectangle highlight = (Rectangle) selectedPane.getChildren().get(1);
        highlight.setVisible(true);

        // Store the selection
        this.selectedRobotIndex = robotIndex;

        // Enable the pick robot button
        if (pickRobotButton != null) {
            pickRobotButton.setDisable(false);
            if (!pickRobotButton.getStyleClass().contains("glow")) {
                pickRobotButton.getStyleClass().add("glow");
            }
        }
    }

    /**
     * Start the game with the selected robot
     */
    private void startGame() {
        if (selectedRobotIndex < 0) {
            logger.warn("Attempted to start game without selecting a robot");
            return;
        }

        logger.info("Starting game with robot: " + ROBOT_IMAGE_PATHS[selectedRobotIndex]);

        // Store the selected robot in the game model
        if (clientGameModel != null) {
            String robotName = ROBOT_IMAGE_PATHS[selectedRobotIndex]
                    .replace("robots/", "")
                    .replace(".png", "");
            clientGameModel.selectedRobot.set(robotName.trim());
        } else {
            logger.error("ClientGameModel is null, cannot store selected robot");
        }
    }
}
