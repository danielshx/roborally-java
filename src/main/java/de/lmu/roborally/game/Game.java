package de.lmu.roborally.game;

import de.lmu.roborally.common.types.Direction;
import de.lmu.roborally.common.types.Position;
import de.lmu.roborally.common.utils.Sleep;
import de.lmu.roborally.game.board.Board;
import de.lmu.roborally.game.board.Layers.Antenna;
import de.lmu.roborally.game.board.Layers.RestartPoint;
import de.lmu.roborally.game.board.MapFactory;
import de.lmu.roborally.game.board.Tile;
import de.lmu.roborally.game.board.parser.MapParser;
import de.lmu.roborally.game.cards.*;
import de.lmu.roborally.game.utils.Robots;
import de.lmu.roborally.network.message.*;
import de.lmu.roborally.network.message.factory.ServerMessageFactory;
import de.lmu.roborally.network.message.map.Field;
import de.lmu.roborally.network.message.map.Orientation;
import de.lmu.roborally.network.message.payload.lobby.GameStartedPayload;
import de.lmu.roborally.network.server.SessionRegistry;
import lombok.Getter;
import lombok.Setter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

import static de.lmu.roborally.game.Deck.fromCardType;

public class Game implements Runnable {
    private static final Logger logger = LogManager.getLogger(Game.class);
    private final BlockingQueue<GameEvent> gameEvents;
    @Setter
    private Runnable onReset;
    @Getter
    private final SessionRegistry sessionRegistry;
    private final Object timerLock = new Object();
    int currentRegister = 0;
    List<ActiveCard> activeCards = new ArrayList<>();
    Map<Integer, Map<Integer, Card>> executedCardsHistory = new HashMap<>();
    private GameState gameState;
    private final AtomicBoolean timerRunning = new AtomicBoolean(false);
    @Getter
    private Board board;
    private MapType selectedMap;
    @Getter
    private final List<Player> players;
    @Getter
    private int checkpointsOnMap;
    @Getter
    private Integer firstReadyPlayerId = null;
    @Getter
    private CardBank cardBank;
    @Getter
    private GameMessageSender messageSender;
    @Getter
    @Setter
    private Player currentActivePlayer;

    /**
     * Constructor which creates a new game
     *
     * @param sessionRegistry    adds the sessionRegistry
     *
     * 
     */
    public Game(SessionRegistry sessionRegistry) {
        this.gameEvents = new LinkedBlockingQueue<>();
        this.sessionRegistry = sessionRegistry;
        this.players = new CopyOnWriteArrayList<>();
        this.gameState = GameState.LOBBY_PHASE;
        initializeCardSystem(sessionRegistry);

        // Timer-Thread initialisieren und starten
        Thread timerThread = new Thread(this::timerTask);
        timerThread.setDaemon(true);
        timerThread.start();

    }

