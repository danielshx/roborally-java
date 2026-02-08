package de.lmu.roborally.client;

import de.lmu.roborally.ai.AIClientMessageDispatcher;
import de.lmu.roborally.client.lib.GameStage;
import de.lmu.roborally.client.lib.ObservableValue.ObservableList;
import de.lmu.roborally.client.lib.ObservableValue.ObservableMap;
import de.lmu.roborally.client.lib.ObservableValue.ObservableValue;
import de.lmu.roborally.common.types.Direction;
import de.lmu.roborally.common.types.Position;
import de.lmu.roborally.game.Robot;
import de.lmu.roborally.game.board.Board;
import de.lmu.roborally.network.client.ClientNetworkService;
import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.Message;
import de.lmu.roborally.network.message.MessageType;
import de.lmu.roborally.network.message.map.Orientation;
import de.lmu.roborally.network.message.payload.Payload;
import de.lmu.roborally.network.message.payload.card.PlayCardPayload;
import de.lmu.roborally.network.message.payload.chat.ReceivedChatPayload;
import de.lmu.roborally.network.message.payload.chat.SendChatPayload;
import de.lmu.roborally.network.message.payload.connection.HelloServerPayload;
import de.lmu.roborally.network.message.payload.lobby.MapSelectedPayload;
import de.lmu.roborally.network.message.payload.lobby.PlayerValuesPayload;
import de.lmu.roborally.network.message.payload.lobby.SetStatusPayload;
import de.lmu.roborally.network.message.payload.move.phase.programming.SelectedCardPayload;
import de.lmu.roborally.network.message.payload.move.phase.programming.SelectionFinishedPayload;
import de.lmu.roborally.network.message.payload.move.phase.setup.SetStartingPointPayload;
import de.lmu.roborally.network.message.payload.other.RebootDirectionPayload;
import de.lmu.roborally.network.message.payload.other.SelectedDamagePayload;
import de.lmu.roborally.network.message.payload.special.ConnectionUpdatePayload;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

/**
 * ClientGameModel is the only class that should interact with the game / server / chat.
 * All the needed logic should be implemented here.
 */
public class ClientGameModel {
    private static final Logger logger = LogManager.getLogger(ClientGameModel.class);
    /**
     * The network service used to communicate with the server.
     * <p>
     * This is used to send and receive messages from the server.
     */
    public final ClientNetworkService clientNetworkService;

    /**
     * List of chat messages.
     * <p>
     * This is used to display chat messages in the UI.
     */
    public final ObservableList<Payload> messages = new ObservableList<>();

    /**
     * The current {@link Board} of the game.
     * <p>
     * This is set by the server when the game starts and should not be modified directly.
     */
    public final ObservableValue<Board> board = new ObservableValue<>(null);


    /**
     * Current view of the game
     */
    public final ObservableValue<GameStage> viewStage = new ObservableValue<>(GameStage.Connect);

    /**
     * This should be removed with {@link de.lmu.roborally.client.ClientGameModel#username} since there is
     * no validation if the server accepted this value
     * <p>
     * Instead use {@link de.lmu.roborally.client.ClientGameModel#players} to lookup the local username
     * based on {@link de.lmu.roborally.client.ClientGameModel#playerID}
     */
    public final ObservableValue<String> username = new ObservableValue<>(null);

    /**
     * This should be removed with {@link de.lmu.roborally.client.ClientGameModel#username} since there is
     * no validation if the server accepted this value
     * <p>
     * Instead use {@link de.lmu.roborally.client.ClientGameModel#players} to lookup the local username
     * based on {@link de.lmu.roborally.client.ClientGameModel#playerID}
     */
    public final ObservableValue<String> selectedRobot = new ObservableValue<>(null);

    /**
     * List of available maps
     */
    public final ObservableList<String> availableMaps = new ObservableList<>();

    /**
     * If the player is ready to start the game
     */
    public final ObservableMap<Integer, Boolean> isReady = new ObservableMap<>();

    /**
     * If the player is connected to the server or not
     */
    public final ObservableValue<Boolean> isConnected = new ObservableValue<>(false);

    /**
     * If the player is an AI or not
     * <p>
     * In the gui client this is always false
     */
    public final ObservableValue<Boolean> isAI = new ObservableValue<>(false);

    /**
     * Current checkpoint count of the player
     */
    public final ObservableValue<Integer> checkpointCount = new ObservableValue<>(0);

    /**
     * Current energy cubes of the player
     */
    public final ObservableValue<Integer> energyCubes = new ObservableValue<>(0);

    /**
     * ID of this client
     */
    public final ObservableValue<Integer> playerID = new ObservableValue<>(null);

