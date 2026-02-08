package de.lmu.roborally.client;

import de.lmu.roborally.client.lib.GameStage;
import de.lmu.roborally.client.ui.Util;
import de.lmu.roborally.client.ui.game.BoardController;
import de.lmu.roborally.common.types.Direction;
import de.lmu.roborally.common.types.Position;
import de.lmu.roborally.common.utils.Cartesian;
import de.lmu.roborally.common.utils.Sleep;
import de.lmu.roborally.game.Robot;
import de.lmu.roborally.game.board.Layers.Energy;
import de.lmu.roborally.game.board.parser.MapParser;
import de.lmu.roborally.game.utils.Robots;
import de.lmu.roborally.network.client.ClientMessageDispatcher;
import de.lmu.roborally.network.client.ClientNetworkService;
import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.MessageType;
import de.lmu.roborally.network.message.payload.card.CardPlayedPayload;
import de.lmu.roborally.network.message.payload.chat.ReceivedChatPayload;
import de.lmu.roborally.network.message.payload.connection.WelcomePayload;
import de.lmu.roborally.network.message.payload.lobby.*;
import de.lmu.roborally.network.message.payload.move.ActivePhasePayload;
import de.lmu.roborally.network.message.payload.move.CurrentPlayerPayload;
import de.lmu.roborally.network.message.payload.move.phase.activation.CurrentCardsPayload;
import de.lmu.roborally.network.message.payload.move.phase.activation.ReplaceCardPayload;
import de.lmu.roborally.network.message.payload.move.phase.programming.*;
import de.lmu.roborally.network.message.payload.move.phase.setup.StartingPointTakenPayload;
import de.lmu.roborally.network.message.payload.other.*;
import de.lmu.roborally.network.message.payload.special.ConnectionUpdatePayload;
import de.lmu.roborally.network.message.payload.special.ErrorPayload;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.util.Duration;
import lombok.Getter;
import lombok.Setter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Dispatches messages received from the server to the appropriate handlers in the client.
 * This class is responsible for updating the client's game model based on server messages
 * and handling UI interactions.
 */
public class RRClientMessageDispatcher extends ClientMessageDispatcher {
    private static final Logger logger = LogManager.getLogger(RRClientMessageDispatcher.class);
    protected volatile ClientGameModel clientGameModel;
    private Timeline countdownTimeline;
    @Setter
    @Getter
    private BoardController boardController;


    /**
     * Constructs a new RRClientMessageDispatcher.
     *
     * @param networkService  The network service for communicating with the server.
     * @param clientGameModel The client's game model.
     */
    public RRClientMessageDispatcher(ClientNetworkService networkService, ClientGameModel clientGameModel) {
        super(networkService);
        this.clientGameModel = clientGameModel;
    }

