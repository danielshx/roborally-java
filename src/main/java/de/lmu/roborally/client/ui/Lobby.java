package de.lmu.roborally.client.ui;

import de.lmu.roborally.client.ApplicationCoordinator;
import de.lmu.roborally.client.ClientGameModel;
import de.lmu.roborally.client.lib.GameStage;
import de.lmu.roborally.client.lib.UIFramework.CommonApplicationCoordinator;
import de.lmu.roborally.client.lib.UIFramework.CommonUI;
import de.lmu.roborally.client.ui.types.GameLayout;
import de.lmu.roborally.network.message.MapType;
import de.lmu.roborally.client.lib.SoundManager;
import de.lmu.roborally.network.message.payload.lobby.MapSelectedPayload;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Controller for the lobby screen where players can select maps
 */
public class Lobby extends GameLayout {
    private static final Logger logger = LogManager.getLogger(Lobby.class);
    private final SoundManager soundManager = SoundManager.getInstance();
    public AnchorPane chatAnchorPane;
    public ListView<String> usersList;
    public Button readyButton;

    @FXML
    private Label welcomeLabel;

    @FXML
    private Button selectMapButton;

    @FXML
    private Button backButton;

    @FXML
    private Button DizzyHighwayButton;

    @FXML
    private Button DeathTrapButton;

    @FXML
    private Button ExtraCrispyButton;

    @FXML
    private Button LostBearingsButton;

    @FXML
    private Button TwisterButton;


    private ApplicationCoordinator coordinator;
    private ClientGameModel clientGameModel;
    private List<Button> mapButtons;
    private Button selectedMapButton;
    private Map<MapType, Button> mapButtonMap;


    /**
     * Initialize method called by FXMLLoader
     */
    @FXML
    public void initialize() {
        logger.info("Initializing Lobby controller");

        // Start lobby background music
        soundManager.playSound(SoundManager.SoundType.LOBBY_MUSIC);
        logger.info("Started lobby background music");


        // Configure buttons
        selectMapButton.setOnAction(event -> {
        });
        backButton.setOnAction(event -> disconnectAndExitApplication());
        readyButton.setOnAction(event -> {
            clientGameModel.sendReadyStatus(!clientGameModel.isReady.get(clientGameModel.playerID.get()));
        });

        mapButtons = List.of(
                DizzyHighwayButton,
                DeathTrapButton,
                ExtraCrispyButton,
                LostBearingsButton,
                TwisterButton
        );

        mapButtonMap = Map.of(
                MapType.DIZZY_HIGHWAY, DizzyHighwayButton,
                MapType.DEATH_TRAP, DeathTrapButton,
                MapType.EXTRA_CRISPY, ExtraCrispyButton,
                MapType.LOST_BEARINGS, LostBearingsButton,
                MapType.TWISTER, TwisterButton
        );

        for (Button button : mapButtons) {
            button.setOnAction(e -> handleMapSelection(button));
        }

        selectMapButton.setOnAction(e -> sendSelectedMap());
        selectMapButton.setDisable(true);


    }

    /**
     * Set the application coordinator
     *
     * @param coordinator the application coordinator
     */
    public <T extends CommonApplicationCoordinator> void setCoordinator(T coordinator) {
        if (coordinator instanceof ApplicationCoordinator appCoordinator) {
            this.coordinator = appCoordinator;
            logger.info("Set coordinator: {}", coordinator.getClass().getSimpleName());
        } else {
            logger.error("Invalid coordinator type: " + coordinator.getClass().getName());
        }
        super.setCoordinator(coordinator);

        coordinator.getStage().setResizable(false);
    }


    @Override
    public void setClientGameModel(ClientGameModel model) {
        super.setClientGameModel(model);
        this.clientGameModel = model;

        // Update welcome label with username if available
        if (model.username.get() != null) {
            welcomeLabel.setText("Welcome, " + model.username.get());
            logger.debug("Updated welcome label for user: {}", model.username.get());
        }
        // Embed chat UI
        if (chatAnchorPane != null) {
            uiElements.forEach(uiElement -> {
                if (uiElement.ui() instanceof ChatController) {
                    Node chatRoot = uiElement.view();
                    if (chatRoot != null) {
                        chatAnchorPane.getChildren().clear(); // Clear previous chat UI if any
                        chatAnchorPane.getChildren().add(chatRoot);
                        logger.info("Embedded chat UI into anchor pane");
                    } else {
                        logger.error("Chat root node is null, cannot embed chat UI");
                    }
                } else {
                    logger.warn("UI element is not a ChatController: " + uiElement.getClass().getName());
                }
            });
        } else {
            logger.warn("Chat anchor pane is null, cannot embed chat UI");
        }
        // Load available maps
        loadAvailableMaps();

        clientGameModel.availableMaps.onChange(a -> {
            loadAvailableMaps();
        });

        clientGameModel.players.onChange(m -> {
            updateUsers(model);
        });

        clientGameModel.isReady.onChange(a -> {
            updateUsers(model);
        });

        updateUsers(model);

        clientGameModel.isReady.onChange(a -> {
            Platform.runLater(() -> {
                Boolean ready = clientGameModel.isReady.get(clientGameModel.playerID.get());
                readyButton.setText((ready != null && ready) ? "Not Ready" : "Ready");

                // glow effect
                if (ready != null && ready) {
                    readyButton.getStyleClass().remove("glow");
                } else {
                    if (!readyButton.getStyleClass().contains("glow")) {
                        readyButton.getStyleClass().add("glow");
                    }
                }

            });

        });

        clientGameModel.availableMaps.onChange(a -> setSelectMapButtonEnable());

        Boolean ready = clientGameModel.isReady.get(clientGameModel.playerID.get());
        if (ready == null || !ready) {
            if (!readyButton.getStyleClass().contains("glow")) {
                readyButton.getStyleClass().add("glow");
            }
        }
    }