    /**
     * Map of player IDs to player names
     */
    public final ObservableMap<Integer, String> players = new ObservableMap<>();

    /**
     * Current active phase of the game
     */
    public final ObservableValue<Integer> activePhase = new ObservableValue<>(null);

    /**
     * Map of User IDs to robots on the board
     */
    public final ObservableMap<Integer, Robot> robots = new ObservableMap<>();

    /**
     * Hand of the player
     */
    public final ObservableList<CardType> hand = new ObservableList<>();

    /**
     * Hand size of other players
     */
    public final ObservableMap<Integer, Integer> otherHandSizes = new ObservableMap<>();

    /**
     * Whose turn it is currently
     */
    public final ObservableValue<Integer> currentPlayer = new ObservableValue<>(null);

    /**
     * If it is our turn
     */
    public final ObservableValue<Boolean> ourTurn = new ObservableValue<>(false);

    /**
     * If the game has ended, will be populated by the id of the winner
     */
    public final ObservableValue<Integer> gameWonBy = new ObservableValue<>();

    /**
     * Player's programming registers
     */
    public final ObservableMap<Integer, CardType> registers = new ObservableMap<>();

    /**
     * Active registers of all players in the current round
     */
    public final ObservableMap<Integer, CardType> activeRegisters = new ObservableMap<>();

    /**
     * Current damage cards of the player
     */
    public final ObservableList<CardType> damageCards = new ObservableList<>();

    /**
     * Discard stack of the player
     */
    public final ObservableList<CardType> discardStack = new ObservableList<>();

    public final ObservableList<CardType> playedCards = new ObservableList<>();

    public final ObservableMap<Integer, Position> startingPositions = new ObservableMap<>();

    public final ObservableValue<Integer> countdown = new ObservableValue<>(0);

    /**
     * Whether the start position selection interface should be shown
     */
    public final ObservableValue<Boolean> showStartPositionSelection = new ObservableValue<>(false);

    /**
     * Whether the card selection interface should be shown
     */
    public final ObservableValue<Boolean> showCardSelection = new ObservableValue<>(false);

    /**
     * Whether the damage card selection interface should be shown
     */
    public final ObservableValue<Boolean> showDamageCardSelection = new ObservableValue<>(false);

    /**
     * The available damage card piles to choose from.
     */
    public final ObservableList<CardType> damageCardPiles = new ObservableList<>();

    /**
     * The number of damage cards to select.
     */
    public final ObservableValue<Integer> damageCardsToSelect = new ObservableValue<>(0);

    /**
     * Whether the reboot direction selection interface should be shown
     */
    public final ObservableValue<Boolean> showRebootDirectionSelection = new ObservableValue<>(false);

    /**
     * The name of the winning player.
     */
    public final ObservableValue<String> wonByName = new ObservableValue<>(null);

    /**
     * Whether the current player is the winner.
     */
    public final ObservableValue<Boolean> isWinner = new ObservableValue<>(false);

    /**
     * Constructs a new ClientGameModel.
     * This class is responsible for managing the game state, handling messages, and updating the UI.
     */
    public ClientGameModel(ClientNetworkService clientNetworkService) {
        this.clientNetworkService = clientNetworkService;
        registerHandlers();
    }
    
    public void registerHandlers() {
        // Register listeners for changes in the client game model
        currentPlayer.onChange(id -> {
            logger.debug("On change current player: {}", id);
            ourTurn.set(id.equals(playerID.get()), true);
        });

        // Reset the countdown and registers when the active phase changes
        activePhase.onChange(() -> {
            countdown.set(30);
            registers.clear();
            activeRegisters.clear();

            // Notify the message dispatcher to check if card selection is needed
            ((RRClientMessageDispatcher) clientNetworkService.getMessageDispatcher()).checkCardSelection();
        }, 2);

        // Check if the start position selection should be shown
        activePhase.onChange(a -> ((RRClientMessageDispatcher) clientNetworkService.getMessageDispatcher()).checkIfStartPosIsNeeded());
        startingPositions.onChange(a -> ((RRClientMessageDispatcher) clientNetworkService.getMessageDispatcher()).checkIfStartPosIsNeeded());
        currentPlayer.onChange(a -> ((RRClientMessageDispatcher) clientNetworkService.getMessageDispatcher()).checkIfStartPosIsNeeded());

        // Update the wonByName and isWinner when gameWonBy changes
        gameWonBy.onChange(id -> wonByName.set(players.get(id)));
        gameWonBy.onChange(id -> isWinner.set(id != null && id.equals(playerID.get())));
    }


