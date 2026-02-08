package de.lmu.roborally.ai;

import de.lmu.roborally.ai.models.*;
import de.lmu.roborally.client.ApplicationCoordinator;
import de.lmu.roborally.client.ClientGameModel;
import de.lmu.roborally.client.lib.UIFramework.CommonApplicationCoordinator;
import de.lmu.roborally.client.ui.Util;
import de.lmu.roborally.client.ui.types.GameUI;
import de.lmu.roborally.network.message.payload.chat.ReceivedChatPayload;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import lombok.extern.log4j.Log4j2;

import java.util.List;
import java.util.Objects;

/**
 * Controls the AI's user interface and interaction with the game model.
 * This class manages the selection of AI models and displays the AI's status.
 */
@Log4j2
public class AIController implements GameUI {
    /**
     * HBox container for the AI model selection radio buttons.
     */
    public HBox modelSelectionHBox;
    /**
     * Label for the current game stage.
     */
    public Label stageLabel;
    /**
     * Label for the value of the current game stage.
     */
    public Label stageValueLabel;
    /**
     * Label for the AI's status.
     */
    public Label statusLabel;
    /**
     * Label for the value of the AI's status.
     */
    public Label statusValueLabel;
    public Label checkpointsValue;
    public Label aiNameLabel;
    public ImageView robotImage;
    List<RadioButton> radioButtons = null;
    List<IHeuristic> models = List.of(new Random(), new NonGreedyHeuristic(), new GreedyFuture(),new Future(), new GreedyHeuristic());
    private ClientGameModel clientGameModel;
    private ApplicationCoordinator applicationCoordinator;

    /**
     * Sets the client game model and initializes the AI controller's UI components.
     *
     * @param model The client game model.
     */
    @Override
    public void setClientGameModel(ClientGameModel model) {
        this.clientGameModel = model;
        AIClientMessageDispatcher aiDispatcher = getAiClientMessageDispatcher();
        ToggleGroup toggleGroup = new ToggleGroup();

        radioButtons = models.stream()
                .map(hmodel -> {
                    var radioButton = new RadioButton(hmodel.getClass().getSimpleName());
                    radioButton.setToggleGroup(toggleGroup);
                    radioButton.setUserData(hmodel.getClass().getSimpleName());
                    return radioButton;
                })
                .toList();

        toggleGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {

            AIClientMessageDispatcher iAiDispatcher = getAiClientMessageDispatcher();

            if (newToggle != null && newToggle != oldToggle) {
                models.stream().filter(im -> im.getClass().getSimpleName().equals(newToggle.getUserData()))
                        .findFirst()
                        .ifPresent(m -> {
                            iAiDispatcher.heuristic.set(m);
                            clientGameModel.messages.add(new ReceivedChatPayload(
                                    "AI Model set to: " + m.getClass().getSimpleName(),
                                    -1, true));
                        });
            }
        });

        this.modelSelectionHBox.getChildren().clear();
        this.modelSelectionHBox.getChildren().addAll(radioButtons);


        aiDispatcher.heuristic.onChange(unused -> this.updateHeuristicModel());
        aiDispatcher.heuristic.set(models.getLast());
        updateHeuristicModel();

        clientGameModel.activePhase.onChange(phase -> {
            Platform.runLater(() -> {
                stageLabel.setText("Phase");
                stageValueLabel.setText(String.valueOf(phase));
            });
        });

        clientGameModel.checkpointCount.onChange(checkpoints -> {
            Platform.runLater(() -> {
                checkpointsValue.setText(String.valueOf(checkpoints));
            });
        });

        clientGameModel.players.onChange(username -> {
            Platform.runLater(() -> {
                aiNameLabel.setText(clientGameModel.players.get(clientGameModel.playerID.get()));
            });
        });

        clientGameModel.robots.onChange(robots -> {
            try {
                if (clientGameModel.robots.get(clientGameModel.playerID.get()) != null) {
                    var robot = clientGameModel.robots.get(clientGameModel.playerID.get());

                    String robotImagePath = "/" + Util.ROBOT_IMAGE_PATHS[robot.getFigure().ordinal()];
                    robotImage.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream(robotImagePath))));
                }
            } catch (Exception e) {
                log.warn("Could not update robot image", e);
            }
        });

        if (applicationCoordinator.getClientMessageDispatcher() instanceof AIClientMessageDispatcher aid) {
            aid.busy.onChange(busy -> {
                Platform.runLater(() -> {
                    if (busy != null) {
                        statusLabel.setText("Status");
                        statusValueLabel.setText(busy);
                    } else {
                        statusLabel.setText("Status");
                        statusValueLabel.setText("Idle");
                    }
                });
            });
        }
    }

    /**
     * Retrieves the AI-specific message dispatcher from the application coordinator.
     *
     * @return The AIClientMessageDispatcher instance.
     */
    private AIClientMessageDispatcher getAiClientMessageDispatcher() {
        AIClientMessageDispatcher aiDispatcher = null;
        if (applicationCoordinator.getClientMessageDispatcher() instanceof AIClientMessageDispatcher dispatcher) {
            aiDispatcher = dispatcher;
        }
        assert aiDispatcher != null;
        return aiDispatcher;
    }

    /**
     * Sets the application coordinator for the AI controller.
     *
     * @param coordinator The application coordinator.
     * @param <T>         The type of the coordinator.
     *
     * @throws IllegalArgumentException if the coordinator is not an instance of ApplicationCoordinator.
     */
    @Override
    public <T extends CommonApplicationCoordinator> void setCoordinator(T coordinator) {
        if (coordinator instanceof ApplicationCoordinator appCoordinator) {
            this.applicationCoordinator = appCoordinator;
        } else {
            throw new IllegalArgumentException("Invalid coordinator type: " + coordinator.getClass().getName());
        }
    }

    /**
     * Gets the resource path for the AI's FXML view.
     *
     * @return The resource path.
     */
    @Override
    public String getResourcePath() {
        return "/de/lmu/roborally/view/AI.fxml";
    }

    /**
     * Updates the heuristic model based on the UI selection.
     * It sets the selected model in the AI dispatcher and updates the UI accordingly.
     */
    private void updateHeuristicModel() {
        IHeuristic heuristic_model;

        if (applicationCoordinator.getClientMessageDispatcher() instanceof AIClientMessageDispatcher aiDispatcher) {
            heuristic_model = aiDispatcher.heuristic.get();
        } else {
            heuristic_model = null;
        }

        Platform.runLater(() -> {
            if (heuristic_model != null) {
                // select the correct radio button
                for (var button : radioButtons) {
                    if (button.getUserData().equals(heuristic_model.getClass().getSimpleName())) {
                        button.setSelected(true);
                        break;
                    }
                }
            }
        });
    }
}
