package de.lmu.roborally.server;

import de.lmu.roborally.network.server.Server;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;

/**
 * Main class for the RoboRally server application.
 * This class initializes the server, sets up a shutdown hook,
 */
public class RoboRallyServer {
    // For logging purposes; resulting log file can be found under logs/
    static {
        System.setProperty("logFilename", "server");
    }
    private static final Logger logger = LogManager.getLogger(RoboRallyServer.class);

    /**
     * Main method to start the RoboRally server.
     *
     * @param args Command line arguments, where the first argument can specify the port number.
     */
    public static void main(String[] args) {
        try {
            Server server;
            int minPlayer = 0;
            int port = 0;
            if (args.length > 0) {
                try {
                    minPlayer = Integer.parseInt(args[0]);
                    // Player amount must be between 2 (inclusive) and 6 (inclusive)
                    if (minPlayer < 2 || minPlayer > 6) {
                        throw new IllegalArgumentException();
                    }
                } catch (NumberFormatException e) {
                    logger.fatal("Invalid first argument: Specified minimum player amount must be a number.");
                    System.exit(1);
                } catch (IllegalArgumentException e) {
                    logger.fatal("Invalid first argument: Specified minimum player amount must be an integer between 2 (inclusive) and 6 (inclusive).");
                    System.exit(1);
                }

                if (args.length == 1) {
                    // Single argument is interpreted as minimum player amount; port is set to default
                    server = new Server(minPlayer);
                } else {
                    // If there is more than one argument, the second one will be used to set the port
                    try {
                        port = Integer.parseInt(args[1]);
                        // Port must be integer between 0 (inclusive) and 65535 (inclusive)
                        if (port < 0 || port > 65535) {
                            throw new IllegalArgumentException();
                        }
                    } catch (NumberFormatException e) {
                        logger.fatal("Invalid second argument: Specified port must be an integer.");
                        System.exit(1);
                    } catch (IllegalArgumentException e) {
                        logger.fatal("Invalid second argument: Specified port must be an integer between 0 (inclusive) and 65535 (inclusive).");
                        System.exit(1);
                    }
                    server = new Server(minPlayer, port);
                }
            } else {
                // Starts the server with default minimum player amount and port
                server = new Server();
            }

            logger.debug("Registering shutdown hook...");

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                logger.info("Shutdown hook triggered.");
                server.shutdown();
            }, "ShutdownHookThread"));

            server.start();
        } catch (Exception e) {
            // For fatal startup errors
            logger.fatal("Server failed to start due to a fatal error", e);
            System.exit(1);
        } finally {
            logger.info("Shutting down log4j2.");
            LogManager.shutdown();
        }
    }
}
