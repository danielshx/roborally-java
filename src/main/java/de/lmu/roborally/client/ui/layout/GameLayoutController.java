package de.lmu.roborally.client.ui.layout;

import de.lmu.roborally.client.ApplicationCoordinator;
import de.lmu.roborally.client.ClientGameModel;
import de.lmu.roborally.client.RRClientMessageDispatcher;
import de.lmu.roborally.client.lib.UIFramework.CommonApplicationCoordinator;
import de.lmu.roborally.client.lib.UIFramework.CommonUI;
import de.lmu.roborally.client.ui.ChatController;
import de.lmu.roborally.client.ui.game.BoardController;
import de.lmu.roborally.client.ui.game.CardSelectionController;
import de.lmu.roborally.client.ui.game.DamageCardSelectionController;
import de.lmu.roborally.client.ui.game.PlayerBoardController;
import de.lmu.roborally.client.ui.game.RebootDirectionSelectionController;
import de.lmu.roborally.client.ui.game.StartPositionSelectionController;
import de.lmu.roborally.client.ui.types.GameLayout;
import de.lmu.roborally.client.ui.types.GameUI;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.List;

/**
 * Controller for the main layout view that manages the game board and chat components
 */
public class GameLayoutController extends GameLayout {
    private static final Logger logger = LogManager.getLogger(GameLayoutController.class);

    @FXML
    public AnchorPane programmingDeckContainer;
    public AnchorPane aiContainer;

    @FXML
    private BorderPane layoutRoot;

    @FXML
    private AnchorPane boardContainer;

    @FXML
    private AnchorPane chatContainer;

    @FXML
    private Label gameStatusLabel;

    private ApplicationCoordinator coordinator;
    private ClientGameModel clientGameModel;
    private PlayerBoardController playerBoardController;
    private CardSelectionController cardSelectionController;
    private StartPositionSelectionController startPositionSelectionController;
    private RebootDirectionSelectionController rebootDirectionSelectionController;
    private DamageCardSelectionController damageCardSelectionController;
    private Node playerBoardView;
    private Node cardSelectionView;
    private Node startPositionSelectionView;
    private Node rebootDirectionSelectionView;
    private Node damageCardSelectionView;

    /**
     * Initialize method called by FXMLLoader
     */
    @FXML
    public void initialize() {
        logger.info("Initializing GameLayoutController");
        // Set up the layout root and containers
    }

    /**
     * Sets the application coordinator reference
     *
     * @param coordinator the application coordinator
     */
    @Override
    public <T extends CommonApplicationCoordinator> void setCoordinator(T coordinator) {
        super.setCoordinator(coordinator);
        this.coordinator = (ApplicationCoordinator) coordinator;
        this.clientGameModel = this.coordinator.getClientGameModel();

        coordinator.getStage().setResizable(true);

        // Set up listeners for game status updates
        if (clientGameModel != null) {
            clientGameModel.board.onChange(board -> {
                updateGameStatus("Board updated! Game is active.");
            });

            // Listen for card selection state changes to switch UI
            clientGameModel.showCardSelection.onChange(showCardSelection -> {
                Platform.runLater(() -> switchProgrammingDeckView());
            });
            clientGameModel.showStartPositionSelection.onChange(showStartPositionSelection -> {
                Platform.runLater(() -> switchProgrammingDeckView());
            });
            clientGameModel.showRebootDirectionSelection.onChange(showRebootDirectionSelection -> {
                Platform.runLater(() -> switchProgrammingDeckView());
            });
            clientGameModel.showDamageCardSelection.onChange(showDamageCardSelection -> {
                Platform.runLater(() -> switchProgrammingDeckView());
            });
        }

        logger.info("Coordinator and ClientGameModel set in GameLayoutController");

        // Initialize both controllers
        initializeControllers();

        this.uiElements.forEach(uiElement -> {
            if (uiElement.ui() instanceof GameUI gameUI && uiElement.view() instanceof Node rootNode) {
                gameUI.setCoordinator(coordinator);

                if (gameUI instanceof BoardController boardController) {
                    updateBoardView(rootNode);
                    if (coordinator instanceof ApplicationCoordinator appCoord
                            && appCoord.getClientMessageDispatcher() instanceof RRClientMessageDispatcher rrDispatcher) {
                        rrDispatcher.setBoardController(boardController);
                        logger.info("BoardController has been set on RRClientMessageDispatcher.");
                    }
                } else if (gameUI instanceof ChatController) {
                    updateChatView(rootNode);
                } else if (gameUI instanceof PlayerBoardController) {
                    // Store the player board view but don't update immediately
                    playerBoardView = rootNode;
                    playerBoardController = (PlayerBoardController) gameUI;
                    updateProgrammingDeck(rootNode); // Show initially
                } else if (gameUI instanceof GameLayoutController) {
                    logger.info("GameLayoutController initialized with root node");
                }
            } else {
                logger.error("Invalid UI element type: " + uiElement.getClass().getName());
            }
        });
    }