    private void updateUsers(ClientGameModel model) {
        Platform.runLater(() -> {
            usersList.getItems().clear();

            model.players.forEach((id, name) -> {
                Boolean ready = model.isReady.get(id);
                String status = (ready != null && ready) ? " (Ready)" : " (Not Ready)";
                usersList.getItems().add(name + status);
            });

            logger.info("Updated user list with {} players", model.players.size());
        });
    }

    private void handleMapSelection(Button clickedButton) {
        if (clickedButton == selectedMapButton) {
            clickedButton.getStyleClass().remove("selected");
            selectedMapButton = null;
            setSelectMapButtonEnable();
            return;
        }

        if (selectedMapButton != null) {
            selectedMapButton.getStyleClass().remove("selected");
        }

        selectedMapButton = clickedButton;
        selectedMapButton.getStyleClass().add("selected");

        setSelectMapButtonEnable();
    }

    private void sendSelectedMap() {
        if (selectedMapButton == null) return;
        String mapId = selectedMapButton.getId().replace("Button", "");
        mapId = mapId.replaceAll("([a-z])([A-Z])", "$1_$2").toUpperCase();
        try {
            MapType selectedMap = MapType.valueOf(mapId);
            clientGameModel.sendSelectMapMessage(new MapSelectedPayload(selectedMap));
            logger.info("Sent map selection: {}", selectedMap);

            if (!selectMapButton.getStyleClass().contains("used")) {
                selectMapButton.getStyleClass().add("used");
            }

        } catch (IllegalArgumentException e) {
            logger.error("Invalid map ID: " + mapId, e);
        }
    }

    private void setSelectMapButtonEnable() {
        boolean enable = selectedMapButton != null;
        selectMapButton.setDisable(!enable);

        if (enable && !selectMapButton.getStyleClass().contains("used")) {
            if (!selectMapButton.getStyleClass().contains("select-button")) {
                selectMapButton.getStyleClass().add("select-button");
            }
        }

    }


    @Override
    public String getResourcePath() {
        return "/de/lmu/roborally/view/Lobby.fxml";
    }

    /**
     * Load available maps from resources
     */
    private void loadAvailableMaps() {
        mapButtonMap.values().forEach(button -> button.setDisable(true));

        for (String file : clientGameModel.availableMaps) {
            String mapName = file.replace(".json", "").toUpperCase().replace(" ", "_");
            try {
                MapType type = MapType.valueOf(mapName);
                Button b = mapButtonMap.get(type);
                if (b != null) {
                    b.setDisable(false); // Only enable what is available
                }
            } catch (IllegalArgumentException e) {
                logger.warn("Unknown map type: " + mapName);
            }
        }

        logger.info("Updated map button states based on availableMaps");
    }


    /**
     * Fully disconnects the player from the server.
     */
    private void disconnectAndExitApplication() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Exit Game");
        alert.setHeaderText("Are you sure you want to exit?");
        alert.setContentText("Click OK to close the game.");

        ButtonType okButton = new ButtonType("OK", ButtonBar.ButtonData.YES);
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(okButton, cancelButton);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == okButton) {
            logger.info("User confirmed exit from lobby");

            // Stop lobby music
            soundManager.stopSound(SoundManager.SoundType.LOBBY_MUSIC);

            // Optional: cleanup network
            clientGameModel.clientNetworkService.disconnect();

            // Optional: cleanup game state
            clientGameModel.resetGame();

            // Exit application
            Platform.exit(); // oder System.exit(0);
            System.exit(0);
        } else {
            logger.info("User canceled exit from lobby");
        }
    }



    @Override
    public List<Class<? extends CommonUI>> getUiElements() {
        return List.of(ChatController.class);
    }
}