    /**
     * For the interaction between the Server and the Game Class with events
     *
     * @param gameEvent    The event which is given/ executed by the server
     *
     * 
     */
    public void submitEvent(GameEvent gameEvent) {
        try {
            gameEvents.put(gameEvent);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void initializeCardSystem(SessionRegistry sessionRegistry) {
        this.cardBank = new CardBank(this);
        this.messageSender = new GameMessageSender(sessionRegistry);
        this.messageSender.setGame(this);
    }

    /**
     * Starts the game thread, for event listening from the Server
     *
     * 
     */
    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                GameEvent gameEvent = gameEvents.take();
                handleGameEvent(gameEvent);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void handleGameEvent(GameEvent gameEvent) {
        switch (gameState) {
            case LOBBY_PHASE -> handleLobbyPhaseEvent(gameEvent);
            case SETUP_PHASE -> handleSetupPhaseEvent(gameEvent);
            case PROGRAMMING_PHASE -> handleProgrammingPhaseEvent(gameEvent);
            case ACTIVATION_PHASE -> handleActivationPhaseEvent(gameEvent);
        }
    }

    private void handleLobbyPhaseEvent(GameEvent gameEvent) {
        if (gameEvent instanceof PlayerAddedEvent e) {
            handlePlayerAdded(e);
        } else if (gameEvent instanceof MapSelectedEvent e) {
            handleMapSelected(e);
        } else if (gameEvent instanceof gameStartetEvent e) {
            // Notify clients that game has started
            sessionRegistry.broadcastMessage(ServerMessageFactory.
                    createGameStartedMessage(5, selectedMap));
            startSetupPhase();

        }
    }

    private void handleSetupPhaseEvent(GameEvent gameEvent) {
        if (gameEvent instanceof SetStartingPointEvent e) {
            handleSetStartingPoint(e);
        }
    }

    private void handleProgrammingPhaseEvent(GameEvent gameEvent) {
        if (gameEvent instanceof PlayCardEvent e) {
            handlePlayCard(e);
        } else if (gameEvent instanceof SelectedDamageEvent e) {
            handleSelectedDamage(e);
        } else if (gameEvent instanceof PickDamageEvent e) {
            handlePickDamage(e);
        }
    }

    private void handleActivationPhaseEvent(GameEvent gameEvent) {
        if (gameEvent instanceof SelectedDamageEvent e) {
            handleSelectedDamage(e);
        } else if (gameEvent instanceof PickDamageEvent e) {
            handlePickDamage(e);
        } else if (gameEvent instanceof RebootDirectionEvent e) {
            handleRebootDirectionEvent(e);
        } else if (gameEvent instanceof ExecuteCardEvent e) {
            handleExecuteCard(e);
        }
    }

    private void handleSelectedDamage(SelectedDamageEvent e) {
        Player player = getPlayer(e.clientID());
        if (player == null) {
            logger.error("HandleSelectedDamage failed: Player not found for clientID " + e.clientID());
            return;
        }

        List<CardType> selectedCards = e.cards();
        if (selectedCards == null || selectedCards.isEmpty()) {
            logger.error("HandleSelectedDamage: No cards provided for player " + player.getName());
            return;
        }

        logger.info("Processing selected damage cards for player " + player.getName() + ": " + selectedCards);

        // Add selected cards to player
        List<CardType> successfullyAdded = new ArrayList<>();
        for (CardType cardType : selectedCards) {
            Card damageCard = drawDamageCard(cardType);
            if (damageCard != null) {
                player.addCard(damageCard);
                successfullyAdded.add(cardType);
            }
        }

        // Send protocol messages
        sendDamageMessages(e.clientID(), successfullyAdded);
    }

    private void handlePlayerAdded(PlayerAddedEvent e) {
        Robot emptyRobot = new Robot(Direction.EAST, null, Robots.BLUE);
        Player player = new Player(e.clientID(), emptyRobot, e.name);
        players.add(player);
    }

    private void handleMapSelected(MapSelectedEvent e) {
        this.selectedMap = e.map();

        Field[][][] map = MapFactory.createMap(this.selectedMap);

        this.board = MapParser.createBoardFromPayload(new GameStartedPayload(-1, map));
        checkpointsOnMap = board.getCheckpointTiles().length;
        players.forEach(player -> player.getRobot().initializeCheckpoints(checkpointsOnMap));
    }

    private void startSetupPhase() {
        gameState = GameState.SETUP_PHASE;

        sessionRegistry.broadcastMessage(
                ServerMessageFactory.createActivePhaseMessage(0));
        sessionRegistry.broadcastMessage(
                ServerMessageFactory.createCurrentPlayerMessage(players.get(0).getClientID()));
    }

    private void handleSetStartingPoint(SetStartingPointEvent e) {

        Player player = getPlayer(e.clientID());

        // Check if player already selected a starting point
        if (player.getRobot().getPosition() != null) {
            sendError(e.clientID(), "You already selected a starting point.");
            return;
        }

        Position startingPoint = new Position(e.x, e.y);

        if (isStartingPointTaken(startingPoint)) {
            sendError(e.clientID(), "Starting point is already taken");
        } else {
            player.getRobot().setStartpoint(startingPoint);

            player.getRobot().setDirection(Antenna.getDirection());

            logger.info("Checkpoints on Map: " + checkpointsOnMap);

            board.getGrid()[startingPoint.x()][startingPoint.y()].setRobot(player.getRobot());

            sessionRegistry.broadcastMessage(
                    ServerMessageFactory.createStartingPointTakenMessage(
                            e.x(), e.y(), Robot.directionToOrientation(Antenna.getDirection()), e.clientID()));
        }

        for (Player nextPlayer : players) {
            if (nextPlayer.getRobot().getPosition() == null) {
                sessionRegistry.broadcastMessage(
                        ServerMessageFactory.createCurrentPlayerMessage(nextPlayer.getClientID()));
                break;
            }
        }

        boolean allPlayersReady = players.stream().allMatch(p -> p.getRobot().getPosition() != null);

        if (allPlayersReady) {
            startProgrammingPhase();
        }
    }

    private boolean isStartingPointTaken(Position startingpoint) {
        for (Player p : players) {
            Position playerPos = p.getRobot().getPosition();
            if (playerPos != null && playerPos.equals(startingpoint)) {
                return true;
            }
        }
        return false;
    }

    private void startProgrammingPhase() {
        gameState = GameState.PROGRAMMING_PHASE;

        sessionRegistry.broadcastMessage(
                ServerMessageFactory.createActivePhaseMessage(2)); // 2 = Programming phase

        players.forEach(player -> dealCardsToPlayer(player.getClientID()));
    }

    private void dealCardsToPlayer(int clientID) {
        Player player = getPlayer(clientID);
        if (player == null) return;

        Deck playerDeck = player.getDeck();
        final int TOTAL_CARDS_TO_DEAL = 9;
        int cardsDealt = 0;

        // Continue until player receives all required cards
        while (cardsDealt < TOTAL_CARDS_TO_DEAL) {

            // Wait while programming deck is empty
            while (playerDeck.getProgrammingDeck().isEmpty()) {
                // If both decks are empty, wait briefly and check again
                if (playerDeck.getDiscardPile().isEmpty()) {
                    try {
                        Thread.sleep(100); // Prevent CPU overuse
                        continue; // Re-check condition after waiting
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return; // Exit if thread is interrupted
                    }
                }

                // When discard pile has cards, shuffle them into main deck
                Collections.shuffle(playerDeck.getDiscardPile());
                playerDeck.getProgrammingDeck().addAll(playerDeck.getDiscardPile());
                playerDeck.getDiscardPile().clear();

                sessionRegistry.broadcastMessage(
                        ServerMessageFactory.createShuffleCodingMessage(clientID));
            }

            // Safely draw card now that we know deck isn't empty
            Card card = playerDeck.getProgrammingDeck().remove(0);
            playerDeck.getHandCards().add(card);
            cardsDealt++;
        }

        // In CardType (ENUM) umwandeln
        List<CardType> cardTypes = playerDeck.getHandCards().stream()
                .map(Deck::toCardType)
                .toList();

        // Send cards to the player
        sessionRegistry.getSession(clientID).sendMessage(
                ServerMessageFactory.createYourCardsMessage(cardTypes));

        // Notify other players about card count
        sessionRegistry.broadcastMessage(
                ServerMessageFactory.createNotYourCardsMessage(
                        clientID, cardTypes.size()));
    }

    /**
     * Updates the energy cubes for a player
     *
     * @param player    The player who gets the energy.
     * @param count     The amount of energy cubes he gets
     * @param energySource Where the energy is coming from (card, energy field)
     *
     * 
     */
    public void updateEnergyCubes(Player player, int count, EnergySource energySource) {
        player.increaseEnergy();
        sessionRegistry.broadcastMessage(
                ServerMessageFactory.createEnergyMessage(
                        player.getClientID(), count, energySource));
    }

    private void handlePlayCard(PlayCardEvent e) {
        synchronized (timerLock) {
            Player player = getPlayer(e.clientID());

            if (e.register() != null) {
                try {
                    Card card = "Null".equalsIgnoreCase(String.valueOf(e.card)) ?
                            null :
                            fromCardType(e.card);

                    // Fill register and remove from hand
                    player.getDeck().getRegister().put(e.register(), card);
                    if (card != null) {
                        player.getDeck().getHandCards().remove(card);
                    }

                    sessionRegistry.broadcastMessage(
                            ServerMessageFactory.createCardSelectedMessage(
                                    e.clientID(), e.register(), card != null));

                    // Start timer if first player completes their register
                    if (player.getDeck().getRegister().size() == 5 && !timerRunning.get()) {
                        sessionRegistry.broadcastMessage(
                                ServerMessageFactory.createSelectionFinishedMessage(e.clientID())
                        );
                        startTimer();
                    }

                    // If all players chose their cards before timer runs out of time
                    if (players.stream().allMatch(p -> p.getDeck().getRegister().size() == 5)) {
                        cleanupAndStartActivationPhase();
                    }
                } catch (IllegalArgumentException ex) {
                    logger.error("Invalid card type for Player: " + getPlayer(e.clientID()));
                }
            }
        }
    }

    private void timerTask() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                synchronized (timerLock) {
                    while (!timerRunning.get()) {
                        timerLock.wait();
                    }
                }

                long deadline = System.currentTimeMillis() + 30000;
                while (timerRunning.get() && System.currentTimeMillis() < deadline) {
                    Thread.sleep(100);  // Shorter sleep intervals for better responsiveness
                }

                if (timerRunning.get()) {
                    handleTimerExpired();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    //If timer has ended, select random cards for players who where too slow
    private void handleTimerExpired() {
        synchronized (timerLock) {
            if (!timerRunning.get()) return;

            // Players with empty register
            List<Player> slowPlayers = players.stream()
                    .filter(p -> p.getDeck().getRegister().size() < 5)
                    .toList();

            // If too slow players exist → fill register randomly and send message
            if (!slowPlayers.isEmpty()) {
                slowPlayers.forEach(this::fillRegisterRandomly);
                sessionRegistry.broadcastMessage(
                        ServerMessageFactory.createTimerEndedMessage(
                                slowPlayers.stream()
                                        .map(Player::getClientID)
                                        .toList()
                        )
                );
            }

            timerRunning.set(false);
            cleanupAndStartActivationPhase();
        }
    }

    private void fillRegisterRandomly(Player player) {
        Deck deck = player.getDeck();
        Random random = new Random();

        for (int slot = 0; slot < 5; slot++) {
            if (!deck.getRegister().containsKey(slot) && !deck.getHandCards().isEmpty()) {
                int randomIndex = random.nextInt(deck.getHandCards().size());
                Card selectedCard = deck.getHandCards().remove(randomIndex);
                deck.getRegister().put(slot, selectedCard);
            }
        }
        sessionRegistry.getSession(player.getClientID()).sendMessage(
                ServerMessageFactory.createCardsYouGotNowMessage(deck.getRegisterCards())
        );
    }

    private void startTimer() {
        if (timerRunning.compareAndSet(false, true)) {
            sessionRegistry.broadcastMessage(ServerMessageFactory.createTimerStartedMessage());
            synchronized (timerLock) {
                timerLock.notifyAll();
            }
        }
    }

    /**
     * Main damage method - called by game effects (Laser, etc.)
     */
    public void takeDamage(Player player, int amount) {
        logger.info("Player " + player.getName() + " takes " + amount + " damage");

        CardBank cardBank = getCardBank();
        int spamAvailable = cardBank.getSpamCardsLeft();

        if (spamAvailable >= amount) {
            // Normal case: give SPAM cards directly
            List<CardType> damageCards = new ArrayList<>();
            for (int i = 0; i < amount; i++) {
                Card spamCard = drawDamageCard(CardType.SPAM);
                if (spamCard != null) {
                    damageCards.add(CardType.SPAM);
                    player.addCard(spamCard);
                }
            }

            // Send damage message directly
            Message damageMessage = ServerMessageFactory.createDrawDamageMessage(
                    player.getClientID(), damageCards);
            messageSender.sendWithDelay(damageMessage);

        } else {
            // SPAM exhausted - send PickDamage message and wait for Event response
            List<CardType> availablePiles = getAvailableDamagePiles();
            if (!availablePiles.isEmpty()) {
                int totalAvailable = getTotalDamageCardsAvailable();
                int actualDamage = Math.min(amount, totalAvailable);

                if (actualDamage > 0) {
                    Message pickMessage = ServerMessageFactory.createPickDamageMessage(
                            actualDamage, availablePiles);
                    messageSender.send(pickMessage, player.getClientID());
                    // Client will respond with PickDamageEvent → handlePickDamage()
                }
            }
        }
    }

    /**
     * Handles client's damage card selection via Event (called by EventProcessor)
     */
    private void handlePickDamage(PickDamageEvent e) {
        Player player = getPlayer(e.clientID());
        if (player == null) {
            logger.error("Damage card selection failed: Player not found for clientID " + e.clientID());
            return;
        }

        List<CardType> selectedPiles = e.selectedPiles();
        if (selectedPiles == null || selectedPiles.isEmpty()) {
            logger.error("No damage cards selected by player " + player.getName());
            return;
        }

        logger.info("Player " + player.getName() + " selected damage cards: " + selectedPiles);

        // Add each selected damage card to player's deck
        List<CardType> successfullyAdded = new ArrayList<>();
        for (CardType cardType : selectedPiles) {
            Card damageCard = drawDamageCard(cardType);
            if (damageCard != null) {
                player.addCard(damageCard);
                successfullyAdded.add(cardType);
                logger.info("Added " + cardType + " damage card to " + player.getName() + "'s deck");
            } else {
                logger.error("Failed to draw " + cardType + " damage card for player " + player.getName());
            }
        }

        // Send protocol messages
        sendDamageMessages(e.clientID(), successfullyAdded);

        logger.info("Damage card selection completed for player " + player.getName() +
                " - added " + successfullyAdded.size() + " cards");
    }

    /**
     * Sends the required damage protocol messages
     */
    private void sendDamageMessages(int clientID, List<CardType> cards) {
        try {
            // 1. Send SelectedDamage confirmation
            Message selectedMessage = ServerMessageFactory.createSelectedDamageMessage(cards);
            messageSender.send(selectedMessage, clientID);

            // 2. Send DrawDamage message
            Message damageMessage = ServerMessageFactory.createDrawDamageMessage(clientID, cards);
            messageSender.sendWithDelay(damageMessage);

            logger.info("Successfully sent damage messages for clientID " + clientID +
                    " - " + cards.size() + " cards: " + cards);
        } catch (Exception ex) {
            logger.error("Error sending damage messages for clientID " + clientID + ": " + ex.getMessage());
        }
    }

    /**
     * Helper method to draw a damage card from the card bank
     */
    private Card drawDamageCard(CardType cardType) {
        if (cardBank == null) {
            logger.error("CardBank is null - cannot draw damage cards");
            return null;
        }

        return switch (cardType) {
            case SPAM -> cardBank.drawDamageCard(Spam.class);
            case WORM -> cardBank.drawDamageCard(Worm.class);
            case VIRUS -> cardBank.drawDamageCard(Virus.class);
            case TROJAN -> cardBank.drawDamageCard(Trojan.class);
            default -> {
                logger.error("Unknown damage card type: " + cardType);
                yield null;
            }
        };
    }

    /**
     * Helper method to get available damage card piles
     */
    private List<CardType> getAvailableDamagePiles() {
        List<CardType> available = new ArrayList<>();
        CardBank cardBank = getCardBank();

        if (cardBank.getSpamCardsLeft() > 0) {
            available.add(CardType.SPAM);
        }
        if (cardBank.getWormCardsLeft() > 0) {
            available.add(CardType.WORM);
        }
        if (cardBank.getVirusCardsLeft() > 0) {
            available.add(CardType.VIRUS);
        }
        if (cardBank.getTrojanCardsLeft() > 0) {
            available.add(CardType.TROJAN);
        }

        return available;
    }

    /**
     * Helper method to get total available damage cards
     */
    private int getTotalDamageCardsAvailable() {
        CardBank cardBank = getCardBank();
        return cardBank.getSpamCardsLeft() +
                cardBank.getWormCardsLeft() +
                cardBank.getVirusCardsLeft() +
                cardBank.getTrojanCardsLeft();
    }

    private void cleanupAndStartActivationPhase() {
        synchronized (timerLock) {

            if (timerRunning.getAndSet(false)) {
                sessionRegistry.broadcastMessage(
                        ServerMessageFactory.createTimerEndedMessage(new ArrayList<>())
                );
            }

            // Move remaining hand cards to discard pile
            players.forEach(p -> {
                p.getDeck().getDiscardPile().addAll(p.getDeck().getHandCards());
                p.getDeck().getHandCards().clear();
            });

            startActivationPhase();
        }
    }

    private void startActivationPhase() {
        gameState = GameState.ACTIVATION_PHASE;

        // Notify all clients about the phase change
        sessionRegistry.broadcastMessage(
                ServerMessageFactory.createActivePhaseMessage(3)); // 3 = Activation phase

        // Execute first register
        executeCurrentRegister();
    }

    private void executeCurrentRegister() {

        if (currentRegister >= 5) {
            //If all registers are played, start again programming phase
            timerRunning.set(false);
            currentRegister = 0;
            startProgrammingPhase();
            return;
        }

        List<Player> orderedPlayers = Antenna.getPlayerOrder(board, players);

        for (Player player : orderedPlayers) {
            Map<Integer, Card> register = player.getDeck().getRegister();
            if (!register.containsKey(currentRegister)) continue;

            Card card = register.get(currentRegister);
            if (card == null) continue;

            if (player.getRobot().getPosition() == null) continue;

            synchronized (activeCards) {
                activeCards.add(new ActiveCard(player.getClientID(), Deck.toCardType(card)));
            }
        }

        sessionRegistry.broadcastMessage(
                ServerMessageFactory.createCurrentCardsMessage(activeCards));

        sendCurrentPlayerMessage();
    }

    public int getCurrentRegister() {
        if (gameState == GameState.ACTIVATION_PHASE) {
            return currentRegister;
        }
        return -1; // Not in activation phase
    }

    private void sendCurrentPlayerMessage() {

        if (!activeCards.isEmpty()) {
            sessionRegistry.broadcastMessage(
                    ServerMessageFactory.createCurrentPlayerMessage(activeCards.getFirst().clientID()));

        } else {
            // If all registers from one register cycle are played, activate board elements

            for (Player player : players) {

                logger.info("Führe board effekte aus für Spieler: " + player.getName());
                Robot robot = player.getRobot();
                Position pos = robot.getPosition();
                board.getGrid()[pos.x()][pos.y()].getLayer().forEach(layer -> layer.applyEffect(this, player));
            }
            currentRegister++;
            executeCurrentRegister();
        }

    }

    private void handleExecuteCard(ExecuteCardEvent e) {
        // First make a thread-safe check of activeCards
        synchronized (activeCards) {
            if (activeCards.isEmpty()) {
                logger.error("ExecuteCardEvent: No active cards to execute");
                sendCurrentPlayerMessage();
                return;
            }

            if (e.clientID != activeCards.getFirst().clientID()) {
                logger.error("ExecuteCardEvent: Client ID mismatch. Expected: " + activeCards.getFirst().clientID() +
                        ", Received: " + e.clientID);
                return;
            }

            Card card = getPlayer(e.clientID).getDeck().removeCurrentRegisterCard(currentRegister);

            executedCardsHistory.computeIfAbsent(currentRegister, k -> new HashMap<>())
                    .put(e.clientID, card);

            if (card == null) {
                logger.error("Card execution failed: No card found for clientID " + e.clientID);
                sendCurrentPlayerMessage();
                return;
            }

            getPlayer(e.clientID).getDeck().getDiscardPile().add(card);

            card.setGame(this);
            card.playCard(getPlayer(e.clientID), messageSender);

            // Remove only if the list isn't empty (double-check)
            if (!activeCards.isEmpty()) {
                activeCards.remove(0);
            }

            sendCurrentPlayerMessage();
        }
    }

    public Card getExecutedCard(int clientID, int register) {
        Map<Integer, Card> registerHistory = executedCardsHistory.get(register);
        if (registerHistory != null) {
            return registerHistory.get(clientID);
        }
        return null;
    }

    /**
     * checks if player has reached the right checkpoint in order and sends message
     */
    public void handleCheckPointReached(Player player, int checkpoint) {

        boolean valid = player.getRobot().reachCheckpoint(checkpoint);

        if (valid) {
            sessionRegistry.broadcastMessage(
                    ServerMessageFactory.createCheckPointReachedMessage(
                            player.getClientID(), checkpoint));

            logger.info("Player " + player.getName() + " has reached Checkpoint: " + checkpoint);

            checkIfPlayerWon(player);
        } else {
            logger.info("Wrong checkpoint order for Player " + player.getName() + " ! Expected: " + player.getRobot().getNextExpectedCheckpoint());

        }
    }

    private void checkIfPlayerWon(Player player) {
        if (player.getRobot().getNextExpectedCheckpoint() > checkpointsOnMap) {
            sessionRegistry.broadcastMessage(
                    ServerMessageFactory.createGameFinishedMessage(
                            player.getClientID()));
            resetGame();
        }
    }

    private void handleRebootDirectionEvent(RebootDirectionEvent e) {
        Orientation suggestedRebootDirection = e.orientation();
        Player player = getPlayer(e.clientID);
        Direction currentRobotDirection = player.getRobot().getDirection();

        // Determine based on suggested reboot direction how many robot rotations are needed to change current robot direction
        // to suggested reboot direction
        switch (suggestedRebootDirection) {
            case Orientation.TOP -> {
                if (currentRobotDirection == Direction.NORTH) {
                    // Already facing correct direction, do nothing
                } else if (currentRobotDirection == Direction.EAST) {
                    // Send one 'COUNTERCLOCKWISE' message so robot faces NORTH/TOP
                    sessionRegistry.broadcastMessage(ServerMessageFactory.
                            createPlayerTurningMessage(e.clientID, Orientation.COUNTERCLOCKWISE));
                } else if (currentRobotDirection == Direction.SOUTH) {
                    // Send two 'COUNTERCLOCKWISE' messages so robot faces NORTH/TOP
                    sessionRegistry.broadcastMessage(ServerMessageFactory.
                            createPlayerTurningMessage(e.clientID, Orientation.COUNTERCLOCKWISE));
                    sessionRegistry.broadcastMessage(ServerMessageFactory.
                            createPlayerTurningMessage(e.clientID, Orientation.COUNTERCLOCKWISE));
                } else if (currentRobotDirection == Direction.WEST) {
                    // Send one 'CLOCKWISE' message so robot faces NORTH/TOP
                    sessionRegistry.broadcastMessage(ServerMessageFactory.
                            createPlayerTurningMessage(e.clientID, Orientation.CLOCKWISE));
                }
            }
            case Orientation.RIGHT -> {
                if (currentRobotDirection == Direction.NORTH) {
                    // Send one 'CLOCKWISE' message so robot faces EAST/RIGHT
                    sessionRegistry.broadcastMessage(ServerMessageFactory.
                            createPlayerTurningMessage(e.clientID, Orientation.CLOCKWISE));
                } else if (currentRobotDirection == Direction.EAST) {
                    // Already facing correct direction, do nothing
                } else if (currentRobotDirection == Direction.SOUTH) {
                    // Send one 'COUNTERCLOCKWISE' message so robot faces EAST/RIGHT
                    sessionRegistry.broadcastMessage(ServerMessageFactory.
                            createPlayerTurningMessage(e.clientID, Orientation.COUNTERCLOCKWISE));
                } else if (currentRobotDirection == Direction.WEST) {
                    // Send two 'COUNTERCLOCKWISE' messages so robot faces EAST/RIGHT
                    sessionRegistry.broadcastMessage(ServerMessageFactory.
                            createPlayerTurningMessage(e.clientID, Orientation.COUNTERCLOCKWISE));
                    sessionRegistry.broadcastMessage(ServerMessageFactory.
                            createPlayerTurningMessage(e.clientID, Orientation.COUNTERCLOCKWISE));
                }
            }
            case Orientation.BOTTOM -> {
                if (currentRobotDirection == Direction.NORTH) {
                    // Send two 'COUNTERCLOCKWISE' messages so robot faces SOUTH/BOTTOM
                    sessionRegistry.broadcastMessage(ServerMessageFactory.
                            createPlayerTurningMessage(e.clientID, Orientation.COUNTERCLOCKWISE));
                    sessionRegistry.broadcastMessage(ServerMessageFactory.
                            createPlayerTurningMessage(e.clientID, Orientation.COUNTERCLOCKWISE));
                } else if (currentRobotDirection == Direction.EAST) {
                    // Send one 'CLOCKWISE' message so robot faces SOUTH/BOTTOM
                    sessionRegistry.broadcastMessage(ServerMessageFactory.
                            createPlayerTurningMessage(e.clientID, Orientation.CLOCKWISE));
                } else if (currentRobotDirection == Direction.SOUTH) {
                    // Already facing correct direction, do nothing
                } else if (currentRobotDirection == Direction.WEST) {
                    // Send one 'COUNTERCLOCKWISE' message so robot faces SOUTH/BOTTOM
                    sessionRegistry.broadcastMessage(ServerMessageFactory.
                            createPlayerTurningMessage(e.clientID, Orientation.COUNTERCLOCKWISE));
                }
            }
            case Orientation.LEFT -> {
                if (currentRobotDirection == Direction.NORTH) {
                    // Send one 'COUNTERCLOCKWISE' message so robot faces WEST/LEFT
                    sessionRegistry.broadcastMessage(ServerMessageFactory.
                            createPlayerTurningMessage(e.clientID, Orientation.COUNTERCLOCKWISE));
                } else if (currentRobotDirection == Direction.EAST) {
                    // Send two 'COUNTERCLOCKWISE' messages so robot faces WEST/LEFT
                    sessionRegistry.broadcastMessage(ServerMessageFactory.
                            createPlayerTurningMessage(e.clientID, Orientation.COUNTERCLOCKWISE));
                    sessionRegistry.broadcastMessage(ServerMessageFactory.
                            createPlayerTurningMessage(e.clientID, Orientation.COUNTERCLOCKWISE));
                } else if (currentRobotDirection == Direction.SOUTH) {
                    // Send one 'CLOCKWISE' message so robot faces WEST/LEFT
                    sessionRegistry.broadcastMessage(ServerMessageFactory.
                            createPlayerTurningMessage(e.clientID, Orientation.CLOCKWISE));
                } else if (currentRobotDirection == Direction.WEST) {
                    // Already facing correct direction, do nothing
                }
            }
        }

        player.getRobot().setDirection(Robot.orientationToDirection(e.orientation));
    }

    /**
     * Destroys the robot and moves it to restart position, send direction message
     *
     * @param player  The player who gets destroyed
     *
     * , Pit
     */
    public void destroyRobot(Player player) {

        // End Round for Player: Delete everything in his Register
        Map<Integer, Card> toDiscardedCards = player.getDeck().getRegister();
        player.getDeck().getDiscardPile().addAll(toDiscardedCards.values());
        toDiscardedCards.clear();

        //Only 1 rebootPosition exists in our maps
        Position rebootPosition = Arrays.stream(board.getRebootTiles())
                .map(Tile::getPosition).toList().getFirst();

        //If a roboter is already at the checkPoint Position move by 1 field in direction of Checkpoint
        players.forEach(p -> {
            if (p.getRobot().getPosition() == rebootPosition) {
                moveRobot(p, 1, RestartPoint.getDirection());
            }
        });

        // Reboot message has to be sent first
        sessionRegistry.broadcastMessage(
                ServerMessageFactory.createRebootMessage(player.getClientID()));

        // Send player turning message afterward
        // Determine based on current robot direction how many rotations are needed so it faces NORTH (default reboot direction)
        switch (player.getRobot().getDirection()) {
            case NORTH -> {
                // Robot is already facing the correct reboot direction (NORTH), do nothing
            }
            case EAST -> {
                // Send one 'COUNTERCLOCKWISE' message so robot faces NORTH
                sessionRegistry.broadcastMessage(
                        ServerMessageFactory.createPlayerTurningMessage(player.getClientID(),
                                Orientation.COUNTERCLOCKWISE));
            }
            case SOUTH -> {
                // Send two 'COUNTERCLOCKWISE' messages so robot faces NORTH
                sessionRegistry.broadcastMessage(
                        ServerMessageFactory.createPlayerTurningMessage(player.getClientID(),
                                Orientation.COUNTERCLOCKWISE));
                sessionRegistry.broadcastMessage(
                        ServerMessageFactory.createPlayerTurningMessage(player.getClientID(),
                                Orientation.COUNTERCLOCKWISE));
            }
            case WEST -> {
                // Send one 'CLOCKWISE' message so robot faces NORTH
                sessionRegistry.broadcastMessage(
                        ServerMessageFactory.createPlayerTurningMessage(player.getClientID(), Orientation.CLOCKWISE));
            }
        }

        // Send movement message last
        player.getRobot().reboot(rebootPosition);
        sessionRegistry.broadcastMessage(
                ServerMessageFactory.createMovementMessage(player.getClientID(), rebootPosition.x(), rebootPosition.y()));

    }

    /**
     * Moves the robot by a specified amount in a given direction.
     * If the direction is null, it uses the robot's current direction.
     *
     * @param player    The player whose robot is being moved.
     * @param amount    The number of fields to move the robot.
     * @param direction The direction to move the robot in. If null, uses the robot's current direction.
     *
     * @return The total number of fields moved.
     */
    public synchronized int moveRobot(Player player, int amount, Direction direction) {
        int fieldsMoved = 0;
        for (int i = 0; i < amount; i++) {
            moveRobotResult result = moveRobot(player, direction);
            fieldsMoved += result.fieldsMoved;
            if (result.destroyed) {
                return fieldsMoved;
            }
            Sleep.synchronousSleep(500);
        }
        return fieldsMoved;
    }

    private record moveRobotResult(int fieldsMoved, boolean destroyed) {}

    /**
     * Moves the robot by a specified amount in a given direction.
     * If the direction is null, it uses the robot's current direction.
     *
     * @param player    The player whose robot is being moved.
     * @param direction The direction to move the robot in. If null, uses the robot's current direction.
        * @return A moveRobotResult containing the number of fields moved and whether the robot was destroyed.
     */
    private moveRobotResult moveRobot(Player player, Direction direction) {
        Robot robot = player.getRobot();
        Direction moveDirection = direction != null ? direction : robot.getDirection();
        Position currentPos = robot.getPosition();
        int fieldsMoved = 0;

        for (int step = 0; step < 1; step++) {
            // Calculate next position
            Position nextPos = new Position(
                    currentPos.x() + moveDirection.getBasis().x(),
                    currentPos.y() + moveDirection.getBasis().y()
            );

            // Check board boundaries first to prevent array out of bounds
            if (nextPos.x() >= board.getGrid().length || nextPos.x() < 0 ||
                    nextPos.y() >= board.getGrid()[0].length || nextPos.y() < 0) {

                // Mark current position as empty before destroying robot
                board.getGrid()[currentPos.x()][currentPos.y()].setRobot(null);
                destroyRobot(player);
                return new moveRobotResult(fieldsMoved, true); // Stop movement immediately
            }

            // Check if movement is possible
            Robot.CollisionResult collision = robot.checkCollision(board, currentPos, nextPos, moveDirection);

            // Handle special collision cases before updating the board
            if (collision.reason.equals("Board boundary")) {
                board.getGrid()[currentPos.x()][currentPos.y()].setRobot(null);
                destroyRobot(player);
                return new moveRobotResult(fieldsMoved, true); // Stop movement immediately
            }

            // Handle normal blocked movement
            if (collision.blocked) {
                logger.info("Movement blocked: " + collision.reason + " at step " + (step + 1));
                break;
            }

            // Handle robot pushing before updating positions
            if (collision.robotAtTarget != null) {

                logger.info("Collision detected");
                boolean pushSuccess = pushRobot(collision.robotAtTarget, moveDirection, player);

                if (!pushSuccess) {
                    logger.error("Push failed in direction: " + moveDirection);
                    break;
                }
            }

            // Update board state ONLY after all checks have passed
            board.getGrid()[nextPos.x()][nextPos.y()].setRobot(robot);
            board.getGrid()[currentPos.x()][currentPos.y()].setRobot(null);

            // Handle dangerous tiles after moving
            if (collision.reason.equals("Dangerous ground element")) {
                destroyRobot(player);
                return new moveRobotResult(fieldsMoved, true);
            }

            currentPos = nextPos;
            fieldsMoved++;

        }

        // Update robot position
        robot.setPosition(currentPos);

        sessionRegistry.broadcastMessage(
                ServerMessageFactory.createMovementMessage(player.getClientID(), robot.getPosition().x(), robot.getPosition().y()));

        return new moveRobotResult(fieldsMoved, false);
    }

    /**
     * Attempts to push a robot in the specified direction
     */
    private boolean pushRobot(Robot robotToPush, Direction pushDirection, Player pushingPlayer) {
        // 1. Get the player who owns the pushed robot
        Player pushedPlayer = findPlayerByRobot(robotToPush);
        if (pushedPlayer == null) {
            return false;
        }

        // 2. Temporarily set the pushing player as active for move validation
        Player originalActivePlayer = this.currentActivePlayer;
        this.currentActivePlayer = pushingPlayer;

        try {
            // 3. Attempt to move the pushed robot 1 space
            int moved = moveRobot(pushedPlayer, 1, pushDirection);

            // 4. Restore original active player
            this.currentActivePlayer = originalActivePlayer;

            if (moved > 0) {
                // Successful push
                return true;
            } else {
                // Push blocked
                return false;
            }
        } catch (Exception e) {
            this.currentActivePlayer = originalActivePlayer;
            logger.error("Error during push: " + e.getMessage());
            return false;
        }
    }

    private Player findPlayerByRobot(Robot robot) {
        for (Player player : players) {
            if (player.getRobot() == robot) {
                return player;
            }
        }
        return null;
    }

    /**
     * Rotates the robot clockwise
     *
     *
     * 
     */
    public void rotateClockwise(Player player, int numberOfTurns) {

        Direction direction = player.getRobot().getDirection();

        for (int i = 0; i < numberOfTurns; i++) {
            direction = direction.rotate(Orientation.CLOCKWISE);
            player.getRobot().setDirection(direction);

            sessionRegistry.broadcastMessage(
                    ServerMessageFactory.createPlayerTurningMessage(player.getClientID(), Orientation.CLOCKWISE));
        }

    }

    /**
     * Rotates the Robot Clockwise
     * If the direction is null, it uses the robot's current direction.
     *
     * @param player        The player who turns
     * @param numberOfTurns How often the robot is turning
     *
     * , TurnLeft
     */
    public void rotateCounterClockwise(Player player, int numberOfTurns) {

        Direction direction = player.getRobot().getDirection();

        for (int i = 0; i < numberOfTurns; i++) {
            direction = direction.rotate(Orientation.COUNTERCLOCKWISE);
            player.getRobot().setDirection(direction);

            sessionRegistry.broadcastMessage(
                    ServerMessageFactory.createPlayerTurningMessage(player.getClientID(), Orientation.COUNTERCLOCKWISE));
        }


    }

    private Player getPlayer(int clientID) {
        return players.stream()
                .filter(p -> p.getClientID() == clientID)
                .findFirst()
                .orElse(null);
    }

    /**
     * Checks if only one player remains active in the game and handles win condition
     */
    public void checkSinglePlayerWin() {
        if (players.size() <= 1) {
            if (!players.isEmpty()) {
                logger.info("Only one player remaining in the game, automatically declaring them as the winner.");
                // Single player remaining - they win!
                Player winner = players.get(0);
                sessionRegistry.broadcastMessage(
                        ServerMessageFactory.createGameFinishedMessage(
                                winner.getClientID()));
            }
            // Reset the game after a short delay
            logger.info("Due to the lack of sufficient players, resetting the game.");
            resetGame();
        }
    }

    /**
     * Resets the game to initial state
     */
    private void resetGame() {
        logger.info("Resetting game...");

        // Clear all players
        players.clear();

        // Reset game state to lobby
        gameState = GameState.LOBBY_PHASE;

        // Reset other game variables
        selectedMap = null;
        board = null;
        checkpointsOnMap = 0;
        firstReadyPlayerId = null;
        currentRegister = 0;
        activeCards.clear();
        currentActivePlayer = null;
        executedCardsHistory.clear();

        // Stop any running timers
        synchronized (timerLock) {
            timerRunning.set(false);
        }

        // Notify lobby to reset itself
        if (onReset != null) {
            onReset.run();
        }

        logger.info("Game has been reset to lobby phase.");
    }



    /**
     * Removes a player from the game when they disconnect
     */
    public void removePlayer(int clientID) {
        Player playerToRemove = getPlayer(clientID);
        if (playerToRemove != null) {
            players.remove(playerToRemove);
            logger.info("Player " + playerToRemove.getName() + " has been removed from the game.");

            // Check if only one player remains
            checkSinglePlayerWin();
        }
    }

    private void sendError(int clientID, String message) {
        sessionRegistry.getSession(clientID).sendMessage(
                ServerMessageFactory.createErrorMessage(message)
        );
    }

    private enum GameState {
        LOBBY_PHASE,
        SETUP_PHASE,
        PROGRAMMING_PHASE,
        ACTIVATION_PHASE,
        // Future Implementation:
        UPGRADE_PHASE
    }

    public interface GameEvent {
    }

    public record PlayerAddedEvent(int clientID, String name) implements GameEvent {
    }

    public record SetStartingPointEvent(int clientID, int x, int y) implements GameEvent {
    }

    public record MapSelectedEvent(int clientID, MapType map) implements GameEvent {
    }

    public record gameStartetEvent() implements GameEvent {
    }

    public record PlayCardEvent(int clientID, CardType card, Integer register) implements GameEvent {
    }

    public record ExecuteCardEvent(int clientID, CardType card, Integer register) implements GameEvent {
    }

    public record SelectedDamageEvent(int clientID, List<CardType> cards) implements GameEvent {
    }

    public record RebootDirectionEvent(int clientID, Orientation orientation) implements GameEvent {
    }

    public record PickDamageEvent(int clientID, List<CardType> selectedPiles) implements GameEvent {
    }

}