    /**
     * Initializes both PlayerBoardController and CardSelectionController
     */
    private void initializeControllers() {
        try {
            // Load CardSelectionController
            FXMLLoader cardSelectionLoader = new FXMLLoader(getClass().getResource("/de/lmu/roborally/view/CardSelection.fxml"));
            cardSelectionView = cardSelectionLoader.load();
            cardSelectionController = cardSelectionLoader.getController();

            if (cardSelectionController != null && clientGameModel != null) {
                cardSelectionController.setClientGameModel(clientGameModel);
                cardSelectionController.setCoordinator(coordinator);
                logger.info("CardSelectionController initialized successfully");
            }

            // Load StartPositionSelectionController
            FXMLLoader startPositionLoader = new FXMLLoader(getClass().getResource("/de/lmu/roborally/view/StartPositionSelection.fxml"));
            startPositionSelectionView = startPositionLoader.load();
            startPositionSelectionController = startPositionLoader.getController();

            if (startPositionSelectionController != null && clientGameModel != null) {
                startPositionSelectionController.setClientGameModel(clientGameModel);
                startPositionSelectionController.setCoordinator(coordinator);
                logger.info("StartPositionSelectionController initialized successfully");
            }

            // Load RebootDirectionSelectionController
            FXMLLoader rebootDirectionLoader = new FXMLLoader(getClass().getResource("/de/lmu/roborally/view/RebootDirectionSelection.fxml"));
            rebootDirectionSelectionView = rebootDirectionLoader.load();
            rebootDirectionSelectionController = rebootDirectionLoader.getController();

            if (rebootDirectionSelectionController != null && clientGameModel != null) {
                rebootDirectionSelectionController.setClientGameModel(clientGameModel);
                rebootDirectionSelectionController.setCoordinator(coordinator);
                logger.info("RebootDirectionSelectionController initialized successfully");
            }

            // Load DamageCardSelectionController
            FXMLLoader damageCardSelectionLoader = new FXMLLoader(getClass().getResource("/de/lmu/roborally/view/DamageCardSelection.fxml"));
            damageCardSelectionView = damageCardSelectionLoader.load();
            damageCardSelectionController = damageCardSelectionLoader.getController();

            if (damageCardSelectionController != null && clientGameModel != null) {
                damageCardSelectionController.setClientGameModel(clientGameModel);
                damageCardSelectionController.setCoordinator(coordinator);
                logger.info("DamageCardSelectionController initialized successfully");
            }
        } catch (IOException e) {
            logger.error("Failed to load a controller", e);
        }
    }