    /**
     * Registers handlers for all message types from the server.
     * Each handler processes a specific message payload and updates the client's game model accordingly.
     */
    @Override
    public void registerHandlers() {
        super.registerHandlers();

        registerHandler(MessageType.WELCOME, WelcomePayload.class, payload -> {
            // Set the player ID in the client game model
            clientGameModel.playerID.set(payload.getClientID());
        });

        registerHandler(MessageType.PLAYER_ADDED, PlayerAddedPayload.class, payload -> {
            clientGameModel.messages.add(new ReceivedChatPayload(payload.getName() + " joined the game", -1, true));
            clientGameModel.robots.put(payload.getClientID(), new Robot(Direction.EAST, new Position(0, 0), Robots.values()[payload.getFigure()]));
            clientGameModel.players.put(payload.getClientID(), payload.getName());
            clientGameModel.isReady.put(payload.getClientID(), false);

            // if player added its own id, goto lobby
            if (payload.getClientID() == clientGameModel.playerID.get()) {
                clientGameModel.viewStage.set(GameStage.Lobby);
            }
        });

        registerHandler(MessageType.CONNECTION_UPDATE, ConnectionUpdatePayload.class, payload -> {
            if (payload.getClientID() == clientGameModel.playerID.get()) {
                clientGameModel.isConnected.set(payload.isConnected());

                if (!payload.isConnected()) {
                    clientGameModel.viewStage.set(GameStage.Connect);
                    clientGameModel.messages.add(new ReceivedChatPayload(
                            "You have been disconnected from the server. Please reconnect.", -1, true));
                    clientGameModel.resetGame();
                } else {
                    clientGameModel.messages.add(new ReceivedChatPayload(
                            "You have reconnected to the server.", -1, true));
                }
                return;
            }
            if (!payload.isConnected() && payload.getAction().equals("Remove")) {
                clientGameModel.messages.add(new ReceivedChatPayload(
                        clientGameModel.players.get(payload.getClientID()) + " has left the game", -1, true));
                clientGameModel.removePlayer(payload.getClientID());
            } else if (payload.isConnected() && payload.getAction().equals("Add")) {
                clientGameModel.messages.add(new ReceivedChatPayload(
                        clientGameModel.players.get(payload.getClientID()) + " has reconnected", -1, true));
            }
        });

        registerHandler(MessageType.PLAYER_STATUS, PlayerStatusPayload.class, payload -> {
            // Remove displayed maps if player is no longer ready
            if (clientGameModel.playerID.get() == payload.getClientID() && !payload.isReady()) {
                clientGameModel.availableMaps.clear();
            }

            clientGameModel.isReady.put(payload.getClientID(), payload.isReady());
        });

        registerHandler(MessageType.SELECT_MAP, SelectMapPayload.class, payload -> {
            // Clear the available maps and add the new ones
            clientGameModel.availableMaps.clear();
            payload.getAvailableMaps().forEach(map -> {
                if (!clientGameModel.availableMaps.contains(map)) {
                    clientGameModel.availableMaps.add(map);
                }
            });
        });

        registerHandler(MessageType.MAP_SELECTED, MapSelectedPayload.class, payload -> {
            // Change MapType constant to correct String representation, e.g. DIZZY_HIGHWAY to "Dizzy Highway"
            String mapName = Arrays.stream(payload.getMap().toString().toLowerCase().split("_")).
                    map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1)).
                    collect(Collectors.joining(" "));
            clientGameModel.messages.add(new ReceivedChatPayload(mapName + " has been selected.", -1, true));
        });

        registerHandler(MessageType.GAME_STARTED, GameStartedPayload.class, payload -> {
            clientGameModel.board.set(MapParser.createBoardFromPayload(payload));
            clientGameModel.energyCubes.set(payload.getEnergy());

            clientGameModel.viewStage.set(GameStage.Game);
        });

        registerHandler(MessageType.RECEIVED_CHAT, ReceivedChatPayload.class, e -> clientGameModel.messages.add(e));

        registerHandler(MessageType.ERROR, ErrorPayload.class, e -> clientGameModel.messages.add(e));

        registerHandler(MessageType.CARD_PLAYED, CardPlayedPayload.class, payload -> {
            clientGameModel.messages.add(new ReceivedChatPayload(
                    clientGameModel.players.get(payload.getClientID()) + " played a " + payload.getCard().name()
                    , -1, true));
            clientGameModel.activeRegisters.remove(payload.getClientID());
            if (payload.getClientID() == clientGameModel.playerID.get()) {
                clientGameModel.currentPlayer.set(null);
            }
        });

        registerHandler(MessageType.CURRENT_PLAYER, CurrentPlayerPayload.class, payload -> {
            clientGameModel.currentPlayer.set(payload.getClientID(), true);
            logger.debug("Current player is now: {}", clientGameModel.players.get(payload.getClientID()));
            clientGameModel.messages.add(new ReceivedChatPayload(
                    clientGameModel.players.get(payload.getClientID()) + " is currently playing", -1, true));
        });

        registerHandler(MessageType.ACTIVE_PHASE, ActivePhasePayload.class, payload -> {
            clientGameModel.activePhase.set(payload.getPhase(), true);
            clientGameModel.playedCards.clear();

            clientGameModel.messages.add(new ReceivedChatPayload(
                    "Phase " + payload.getPhase() + " is active", -1, true));
        });

        registerHandler(MessageType.STARTING_POINT_TAKEN, StartingPointTakenPayload.class, payload -> {
            Robot robot = clientGameModel.robots.get(payload.getClientID());

            clientGameModel.startingPositions.put(payload.getClientID(), new Position(payload.getX(), payload.getY()));

            if (robot != null) {
                robot.setPosition(new Position(payload.getX(), payload.getY()));
                robot.setDirection(Direction.fromOrientation(payload.getDirection()));

                if (clientGameModel.board.get() != null) {
                    clientGameModel.board.get().getGrid()[payload.getX()][payload.getY()].setRobot(robot);
                }

                clientGameModel.board.trigger();
            }

            if (payload.getClientID() == clientGameModel.playerID.get()) {
                clientGameModel.showStartPositionSelection.set(false);
                clientGameModel.messages.add(new ReceivedChatPayload(
                        "Your starting point set to (" + payload.getX() + ", " + payload.getY() + ") direction " + payload.getDirection(), -1, true));
            } else {
                clientGameModel.messages.add(new ReceivedChatPayload(
                        "Player " + payload.getClientID() + " chose starting point at " + payload.getX() + " " + payload.getY() + " " + payload.getDirection(), -1, true));
            }
        });

        registerHandler(MessageType.YOUR_CARDS, YourCardsPayload.class, payload -> {
            clientGameModel.hand.set(payload.getCardsInHand());
            clientGameModel.hand.trigger();
            clientGameModel.messages.add(new ReceivedChatPayload(
                    "Received " + payload.getCardsInHand().size() + " cards", clientGameModel.playerID.get(), true));
        });

        registerHandler(MessageType.NOT_YOUR_CARDS, NotYourCardsPayload.class, payload -> {
            clientGameModel.otherHandSizes.put(payload.getClientID(), payload.getCardsInHand());
            clientGameModel.hand.trigger();
            clientGameModel.messages.add(new ReceivedChatPayload(
                    "Player " + payload.getClientID() + " has " + payload.getCardsInHand() + " cards left", -1, true));
        });

        registerHandler(MessageType.SHUFFLE_CODING, ShuffleCodingPayload.class, a -> {
            // Inform the player that the deck has been shuffled
            if (a.getClientID() == clientGameModel.playerID.get()) {
                clientGameModel.hand.clear();
                clientGameModel.messages.add(new ReceivedChatPayload(
                        "Your programming deck has been shuffled", -1, true));
            } else {
                clientGameModel.messages.add(new ReceivedChatPayload(
                        "Programming deck of player " + a.getClientID() + " has been shuffled", -1, true));
            }
        });

        registerHandler(MessageType.CARD_SELECTED, CardSelectedPayload.class, payload -> {
            // Cards all players selected, but with unknown type so only known if selected or not

            clientGameModel.messages.add(new ReceivedChatPayload(
                    "Player " + clientGameModel.players.get(payload.getClientID()) + " selected a card for register " + payload.getRegister() + (payload.isFilled() ? " (filled)" : " (not filled)"), -1, true));
        });

        registerHandler(MessageType.SELECTION_FINISHED, SelectionFinishedPayload.class, payload -> {
            if (payload.getClientID() == clientGameModel.playerID.get()) {
                handleEndCardSelection();
                clientGameModel.discardStack.addAll(clientGameModel.hand.get());
                clientGameModel.hand.clear();
            }
            clientGameModel.messages.add(new ReceivedChatPayload(
                    "Player " + payload.getClientID() + " finished card selection", -1, true));
        });

        registerHandler(MessageType.TIMER_STARTED, TimerStartedPayload.class, b -> {
            // Update the UI to show that the timer has started
            clientGameModel.messages.add(new ReceivedChatPayload(
                    "Timer started: 30 seconds left", -1, true));

            if (countdownTimeline != null) {
                countdownTimeline.stop();
            }
            clientGameModel.countdown.set(30);
            countdownTimeline = new Timeline(new KeyFrame(Duration.seconds(1), c -> {
                int current = clientGameModel.countdown.get();
                if (current > 0) {
                    clientGameModel.countdown.set(current - 1);
                }
            }));
            countdownTimeline.setCycleCount(30);
            countdownTimeline.play();
        });

        registerHandler(MessageType.TIMER_ENDED, TimerEndedPayload.class, d -> {
            clientGameModel.messages.add(new ReceivedChatPayload(
                    "Timer ended", -1, true));
            if (countdownTimeline != null) {
                countdownTimeline.stop();
            }
            clientGameModel.countdown.set(0);
            handleEndCardSelection();
        });

        registerHandler(MessageType.CARDS_YOU_GOT_NOW, CardsYouGotNowPayload.class, payload -> {

            for (int i = 0; i < payload.getCards().size(); i++) {
                clientGameModel.registers.put(i, payload.getCards().get(i));
            }

            clientGameModel.messages.add(new ReceivedChatPayload(
                    "Received new cards: " + payload.getCards().size() + " cards", clientGameModel.playerID.get(), true));
        });

        registerHandler(MessageType.CURRENT_CARDS, CurrentCardsPayload.class, payload -> payload.getActiveCards().forEach(card -> {
            clientGameModel.activeRegisters.put(card.clientID(), card.card());

            if (card.clientID() == clientGameModel.playerID.get()) {
                clientGameModel.messages.add(new ReceivedChatPayload(
                        "Your active card is: " + card.card(), -1, true));
            }
        }));

        registerHandler(MessageType.REPLACE_CARD, ReplaceCardPayload.class, payload ->
                {
                    logger.debug("Replacing card for client {} with new card {}", payload.getClientID(), payload.getNewCard());
                    if (payload.getClientID() == clientGameModel.playerID.get()) {
                        clientGameModel.registers.put(payload.getRegister(), payload.getNewCard());
                        return;
                    }
                    clientGameModel.activeRegisters.replace(payload.getClientID(), payload.getNewCard());
                }
        );

        final Timeline[] animatedMovement = {new Timeline()};
        registerHandler(MessageType.MOVEMENT, MovementPayload.class, payload -> {
            handleMovement(payload, animatedMovement);
        });

        registerHandler(MessageType.PLAYER_TURNING, PlayerTurningPayload.class, payload -> {
            Robot robot = clientGameModel.robots.get(payload.getClientID());
            if (robot != null) {
                clientGameModel.updateRobotDirection(robot, payload.getRotation());
            }
        });

        registerHandler(MessageType.DRAW_DAMAGE, DrawDamagePayload.class, payload -> {
            if (payload.getClientID() == clientGameModel.playerID.get()) {
                clientGameModel.damageCards.addAll(payload.getCards());
                clientGameModel.messages.add(new ReceivedChatPayload(
                        "You received " + payload.getCards().size() + " damage cards", -1, true));
            } else {
                clientGameModel.messages.add(new ReceivedChatPayload(
                        "Player " + payload.getClientID() + " received a damage card", -1, true));
            }
        });

        registerHandler(MessageType.PICK_DAMAGE, PickDamagePayload.class, payload -> {
            clientGameModel.messages.add(new ReceivedChatPayload(
                    "You need to select " + payload.getCount() + " damage card(s)", -1, true));

            handlePickDamageSelection(payload);
        });

        registerHandler(MessageType.GAME_FINISHED, GameFinishedPayload.class, payload -> {
            // clientGameModel.viewStage.set(GameStage.Lobby);
            clientGameModel.gameWonBy.set(payload.getClientID());

            handleGameEnded();
            clientGameModel.resetGame();
        });

        registerHandler(MessageType.REBOOT, RebootPayload.class, payload -> {
            if (clientGameModel.playerID.get() != payload.getClientID()) {
                // Ignore reboot messages from other players
                clientGameModel.messages.add(new ReceivedChatPayload(
                        "Player " + payload.getClientID() + " has rebooted their robot.", -1, true));
                return;
            }
            handleRebootDirectionSelection();

            clientGameModel.registers.clear();
            clientGameModel.activeRegisters.remove(clientGameModel.playerID.get());

        });

        registerHandler(MessageType.ENERGY, EnergyPayload.class, payload -> {
            if (payload.getClientID() != clientGameModel.playerID.get()) {
                // Ignore energy messages from other players
                return;
            }
            clientGameModel.energyCubes.set(payload.getCount());

            // Check if a player is currently on an energy field
            if (clientGameModel.board.get() != null ) {
                Arrays.stream(clientGameModel.board.get().getEnergySpaceTiles()).filter(
                        tile -> tile.getRobot() != null
                ).forEach(tile -> {
                    Platform.runLater(() -> {
                        tile.getLayer(Energy.class).getFirst().setFull(false);
                    });
                });
            }

            clientGameModel.messages.add(new ReceivedChatPayload(
                    "You have " + payload.getCount() + " energy cubes left", -1, true));
        });

        registerHandler(MessageType.CHECK_POINT_REACHED, CheckPointReachedPayload.class, payload -> {
            if (payload.getClientID() == clientGameModel.playerID.get()) {
                clientGameModel.checkpointCount.set(payload.getNumber());
            }
            clientGameModel.messages.add(new ReceivedChatPayload(
                    "Player " + clientGameModel.players.get(payload.getClientID())+ " reached checkpoint " + payload.getNumber(), -1, true));
        });
    }

    private synchronized void handleMovement(MovementPayload payload, Timeline[] animatedMovement) {
        Robot robot = clientGameModel.robots.get(payload.getClientID());

        var oldPosition = robot.getPosition();
        var newPosition = new Position(payload.getX(), payload.getY());

        var manhattanDistance = Cartesian.manhattanDistance(oldPosition, newPosition);

//        if (0 < manhattanDistance && manhattanDistance < 4) {
//            // Movement is linear and within bounds for client-side animation generation
//            logger.debug("EXPERIMENTAL: Client-Side animating movement for robot {} from {} to {}", robot, oldPosition, newPosition);
//
//            if (animatedMovement[0].getStatus() == Animation.Status.RUNNING) {
//                var unfinishedKeyFrames = animatedMovement[0].getKeyFrames();
//                animatedMovement[0] = new Timeline();
//                animatedMovement[0].getKeyFrames().addAll(unfinishedKeyFrames);
//
//                logger.debug("Continuing animated movement for robot {} from {} to {}", robot, oldPosition, newPosition);
//            } else {
//                animatedMovement[0] = new Timeline();
//
//                logger.debug("Starting animated movement for robot {} from {} to {}", robot, oldPosition, newPosition);
//            }
//
//            for (int i = 1; i < manhattanDistance; i++) {
//                // Generate intermediate positions for smooth animation
//                int intermediateX = oldPosition.x() + (newPosition.x() - oldPosition.x()) * i / manhattanDistance;
//                int intermediateY = oldPosition.y() + (newPosition.y() - oldPosition.y()) * i / manhattanDistance;
//                Position intermediatePosition = new Position(intermediateX, intermediateY);
//
//                animatedMovement[0].getKeyFrames().add(new KeyFrame(Duration.seconds(i * 0.5), e -> clientGameModel.updateRobotPosition(robot, intermediatePosition)
//                ));
//
//                logger.debug("Adding keyframe for robot {} at position {}", robot, intermediatePosition);
//            }
//            animatedMovement[0].getKeyFrames().add(new KeyFrame(Duration.seconds(manhattanDistance * 0.5), f -> {
//                // Final position update
//                logger.debug("Final keyframe for robot {} at position {}", robot, newPosition);
//                clientGameModel.updateRobotPosition(robot, newPosition);
//            }));
//
//            if (animatedMovement[0].getStatus() == Animation.Status.STOPPED) {
//                animatedMovement[0].play();
//                logger.debug("Playing animated movement for robot {} to final position {}", robot, newPosition);
//            }
//            return;
//        }
//
//        while (animatedMovement[0].getStatus() == Animation.Status.RUNNING) {
//            Sleep.synchronousSleep(50);
//        }

        clientGameModel.updateRobotPosition(
                robot,
                new Position(payload.getX(), payload.getY())
        );
    }

    // These methods perform check if ui interactions are needed

    /**
     * Checks if the client should be in the card selection phase.
     * If so, it initiates the card selection process. This is typically called when the game phase changes.
     */
    public synchronized void checkCardSelection() {
        if (clientGameModel.activePhase.get() != 2) {
            // Hide card selection interface when not in programming phase
            return;
        }

        while (clientGameModel.hand.get().isEmpty()) {
            // Busy wait for cards to be dealt.
            // Wait for the player to receive cards
            Sleep.synchronousSleep(100);
        }

        logger.info("Starting card selection");
        // Show card selection interface

        handleSelectCards();
    }

    /**
     * Checks if the player needs to select a starting position.
     * This is done at the beginning of the game. If a starting position is needed, it shows the selection UI.
     */
    public synchronized void checkIfStartPosIsNeeded() {
        if (clientGameModel.activePhase.get() != 0 ||
                !Objects.equals(clientGameModel.currentPlayer.get(), clientGameModel.playerID.get()) ||
                clientGameModel.startingPositions.containsKey(clientGameModel.playerID.get())
        ) {
            return;
        }
        handleStartPositionSelection();
    }

    // These methods handle UI interactions

    /**
     * Handles the end of the game.
     * It displays the game over screen with the winner's name and resets the game state.
     */
    protected void handleGameEnded() {
        if (clientGameModel.isAI.get()) {
            logger.info("Game ended - processing final results...");
            Integer clientID = clientGameModel.playerID.get();
            Integer wonBy = clientGameModel.gameWonBy.get();

            if (clientID == null || wonBy == null) {
                logger.error("Game ended but critical data is missing - ClientID: {}, WonBy: {}", clientID, wonBy);
                return;
            }

            String winnerName = clientGameModel.players.get(wonBy);
            logger.debug("Game winner details - WonBy ID: {}, Winner Name: {}, AI ClientID: {}", wonBy, winnerName, clientID);

            if (wonBy.equals(clientID)) {
                logger.info("🎉 AI WON THE GAME! (ClientID: {})", clientID);
                clientGameModel.messages.add(new ReceivedChatPayload(
                        "AI won the game!", -1, true));
            } else {
                logger.info("AI LOST. Player '{}' won the game! (Winner ID: {}, AI ID: {})", winnerName, wonBy, clientID);
                clientGameModel.messages.add(new ReceivedChatPayload(
                        "Player " + winnerName + " won the game!", -1, true));
            }

            // Use a delayed shutdown to allow for proper cleanup
            logger.info("Scheduling application shutdown in 1 second...");
            Timeline shutdownTimeline = new Timeline(new KeyFrame(Duration.millis(1000), e -> {
                logger.info("Shutting down AI application...");
                Platform.exit();
                System.exit(0);
            }));
            shutdownTimeline.play();
            return;
        };
        clientGameModel.viewStage.set(GameStage.End);
    }


    /**
     * Handles the selection of a direction when a robot reboots.
     * It shows a dialog to the player to select a direction and sends the choice to the server.
     */
    protected void handleRebootDirectionSelection() {
        Platform.runLater(() -> {
            if (clientGameModel.isAI.get()) {
                // AI logic can be added here if needed
                return;
            }
            clientGameModel.showRebootDirectionSelection.set(true);
        });
    }

    /**
     * Handles the selection of damage cards.
     * A dialog is shown to the user to select a specified number of damage cards from available piles.
     * The selection is then sent to the server.
     *
     * @param payload The payload containing the available card piles and the number of cards to select.
     */
    protected void handlePickDamageSelection(PickDamagePayload payload) {
        Platform.runLater(() -> {
            if (clientGameModel.isAI.get()) {
                // AI logic can be added here if needed
                return;
            }
            var mulList = new ArrayList<CardType>();

            for (int i = 0; i < payload.getCount(); i++) {
                mulList.addAll(payload.getAvailablePiles());
            }

            clientGameModel.damageCardPiles.set(mulList);
            clientGameModel.damageCardsToSelect.set(payload.getCount());
            clientGameModel.showDamageCardSelection.set(true);
        });
    }

    /**
     * Handles the start of the card selection phase.
     * It clears any previously selected cards and displays the card selection interface.
     */
    protected synchronized void handleSelectCards() {
        Platform.runLater(() -> {
            clientGameModel.registers.clear();
            clientGameModel.activeRegisters.clear();
            clientGameModel.showRebootDirectionSelection.set(false);
            clientGameModel.damageCardPiles.clear();
            clientGameModel.damageCardsToSelect.set(0);
            clientGameModel.showDamageCardSelection.set(false);
            clientGameModel.showCardSelection.set(true);
        });
    }

    /**
     * Handles the end of the card selection phase.
     * It hides the card selection interface from the user.
     */
    protected void handleEndCardSelection() {
        // Hide card selection interface when selection ends
        Platform.runLater(() -> clientGameModel.showCardSelection.set(false));
    }


    /**
     * Handles the start position selection phase.
     * It displays the start position selection interface to the user.
     */
    protected void handleStartPositionSelection() {
        Platform.runLater(() -> clientGameModel.showStartPositionSelection.set(true));
    }

}
