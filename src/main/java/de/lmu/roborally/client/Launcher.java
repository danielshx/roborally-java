package de.lmu.roborally.client;

import java.util.UUID;

/**
 * Launcher is the main entry point for the RoboRally client application.
 * It initializes the application by calling the main method of RoboRallyClient.
 * Note: This is needed for the JavaFX application to start correctly
 */
public class Launcher {
    // For logging purposes; resulting log file can be found under logs/
    static {
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        String clientID = "client-" + uuid;
        System.setProperty("logFilename", clientID);
    }
    /**
     * The main method that serves as the entry point for the application.
     * It calls the main method of RoboRallyClient to start the application.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        RoboRallyClient.main(args);
    }
}
