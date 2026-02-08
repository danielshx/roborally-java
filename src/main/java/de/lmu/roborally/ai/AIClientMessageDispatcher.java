package de.lmu.roborally.ai;

import de.lmu.roborally.ai.models.IHeuristic;
import de.lmu.roborally.client.ClientGameModel;
import de.lmu.roborally.client.lib.ObservableValue.ObservableValue;
import de.lmu.roborally.common.types.Position;
import de.lmu.roborally.common.utils.Sleep;
import de.lmu.roborally.game.board.Tile;
import de.lmu.roborally.network.client.ClientNetworkService;
import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.MessageType;
import de.lmu.roborally.network.message.payload.card.CardPlayedPayload;
import de.lmu.roborally.network.message.payload.chat.ReceivedChatPayload;
import de.lmu.roborally.network.message.payload.other.PickDamagePayload;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.util.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * Handles message dispatching and AI decision-making for a RoboRally client.
 * This class extends the default client message dispatcher to automate AI actions
 * such as robot selection, card selection, and game moves.
 */
public class AIClientMessageDispatcher extends de.lmu.roborally.client.RRClientMessageDispatcher {
    private static final Logger logger = LogManager.getLogger(AIClientMessageDispatcher.class);
    /**
     * The heuristic model used by the AI to make decisions.
     */
    public final ObservableValue<IHeuristic> heuristic = new ObservableValue<>();
    /**
     * Indicates whether the AI is currently busy with a task.
     */
    public final ObservableValue<String> busy = new ObservableValue<>(null);
    private final AtomicBoolean isSelectingCards = new AtomicBoolean(false); // Thread-safe guard for card selection
    private final AtomicBoolean isAlreadyPlaying = new AtomicBoolean(false); // Guard for card playing
    private volatile Timeline currentCardSelectionTimeline; // Track current selection timeline

    /**
     * Constructs an AIClientMessageDispatcher.
     *
     * @param networkService  The network service for communication with the server.
     * @param clientGameModel The game model for the client.
     */
    public AIClientMessageDispatcher(ClientNetworkService networkService, ClientGameModel clientGameModel) {
        super(networkService, clientGameModel);
        logger.info("Initializing AI Client Message Dispatcher...");

        // We are in the card play phase and our turn has changed to true
        clientGameModel.ourTurn.onChange(() -> {
            isAlreadyPlaying.set(false);
            logger.info("Our turn changed - checking if AI can play a card (PlayerID: {})", clientGameModel.playerID.get());
            checkIfCardCanBePlayed();
        }, true, false, true);

        clientGameModel.currentPlayer.onChange(a -> logger.info("Current player ID: {}", clientGameModel.playerID.get()));
        clientGameModel.ourTurn.onChange(a -> logger.info("Our turn status changed: {}", clientGameModel.ourTurn.get()));
        this.clientGameModel.sendHelloServerMessage("BlindeBonbons", true, "Version 1.0");
        logger.debug("Sent hello server message");

        // Select a random robot for the AI player
        selectRandomRobot(clientGameModel);
        logger.info("AI Client Message Dispatcher initialized successfully - AI is ready");

        registerHandler(MessageType.CARD_PLAYED, CardPlayedPayload.class, (p) -> {
            if (p.getClientID() == (clientGameModel.playerID.get())) {
                logger.info("AI successfully played card: {} (ClientID: {})", p.getCard(), p.getClientID());
                clientGameModel.messages.add(new ReceivedChatPayload(
                        "AI played card: " + p.getCard(), -1, true));
            } else {
                logger.debug("Card played by other player (ClientID: {}): {}", p.getClientID(), p.getCard());
            }
        });


    }

    /**
     * Checks if the AI can play a card based on the current game state.
     * It ensures that the AI is not already playing a card, is in the correct phase,
     * and that it is the AI's turn to play.
     */
    private synchronized void checkIfCardCanBePlayed() {
        Sleep.synchronousSleep(500); // Wait for 500ms to ensure the game state is updated

        if (isAlreadyPlaying.get()) {
            logger.info("AI is already playing a card - skipping further checks (PlayerID: {})", clientGameModel.playerID.get());
            return;
        }

        if (clientGameModel.activePhase.get() != 3) {
            logger.warn("Not in phase 3 - current phase: {}", clientGameModel.activePhase.get());
            return;
        }

        if (!clientGameModel.ourTurn.get()) {
            logger.info("Not AI's turn - skipping card play (PlayerID: {})", clientGameModel.playerID.get());
            return;
        }

        logger.info("Phase 3 - AI's turn to play a card (PlayerID: {})", clientGameModel.playerID.get());
        handlePlayCard();
        isAlreadyPlaying.set(true); // Set the guard to prevent multiple plays
    }