    /**
     * Sends a message to the server.
     *
     * @param message the content of the message
     */
    public void sendChatMessage(SendChatPayload message) {
        if (message.getTo() != -1) {
            this.messages.add(new ReceivedChatPayload(message.getMessage(), playerID.get(), message.getTo() != -1));
        }
        this.clientNetworkService.sendMessage(new Message(MessageType.SEND_CHAT, message));
    }

    /**
     * Sends a HELLO_SERVER message to the server to initiate the connection.
     *
     * @param group    The group name.
     * @param isAI     Whether the client is an AI.
     * @param protocol The protocol version.
     */
    public void sendHelloServerMessage(String group, boolean isAI, String protocol) {
        this.clientNetworkService.sendMessage(new Message(MessageType.HELLO_SERVER,
                new HelloServerPayload(group, isAI, protocol)));
    }

    /**
     * Sends the player's chosen username and robot figure to the server.
     *
     * @param username The chosen username.
     * @param robot    The chosen robot figure index.
     */
    public void sendUserValues(String username, int robot) {
        if (username == null || username.isEmpty()) {
            logger.error("Username cannot be null or empty");
            return;
        }
        // Send the user values to the server
        this.clientNetworkService.sendMessage(new Message(MessageType.PLAYER_VALUES, new PlayerValuesPayload(username, robot)));
    }

    /**
     * Sends the player's ready status to the server.
     *
     * @param status True if the player is ready, false otherwise.
     */
    public void sendReadyStatus(boolean status) {
        this.clientNetworkService.sendMessage(new Message(MessageType.SET_STATUS, new SetStatusPayload(status)));
    }

    /**
     * Sends the selected map to the server.
     *
     * @param mapSelectedPayload The payload containing the selected map.
     */
    public void sendSelectMapMessage(MapSelectedPayload mapSelectedPayload) {
        this.clientNetworkService.sendMessage(new Message(MessageType.MAP_SELECTED, mapSelectedPayload));
    }

    /**
     * Updates the position of a robot on the board.
     *
     * @param robot          The robot to move.
     * @param targetPosition The new position for the robot.
     */
    public void updateRobotPosition(Robot robot, Position targetPosition) {
        try {
            board.get().getGrid()[robot.getPosition().x()][robot.getPosition().y()].setRobot(null);
            robot.setPosition(new Position(targetPosition.x(), targetPosition.y()));
            board.get().getGrid()[targetPosition.x()][targetPosition.y()].setRobot(robot);
            board.trigger();
            messages.add(new ReceivedChatPayload(
                    String.format("Robot %s moved to position (%d, %d)", players.get(playerID.get()), targetPosition.x(), targetPosition.y()),
                    -1,
                    true
            ));
        } catch (NullPointerException e) {
            logger.error("Board or robot is null: {}", e.getMessage());
        }
    }

    /**
     * Sends the selected starting position (spawn point) to the server.
     *
     * @param x The x-coordinate of the starting position.
     * @param y The y-coordinate of the starting position.
     */
    public void sendSelectSpawnMessage(int x, int y) {
        this.clientNetworkService.sendMessage(new Message(MessageType.SET_STARTING_POINT, new SetStartingPointPayload(x, y)));
    }

    /**
     * Sends a selected card for a specific register to the server.
     *
     * @param choice   The card selected by the player.
     * @param register The register for which the card was selected.
     */
    public void sendSelectCardsMessage(CardType choice, int register) {
        if (choice == null) {
            logger.error("Card choice cannot be null");
            return;
        }
        this.clientNetworkService.sendMessage(new Message(MessageType.SELECTED_CARD, new SelectedCardPayload(choice, register)));

        this.registers.put(register, choice);

        this.messages.add(new ReceivedChatPayload(
                String.format("Selected card %s for register %d", choice, register),
                playerID.get(),
                true
        ));
    }

    /**
     * Sends a damage card selection to the server.
     *
     * @param cards the selected damage card
     */
    public void sendSelectDamageCard(List<CardType> cards) {
        if (cards == null || cards.isEmpty()) {
            logger.error("Damage card choice cannot be null or empty");
            return;
        }
        this.clientNetworkService.sendMessage(new Message(MessageType.SELECTED_DAMAGE,
                new SelectedDamagePayload(cards)));

        this.messages.add(new ReceivedChatPayload(
                String.format("Selected damage card %s", cards),
                playerID.get(),
                true
        ));
    }

    /**
     * Updates the robot direction on the board.
     *
     * @param robot    the robot to update
     * @param rotation the rotation to apply (1=90° clockwise, -1=90° counterclockwise, 2=180°)
     */
    public void updateRobotDirection(Robot robot, Orientation rotation) {
        robot.setDirection(robot.getDirection().rotate(rotation));
        board.trigger();
        this.messages.add(new ReceivedChatPayload(
                String.format("Robot %s rotated to %s", this.playerID.get(), robot.getDirection()),
                -1,
                true
        ));
    }