    /**
     * Switches between PlayerBoardController and CardSelectionController based on card selection state
     */
    private void switchProgrammingDeckView() {
        if (programmingDeckContainer == null) {
            logger.warn("Programming deck container is null");
            return;
        }

        if (clientGameModel.showDamageCardSelection.get() && damageCardSelectionView != null) {
            damageCardSelectionController.setupDamageCardSelection();
            updateProgrammingDeck(damageCardSelectionView);
            updateGameStatus("Damage - Select damage card(s)!");
            logger.info("Switched to DamageCardSelectionController");
        } else if (clientGameModel.showRebootDirectionSelection.get() && rebootDirectionSelectionView != null) {
            rebootDirectionSelectionController.resetForNewRound();
            updateProgrammingDeck(rebootDirectionSelectionView);
            updateGameStatus("Reboot - Select your direction!");
            logger.info("Switched to RebootDirectionSelectionController");
        } else if (clientGameModel.showStartPositionSelection.get() && startPositionSelectionView != null) {
            startPositionSelectionController.resetForNewRound();
            updateProgrammingDeck(startPositionSelectionView);
            updateGameStatus("Setup Phase - Select your starting position!");
            logger.info("Switched to StartPositionSelectionController");
        } else if (clientGameModel.showCardSelection.get() && cardSelectionView != null) {
            // Switch to card selection view
            cardSelectionController.resetForNewRound();
            updateProgrammingDeck(cardSelectionView);
            updateGameStatus("Programming Phase - Select your cards!");
            logger.info("Switched to CardSelectionController");
        } else if (playerBoardView != null) {
            // Switch back to player board view
            updateProgrammingDeck(playerBoardView);
            updateGameStatus("Game Phase - Viewing player board");
            logger.info("Switched to PlayerBoardController");
        }
    }

    /**
     * Updates the chat area with a new view
     *
     * @param chatView the chat view to display
     */
    public void updateChatView(Node chatView) {
        if (chatContainer != null && chatView != null) {
            chatContainer.getChildren().clear();
            chatContainer.getChildren().add(chatView);
            AnchorPane.setTopAnchor(chatView, 0.0);
            AnchorPane.setBottomAnchor(chatView, 0.0);
            AnchorPane.setLeftAnchor(chatView, 0.0);
            AnchorPane.setRightAnchor(chatView, 0.0);
            logger.info("Chat view updated");
        } else {
            logger.warn("Cannot update chat view: container or view is null");
        }
    }

    /**
     * Updates the board area with a new view
     *
     * @param boardView the board view to display
     */
    public void updateBoardView(Node boardView) {
        if (boardContainer != null && boardView != null) {
            boardContainer.getChildren().clear();
            boardContainer.getChildren().add(boardView);
            AnchorPane.setTopAnchor(boardView, 0.0);
            AnchorPane.setBottomAnchor(boardView, 0.0);
            AnchorPane.setLeftAnchor(boardView, 0.0);
            AnchorPane.setRightAnchor(boardView, 0.0);
            logger.info("Board view updated");
        } else {
            logger.warn("Cannot update board view: container or view is null");
        }
    }

    /**
     * Updates the game status label
     *
     * @param status the status message to display
     */
    public void updateGameStatus(String status) {
        if (gameStatusLabel != null) {
            gameStatusLabel.setText(status);
            logger.debug("Game status updated: {}", status);
        } else {
            logger.warn("Cannot update game status: status label is null");
        }
    }

    public void updateProgrammingDeck(Node programmingDeckView) {
        if (programmingDeckContainer != null && programmingDeckView != null) {
            programmingDeckContainer.getChildren().clear();
            programmingDeckContainer.getChildren().add(programmingDeckView);
            AnchorPane.setTopAnchor(programmingDeckView, 0.0);
            AnchorPane.setBottomAnchor(programmingDeckView, 0.0);
            AnchorPane.setLeftAnchor(programmingDeckView, 0.0);
            AnchorPane.setRightAnchor(programmingDeckView, 0.0);
            logger.info("Programming deck view updated");
        } else {
            logger.warn("Cannot update programming deck view: container or view is null");
        }
    }

    @Override
    public String getResourcePath() {
        return "/de/lmu/roborally/view/Layout.fxml";
    }

    @Override
    public List<Class<? extends CommonUI>> getUiElements() {
        return List.of(
                BoardController.class,
                ChatController.class,
                PlayerBoardController.class
        );
    }
}