    /**
     * Selects a random robot for the AI player.
     * It tries different robot indices until one is successfully selected.
     *
     * @param clientGameModel The game model for the client.
     */
    private void selectRandomRobot(ClientGameModel clientGameModel) {
        logger.debug("Selecting random robot for AI player...");
        // try selecting a random robot 0-5 until we get a valid player ID
        List<Integer> indices = new ArrayList<>(Arrays.asList(0, 1, 2, 3, 4, 5));
        Collections.shuffle(indices, new Random());
        Timeline userValuesTimeline = new Timeline();
        for (int i = 0; i < indices.size(); i++) {
            final int robotIndex = indices.get(i);
            KeyFrame keyFrame = new KeyFrame(Duration.millis(1000 * (i + 1)), e -> {
                // Stop if a robot has already been selected
                if (!clientGameModel.isReady.isEmpty()) {
                    logger.debug("Robot selection completed, stopping further attempts.");
                    this.clientGameModel.sendReadyStatus(true);
                    userValuesTimeline.stop();
                    return;
                }
                logger.debug("Attempting to select robot index: {}", robotIndex);
                this.clientGameModel.sendUserValues(clientGameModel.username.get(), robotIndex);
            });
            userValuesTimeline.getKeyFrames().add(keyFrame);
        }
        userValuesTimeline.play();
    }

    // These methods handle AI automated decisions