    /**
     * Sends the chosen reboot direction to the server.
     *
     * @param direction The direction to face after rebooting.
     */
    public void sendRebootDirection(Direction direction) {
        if (direction == null) {
            logger.error("Reboot direction cannot be null");
            return;
        }
        this.clientNetworkService.sendMessage(new Message(MessageType.REBOOT_DIRECTION, new RebootDirectionPayload(Orientation.fromDirection(direction))));
        this.messages.add(new ReceivedChatPayload(
                String.format("Rebooted robot %s to direction %s", this.playerID.get(), direction),
                playerID.get(),
                true
        ));
    }

    /**
     * Sends a request to play a specific card.
     *
     * @param cardType The card to be played.
     */
    public void sendPlayCard(CardType cardType) {
        if (cardType == null) {
            logger.error("Card type cannot be null");
            return;
        }
        this.currentPlayer.set(null);
        this.ourTurn.set(false);
        this.clientNetworkService.sendMessage(new Message(MessageType.PLAY_CARD, new PlayCardPayload(cardType)));
        this.playedCards.add(cardType);
        this.messages.add(new ReceivedChatPayload(
                String.format("Played card %s", cardType),
                playerID.get(),
                true
        ));
    }

    /**
     * Resets the game state to its initial values.
     * This is used when a new game starts or the player disconnects.
     */
    public void resetGame() {

        // resets local entries ONLY
        Integer myId = playerID.get();
        if (myId != null) {
            this.players.remove(myId);
            this.isReady.remove(myId);
            this.robots.remove(myId);
        }

        this.board.set(null);
        this.isReady.clear();
        this.checkpointCount.set(0);
        this.energyCubes.set(0);
        this.activePhase.set(null);
        this.hand.clear();
        this.otherHandSizes.clear();
        this.currentPlayer.set(null);
        this.ourTurn.set(false);
        this.registers.clear();
        this.activeRegisters.clear();
        this.damageCards.clear();
        this.discardStack.clear();
        this.playedCards.clear();
        this.startingPositions.clear();
        this.messages.clear();
        this.showDamageCardSelection.set(false);
        this.damageCardPiles.set(null);
        this.damageCardsToSelect.set(0);

        logger.info("Game reset successfully");
    }

    /**
     * Removes a player from the game model.
     * This is called when a player disconnects or is removed from the game.
     *
     * @param playerId The ID of the player to remove.
     */
    public void removePlayer(int playerId) {
        this.players.remove(playerId);
        this.isReady.remove(playerId);
        this.robots.remove(playerId);
        this.otherHandSizes.remove(playerId);
        this.registers.remove(playerId);
        this.activeRegisters.remove(playerId);

        if (playerId == playerID.get()) {
            resetGame();
            viewStage.set(GameStage.Connect);
        }
    }
    
    public void removeAllExternalHandlers() {
        // Remove all listeners from the observable values and lists
        this.messages.removeAllListeners();
        this.board.removeAllListeners();
        // this.viewStage.removeAllListeners(); // Not removed since its used for controlflow of the UI and setting other listeners

        this.username.removeAllListeners();
        this.selectedRobot.removeAllListeners();
        this.availableMaps.removeAllListeners();
        this.isReady.removeAllListeners();
        this.isConnected.removeAllListeners();
        this.isAI.removeAllListeners();
        this.checkpointCount.removeAllListeners();
        this.energyCubes.removeAllListeners();
        this.playerID.removeAllListeners();
        this.players.removeAllListeners();
        this.activePhase.removeAllListeners();
        this.robots.removeAllListeners();
        this.hand.removeAllListeners();
        this.otherHandSizes.removeAllListeners();
        this.currentPlayer.removeAllListeners();
        this.ourTurn.removeAllListeners();
        this.gameWonBy.removeAllListeners();
        this.registers.removeAllListeners();
        this.activeRegisters.removeAllListeners();
        this.damageCards.removeAllListeners();
        this.discardStack.removeAllListeners();
        this.playedCards.removeAllListeners();
        this.startingPositions.removeAllListeners();
        this.countdown.removeAllListeners();
        this.showStartPositionSelection.removeAllListeners();
        this.showRebootDirectionSelection.removeAllListeners();
        this.showCardSelection.removeAllListeners();
        this.showDamageCardSelection.removeAllListeners();
        this.damageCardPiles.removeAllListeners();
        this.damageCardsToSelect.removeAllListeners();
        this.wonByName.removeAllListeners();
        this.isWinner.removeAllListeners();
        
        registerHandlers();
    }
}
