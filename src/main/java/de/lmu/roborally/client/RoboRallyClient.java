package de.lmu.roborally.client;

import javafx.application.Application;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * JavaFX application for the RoboRally client.
 */
public class RoboRallyClient extends Application {
    private static final Logger logger = LogManager.getLogger(RoboRallyClient.class);

    /**
     * Hauptmethode, die den JavaFX-Client startet.
     *
     * Note: Muss von Launcher aufgerufen werden, um die JavaFX-Anwendung zu starten, andernfalls JavaFX ressourcen fehlen.
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Startet die Chat-GUI
     */
    @Override
    public void start(Stage primaryStage) {
        try {
            ApplicationCoordinator coordinator = new ApplicationCoordinator(primaryStage);

            coordinator.initialize();

            logger.info("RoboRally client started successfully");
        } catch (Exception e) {
            logger.error("Failed to start RoboRally client", e);
        }
    }
}