    /**
     * Handles the end of the game.
     * It determines if the AI won or lost and logs the result.
     * The application exits after a short delay.
     */
    protected void handleGameEnded() {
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
            clientGameModel.clientNetworkService.disconnect();
            Platform.exit();
            System.exit(0);
        }));
        shutdownTimeline.play();
    }

    /**
     * Handles the selection of a direction after a robot reboot.
     * The AI uses its heuristic to determine the best direction to face.
     */
    @Override
    protected void handleRebootDirectionSelection() {
        logger.info("AI handling reboot direction selection...");
        // Use Timeline for non-blocking delay
        Timeline delayTimeline = new Timeline(new KeyFrame(Duration.millis(2000), e -> {
            try {
                busy.set("Selecting reboot direction...");
                logger.debug("Getting board and robot data for reboot direction selection");

                var board = clientGameModel.board.get();
                var robot = clientGameModel.robots.get(clientGameModel.playerID.get());

                if (board == null) {
                    logger.error("Cannot select reboot direction - board is null");
                    busy.set(null);
                    return;
                }

                if (robot == null) {
                    logger.error("Cannot select reboot direction - robot is null for PlayerID: {}", clientGameModel.playerID.get());
                    busy.set(null);
                    return;
                }

                var res = heuristic.get().selectRebootDirection(board, robot);
                busy.set(null);

                logger.info("AI selected reboot direction: {} for robot at position ({}, {})",
                        res, robot.getPosition().x(), robot.getPosition().y());

                clientGameModel.sendRebootDirection(res);
                clientGameModel.messages.add(new ReceivedChatPayload(
                        "AI selected reboot direction: " + res, -1, true));

                clientGameModel.board.trigger();
                clientGameModel.ourTurn.trigger();
            } catch (Exception ex) {
                logger.error("Error during reboot direction selection: {}", ex.getMessage(), ex);
                busy.set(null);
            }
        }));
        delayTimeline.play();
    }

    /**
     * Handles the selection of damage cards.
     * The AI randomly picks the required number of damage cards from the available piles.
     *
     * @param payload The payload containing information about the damage cards.
     */
    protected void handlePickDamageSelection(PickDamagePayload payload) {
        logger.info("AI handling damage card selection - need to pick {} cards from {} available piles",
                payload.getCount(), payload.getAvailablePiles().size());
        logger.debug("Available damage card piles: {}", payload.getAvailablePiles());

        Timeline delayTimeline = new Timeline(new KeyFrame(Duration.millis(750), e -> {
            try {
                List<CardType> availablePiles = new ArrayList<>(payload.getAvailablePiles());
                List<CardType> selectedPiles = new ArrayList<>();

                // Randomly select damage cards
                while (selectedPiles.size() < payload.getCount() && !availablePiles.isEmpty()) {
                    int index = new Random().nextInt(availablePiles.size());
                    CardType cardType = availablePiles.remove(index);
                    selectedPiles.add(cardType);
                    logger.debug("Selected damage card: {} (remaining to select: {})",
                            cardType, payload.getCount() - selectedPiles.size());
                }

                logger.info("AI selected {} damage cards: {}", selectedPiles.size(), selectedPiles);
                clientGameModel.messages.add(new ReceivedChatPayload(
                        "AI selected damage cards: " + selectedPiles, -1, true));
                clientGameModel.sendSelectDamageCard(selectedPiles);
            } catch (Exception ex) {
                logger.error("Error during damage card selection: {}", ex.getMessage(), ex);
            }
        }));
        delayTimeline.play();
    }

    /**
     * Handles the selection of cards for the programming phase.
     * The AI uses its heuristic to select and rank the best cards to play.
     */
    protected void handleSelectCards() {
        // Use atomic compareAndSet to ensure thread-safe guard
        if (!isSelectingCards.compareAndSet(false, true)) {
            logger.warn("AI is already selecting cards - ignoring duplicate request to prevent conflicts");
            return;
        }

        // Cancel any existing card selection timeline
        if (currentCardSelectionTimeline != null) {
            currentCardSelectionTimeline.stop();
            logger.debug("Cancelled existing card selection timeline");
        }

        logger.info("AI starting card selection for programming phase...");
        Timeline delayTimeline = new Timeline(new KeyFrame(Duration.millis(1250), e -> {
            try {
                logger.debug("Clearing existing registers...");
                clientGameModel.registers.clear();
                clientGameModel.activeRegisters.clear();

                List<CardType> availableCards = new ArrayList<>(clientGameModel.hand.get());
                logger.debug("Available cards in hand: {} cards - {}", availableCards.size(), availableCards);

                if (availableCards.isEmpty()) {
                    logger.warn("AI has no cards available for selection - cannot proceed with programming phase");
                    isSelectingCards.set(false);
                    return;
                }

                var robot = clientGameModel.robots.get(clientGameModel.playerID.get());
                if (robot == null) {
                    logger.error("AI robot not found for PlayerID: {} - cannot select cards", clientGameModel.playerID.get());
                    isSelectingCards.set(false);
                    return;
                }

                logger.debug("AI robot found at position ({}, {})",
                        robot.getPosition().x(), robot.getPosition().y());

                // Select and rank cards using the heuristic
                busy.set("Selecting cards...");
                logger.debug("Using heuristic to select and rank cards...");
                var selected = heuristic.get().selectAndRankCards(availableCards, clientGameModel.board.get(), robot, 5);
                logger.debug("GreedyHeuristic selected {} cards: {}", selected.size(), selected);

                // Ensure we have exactly 5 cards selected
                if (selected.size() < 5) {
                    logger.debug("GreedyHeuristic selected only {} cards, adding more to reach 5", selected.size());
                    List<CardType> remainingCards = new ArrayList<>(availableCards);
                    remainingCards.removeAll(selected);
                    Collections.shuffle(remainingCards);
                    while (selected.size() < 5 && !remainingCards.isEmpty()) {
                        selected.add(remainingCards.remove(0));
                    }
                }


                // Limit to 5 cards maximum
                if (selected.size() > 5) {
                    logger.warn("Too many cards selected ({}), limiting to 5", selected.size());
                    selected = selected.subList(0, 5);
                }

                busy.set(null);
                logger.info("AI final card selection: {} cards - {}", selected.size(), selected);

                // Reset card index and process cards sequentially
                processCardsSequentially(selected);
            } catch (Exception ex) {
                logger.error("Error during card selection: {}", ex.getMessage(), ex);
                busy.set(null);
                isSelectingCards.set(false);
            }
        }));
        delayTimeline.play();
    }

    /**
     * Processes the selected cards sequentially with a delay between each selection.
     *
     * @param selected The list of cards to be processed.
     */
    private void processCardsSequentially(List<CardType> selected) {
        if (selected.isEmpty()) {
            logger.debug("No cards to process - card selection complete");
            isSelectingCards.set(false);
            return;
        }

        // Create a single timeline that processes all cards
        Timeline cardSelectionTimeline = new Timeline();

        for (int i = 0; i < selected.size(); i++) {
            final int index = i;
            final CardType card = selected.get(i);

            KeyFrame keyFrame = new KeyFrame(Duration.millis(1250 * (i + 1)), e -> {
                try {
                    // Check if selection is still valid
                    if (!isSelectingCards.get()) {
                        logger.warn("Card selection process cancelled during execution - stopping at index {}", index);
                        return;
                    }

                    logger.info("AI selecting card {} of {}: {} for register {}",
                            index + 1, selected.size(), card, index);

                    clientGameModel.messages.add(new ReceivedChatPayload(
                            "AI selected card: " + card, -1, true));
                    clientGameModel.sendSelectCardsMessage(card, index);

                    // If this is the last card, reset the guard
                    if (index == selected.size() - 1) {
                        logger.debug("All cards processed - card selection complete");
                        currentCardSelectionTimeline = null;
                        isSelectingCards.set(false);
                    }
                } catch (Exception ex) {
                    logger.error("Error processing card selection at index {}: {}", index, ex.getMessage(), ex);
                    isSelectingCards.set(false);
                    currentCardSelectionTimeline = null;
                }
            });

            cardSelectionTimeline.getKeyFrames().add(keyFrame);
        }

        currentCardSelectionTimeline = cardSelectionTimeline;
        cardSelectionTimeline.play();
    }


    /**
     * Handles the selection of a starting position for the AI's robot.
     * The AI uses its heuristic to choose the best available spawn point.
     */
    protected void handleStartPositionSelection() {
        logger.info("AI starting position selection process...");
        Timeline delayTimeline = new Timeline(new KeyFrame(Duration.millis(1250), e -> {
            try {
                logger.debug("Analyzing board for available starting positions...");

                var board = clientGameModel.board.get();
                if (board == null) {
                    logger.warn("Board not initialized yet - cannot select starting position");
                    return;
                }

                var spawnTiles = board.getSpawnTiles();
                logger.debug("Found {} spawn tiles on the board", spawnTiles.length);

                var availablePositions = Arrays.stream(spawnTiles)
                        .map(Tile::getPosition)
                        .filter(p -> !clientGameModel.startingPositions.containsValue(p))
                        .collect(Collectors.toList());

                logger.debug("Available starting positions: {} out of {} spawn tiles",
                        availablePositions.size(), spawnTiles.length);

                if (availablePositions.isEmpty()) {
                    logger.warn("No available starting positions for AI - all spawn points are occupied");
                    return;
                }

                // Pick the best starting position using heuristic
                busy.set("Selecting starting position...");
                logger.debug("Using heuristic to select best spawn point from {} available positions", availablePositions.size());

                Position selectedPosition = heuristic.get().selectBestAvailableSpawnPoint(board, availablePositions);
                busy.set(null);

                logger.info("AI selected starting position: ({}, {}) from {} available options",
                        selectedPosition.x(), selectedPosition.y(), availablePositions.size());

                clientGameModel.sendSelectSpawnMessage(selectedPosition.x(), selectedPosition.y());
                clientGameModel.messages.add(new ReceivedChatPayload(
                        "AI selected starting position at " + selectedPosition.x() + ", " + selectedPosition.y(), -1, true));
            } catch (Exception ex) {
                logger.error("Error during starting position selection: {}", ex.getMessage(), ex);
                busy.set(null);
            }
        }));
        delayTimeline.play();
    }

    /**
     * Handles playing a card during the activation phase.
     * The AI plays the card that is currently in its active register.
     */
    protected synchronized void handlePlayCard() {
        logger.info("AI preparing to play card in current turn...");
        logger.debug("Checking for active card to play...");

        if (clientGameModel.activeRegisters.get(clientGameModel.playerID.get()) == null) {
            logger.warn("No active card found for AI player {} - cannot play card", clientGameModel.playerID.get());
            return;
        }

        if (!isAlreadyPlaying.getAndSet(true)) {
            logger.info("AI playing card: {} (PlayerID: {})", clientGameModel.activeRegisters.get(clientGameModel.playerID.get()), clientGameModel.playerID.get());

            clientGameModel.messages.add(new ReceivedChatPayload(
                    "AI played a card: " + clientGameModel.activeRegisters.get(clientGameModel.playerID.get()), -1, true));
            clientGameModel.sendPlayCard(clientGameModel.activeRegisters.get(clientGameModel.playerID.get()));
        }
    }
}
