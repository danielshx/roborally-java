package de.lmu.roborally.client;

import de.lmu.roborally.ai.AIClientMessageDispatcher;
import de.lmu.roborally.client.lib.GameStage;
import de.lmu.roborally.client.lib.UIFramework.CommonApplicationCoordinator;
import de.lmu.roborally.client.ui.Lobby;
import de.lmu.roborally.client.ui.RobotSelection;
import de.lmu.roborally.client.ui.Util;
import de.lmu.roborally.client.ui.WelcomePage;
import de.lmu.roborally.client.ui.game.EndController;
import de.lmu.roborally.client.ui.layout.AILayoutController;
import de.lmu.roborally.client.ui.layout.GameLayoutController;
import de.lmu.roborally.client.ui.types.GameUI;
import de.lmu.roborally.network.client.ClientMessageDispatcher;
import de.lmu.roborally.network.client.ClientNetworkService;
import javafx.application.Platform;
import javafx.stage.Stage;
import lombok.Getter;
import lombok.Setter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * ApplicationCoordinator is responsible for managing the navigation between different screens
 * and maintaining the ClientGameModel across the application.
 */
public class ApplicationCoordinator extends CommonApplicationCoordinator {
    public static final Logger logger = LogManager.getLogger(ApplicationCoordinator.class);

    /**
     * The network service used to communicate with the server.
     */
    @Getter
    private final ClientNetworkService clientNetworkService = new ClientNetworkService();

    /**
     * The game model that holds the state of the game and is shared across the application.
     */
    @Getter
    private ClientGameModel clientGameModel = new ClientGameModel(clientNetworkService);

    /**
     * The message dispatcher that handles incoming messages from the server.
     * </p>
     * This is set to an instance of {@link RRClientMessageDispatcher} by default, but can be replaced
     * with an {@link AIClientMessageDispatcher} if the AI stage is set.
     */
    @Setter
    @Getter
    private ClientMessageDispatcher clientMessageDispatcher = new RRClientMessageDispatcher(clientNetworkService, clientGameModel);

    private boolean dispatcherReset = false;

    /**
     * Shuts down the application.
     */
    public void exit() {
        clientNetworkService.disconnect();
        Platform.exit();
        System.exit(0);
    }

    /**
     * Creates a new ApplicationCoordinator
     *
     * @param primaryStage the main stage of the application
     */
    public ApplicationCoordinator(Stage primaryStage) {
        stage = primaryStage;

        // Configure the primary stage
        stage.setTitle("RoboRally");
        stage.setMinWidth(800);
        stage.setMinHeight(600);
        stage.setOnCloseRequest(e -> exit());

        clientNetworkService.setMessageDispatcher(clientMessageDispatcher);

        if (!clientNetworkService.connect()) {
            logger.error("Could not connect to RoboRally default server.");
            Util.ServerEndpoint endpoint = Util.showConnectDialog();

            while (endpoint == null || !clientNetworkService.connect(endpoint.ip(), endpoint.port())) {
                if (endpoint != null) {
                    logger.error("Could not connect to RoboRally server at {}:{}. Please try again.", endpoint.ip(), endpoint.port());
                }
                endpoint = Util.showConnectDialog();
            }

            logger.info("Connected to RoboRally server at {}:{}", endpoint.ip(), endpoint.port());
        }


        // Routes

        clientGameModel.viewStage.onChange(st -> {
            onViewStageChange(st);
        });

        // Setup complete
        clientGameModel.viewStage.set(GameStage.Login);
    }

    private void onViewStageChange(GameStage st) {
        logger.info("Stage changed to {}", st);
        Platform.runLater(() -> {
            if (st == GameStage.AI || clientGameModel.isAI.get()) {
                if (dispatcherReset) {
                    return;
                }
                logger.info("Switching to AI stage, resetting dispatcher");
                dispatcherReset = true;
                var username = clientGameModel.username.get();
                clientGameModel.removeAllExternalHandlers();
                clientMessageDispatcher = new AIClientMessageDispatcher(clientNetworkService, clientGameModel);
                clientNetworkService.setMessageDispatcher(clientMessageDispatcher);
                clientGameModel.username.set(username);
                // If the AI stage is set, there is no need to show any UI
                clientGameModel.isAI.set(true);

                showUI(AILayoutController.class);
                return;
            }
            switch (st) {
                case Connect -> { /* Do nothing, as the connection is handled before the stage change */ }
                case Login -> showUI(WelcomePage.class);
                case Select -> showUI(RobotSelection.class);
                case Lobby -> showUI(Lobby.class);
                case Game -> showUI(GameLayoutController.class);
                case End -> showUI(EndController.class);
            }
        });
    }

    /**
     * Shows a UI of type T, which extends GameUI.
     * <p>
     * This has to be called from a JavaFX Application Thread
     * If called externally use
     * <code>
     * Platform.runLater()
     * </code>
     *
     * @param commonUIClass the class of the UI to show
     * @param <T>           the type of the UI, which must extend GameUI
     *
     * @return an instance of the UI controller
     */
    public <T extends GameUI> T showUI(Class<T> commonUIClass) {
        T controller = super.showCommonUI(commonUIClass);
        controller.setClientGameModel(clientGameModel);
        return controller;
    }

    /**
     * Initializes the application and shows the welcome page
     */
    public void initialize() {
        showUI(WelcomePage.class);
    }

    /**
     * Returns the primary stage of the application.
     */
    public Stage getStage() {
        return stage;
    }
}
