package de.lmu.roborally.network.server;

import de.lmu.roborally.game.Game;
import de.lmu.roborally.network.client.ServerListener;
import de.lmu.roborally.network.message.*;
import de.lmu.roborally.network.message.factory.ServerMessageFactory;
import de.lmu.roborally.network.message.payload.Payload;
import de.lmu.roborally.network.message.payload.card.PlayCardPayload;
import de.lmu.roborally.network.message.payload.chat.SendChatPayload;
import de.lmu.roborally.network.message.payload.lobby.MapSelectedPayload;
import de.lmu.roborally.network.message.payload.lobby.PlayerValuesPayload;
import de.lmu.roborally.network.message.payload.lobby.SetStatusPayload;
import de.lmu.roborally.network.message.payload.move.phase.programming.SelectedCardPayload;
import de.lmu.roborally.network.message.payload.move.phase.setup.SetStartingPointPayload;
import de.lmu.roborally.network.message.payload.other.RebootDirectionPayload;
import de.lmu.roborally.network.message.payload.other.SelectedDamagePayload;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Dispatches incoming messages from clients to the appropriate message handlers.
 * <p>
 * This class is responsible for dispatching server messages received by {@link ClientHandler} and routing them to
 * the correct handling logic.
 *
 * @see Message
 * */
public class ServerMessageDispatcher {

    private static final Logger logger = LogManager.getLogger(ServerMessageDispatcher.class);
    private final Map<MessageType, Consumer<MessageContext>> messageHandlers;
    private final SessionRegistry sessionRegistry;
    private final Lobby lobby;
    private final Game game;

    public ServerMessageDispatcher(SessionRegistry sessionRegistry, Lobby lobby, Game game) {
        this.messageHandlers = new EnumMap<>(MessageType.class);
        this.sessionRegistry = sessionRegistry;
        this.lobby = lobby;
        this.game = game;
        logger.info("Message dispatcher initialized. Registering handlers...");
        registerHandlers();

    }

    /**
     * Registers a handler for a specific {@link MessageType} with the dispatcher.
     * <p>
     * This method allows the dispatcher to allow type-safe message handling by associating a message type with both
     * a target {@link Payload} class and a corresponding handler.
     * @param <T> the type of the payload object
     * @param type the type of the message to process
     * @param payloadType the class name of the expected payload type
     * @param handler a consumer that will process the received client message
     * */
    private <T extends Payload> void registerHandler(MessageType type, Class<T> payloadType,
                                                     BiConsumer<Integer, T> handler) {

        Consumer<MessageContext> wrapper = (messageContext) -> {
            Payload payload = messageContext.message().messageBody();

            if (payloadType.isInstance(payload)) {
                T typedPayload = payloadType.cast(payload);
                handler.accept(messageContext.senderID(), typedPayload);
            } else {
                logger.error("Mismatched payload for message type '{}' from client {}. Expected '{}' but got '{}'.",
                        type, messageContext.senderID(), payloadType.getSimpleName(), payload.getClass().getSimpleName());
            }
        };

        messageHandlers.put(type, wrapper);
        logger.debug("Registered handler for message type: {}", type);
    }

    /**
     * Registers all message handlers supported on the server side.
     * <p>
     * This message centralizes the handler configuration to keep the dispatcher setup clean and maintainable.
     * */
    private void registerHandlers() {

        // HELLO_SERVER type is handled in ClientHandler

        registerHandler(MessageType.PLAYER_VALUES, PlayerValuesPayload.class, (senderID, payload) -> {

            // Check if lobby is full
            if (lobby.getCurrentPlayerAmount() >= lobby.getMaxPlayer()) {
                sessionRegistry.getSession(senderID).sendMessage(ServerMessageFactory.
                        createErrorMessage("Unable to join as the lobby is full."));
                return;
            }

            // Check if game has already started
            if (lobby.getCurrentState() == Lobby.State.CLOSED) {
                sessionRegistry.getSession(senderID).sendMessage(ServerMessageFactory.
                        createErrorMessage("Unable to join lobby as the game has already started."));
                return;
            }

            // Configure and add player to lobby
            String username = payload.getName();
            int figure = payload.getFigure();
            ClientSession session = sessionRegistry.getSession(senderID);
            boolean isAI = session.isAI();

            boolean addPlayerSuccess = lobby.addPlayer(senderID, username, figure, isAI);

            if (addPlayerSuccess) {
                // AI is always ready, so immediately set status to ready once added to lobby
                if (isAI) {
                    lobby.playerReady(senderID);
                }
                // Notify all players of new lobby state
                lobby.sendLobbyStateToNewPlayer(senderID);
                lobby.sendNewPlayerToOtherPlayers(senderID);

                // Check if Players are all AI
                if (lobby.allPlayersAI() && lobby.allPlayersReady()) {
                    // Select random map
                    MapType randomSelectedMap = lobby.selectRandomMap();
                    lobby.setCurrentChosenMap(randomSelectedMap);
                    sessionRegistry.broadcastMessage(ServerMessageFactory.
                            createMapSelectedMessage(randomSelectedMap));
                    Game.MapSelectedEvent event = new Game.MapSelectedEvent(senderID, randomSelectedMap);
                    game.submitEvent(event);

                    lobby.startGame();
                    return;
                }

                // Check if all players are ready and a map has been chosen
                if (lobby.allPlayersReady() && lobby.getCurrentChosenMap() != null) {
                    // Pass chosen map to game
                    MapType selectedMap = lobby.getCurrentChosenMap();
                    Game.MapSelectedEvent event = new Game.MapSelectedEvent(senderID, selectedMap);
                    game.submitEvent(event);

                    lobby.startGame();
                }
            } else {
                sessionRegistry.getSession(senderID).sendMessage(ServerMessageFactory.
                        createErrorMessage("Figure has already been taken. Please choose another one."));
            }
        });

        registerHandler(MessageType.SET_STATUS, SetStatusPayload.class, (senderID, payload) -> {
            boolean payloadReadyValue = payload.isReady();
            logger.debug("Received ready value {} from client {}.", payloadReadyValue, senderID);

            // Check if sender is AI
            if (sessionRegistry.getSession(senderID).isAI()) {
                // AI is always ready, so ignore message
                return;
            }

            // Check if sender already joined the lobby and is therefore eligible to set ready status
            if (!lobby.playerExists(senderID)) {
                sessionRegistry.getSession(senderID).sendMessage(ServerMessageFactory.
                        createErrorMessage("Cannot set ready status without choosing username and figure first."));
                return;
            }

            if (payloadReadyValue) {
                boolean setReadySuccess = lobby.playerReady(senderID);
                if (setReadySuccess) {
                    sessionRegistry.broadcastMessage(ServerMessageFactory.createPlayerStatusMessage(senderID, true));

                    // Check if player is first to ready up
                    if (lobby.getCurrentMapChooser() != null && lobby.getCurrentMapChooser().equals(senderID)) {
                        // Let player know that they choose the map
                        sessionRegistry.getSession(lobby.getCurrentMapChooser()).sendMessage(ServerMessageFactory.
                                createSelectMapMessage(lobby.getAvailableMaps()));
                    }

                    // Check if all players are ready and a map has been chosen
                    if (lobby.allPlayersReady() && lobby.getCurrentChosenMap() != null) {
                        // Pass chosen map to game
                        MapType selectedMap = lobby.getCurrentChosenMap();
                        Game.MapSelectedEvent event = new Game.MapSelectedEvent(senderID, selectedMap);
                        game.submitEvent(event);

                        lobby.startGame();
                    }
                } else {
                    sessionRegistry.getSession(senderID).sendMessage(ServerMessageFactory.
                            createErrorMessage("Could not set status to ready."));
                }
            } else {
                boolean setUnreadySuccess = lobby.playerUnready(senderID);
                if (setUnreadySuccess) {
                    sessionRegistry.broadcastMessage(ServerMessageFactory.createPlayerStatusMessage(senderID, false));

                    // Check if there is another player who readied up after
                    if (lobby.getCurrentMapChooser() != null) {
                        sessionRegistry.getSession(lobby.getCurrentMapChooser()).
                                sendMessage(ServerMessageFactory.createSelectMapMessage(lobby.getAvailableMaps()));
                    }
                } else {
                    sessionRegistry.getSession(senderID).sendMessage(ServerMessageFactory.
                            createErrorMessage("Could not set status to unready."));
                }
            }
        });

        registerHandler(MessageType.MAP_SELECTED, MapSelectedPayload.class, (senderID, payload) -> {
            if (Objects.equals(lobby.getCurrentMapChooser(), senderID)) {
                lobby.setCurrentChosenMap(payload.getMap());
                sessionRegistry.broadcastMessage(ServerMessageFactory.createMapSelectedMessage(lobby.getCurrentChosenMap()));

                if (lobby.allPlayersReady()) {
                    logger.info("All players are ready and a map has been chosen. Starting game...");
                    // Pass chosen map to game
                    MapType selectedMap = lobby.getCurrentChosenMap();
                    Game.MapSelectedEvent event = new Game.MapSelectedEvent(senderID, selectedMap);
                    game.submitEvent(event);

                    lobby.startGame();
                } else {
                    logger.info("Map selected by player {}: {}", senderID, payload.getMap());
                }
            } else {
                sessionRegistry.getSession(senderID).sendMessage(ServerMessageFactory.
                        createErrorMessage("You are not allowed to choose the map."));
            }
        });

        registerHandler(MessageType.SEND_CHAT, SendChatPayload.class, (senderID, payload) -> {
            if (payload.getTo() == -1) {
                sessionRegistry.broadcastMessage(ServerMessageFactory.
                        createReceivedChatMessage(payload.getMessage(), senderID, false));
            } else {
                sessionRegistry.getSession(payload.getTo()).sendMessage(ServerMessageFactory.
                        createReceivedChatMessage(payload.getMessage(), senderID, true));
            }
        });

        registerHandler(MessageType.PLAY_CARD, PlayCardPayload.class, (senderID, payload) -> {
            Game.ExecuteCardEvent event = new Game.ExecuteCardEvent(senderID, null, 0);
            game.submitEvent(event);
        });

        registerHandler(MessageType.SET_STARTING_POINT, SetStartingPointPayload.class, (senderID, payload) -> {
            int xPosition = payload.getX();
            int yPosition = payload.getY();
            Game.SetStartingPointEvent event = new Game.SetStartingPointEvent(senderID, xPosition, yPosition);
            game.submitEvent(event);
        });

        registerHandler(MessageType.SELECTED_CARD, SelectedCardPayload.class, (senderID, payload) -> {
            CardType card = payload.getCard();
            int register = payload.getRegister();
            Game.PlayCardEvent event = new Game.PlayCardEvent(senderID, card, register);
            game.submitEvent(event);
        });

        registerHandler(MessageType.SELECTED_DAMAGE, SelectedDamagePayload.class, (senderID, payload) -> {
            List<CardType> selectedDamageCards = payload.getCards();
            Game.SelectedDamageEvent event = new Game.SelectedDamageEvent(senderID, selectedDamageCards);
            game.submitEvent(event);
        });

        registerHandler(MessageType.REBOOT_DIRECTION, RebootDirectionPayload.class, (senderID, payload) -> {
            Game.RebootDirectionEvent event = new Game.RebootDirectionEvent(senderID, payload.getDirection());
            game.submitEvent(event);
        });
    }

    /**
     * Dispatches a received client message to the corresponding handler based on its {@link MessageType}.
     *
     * @param messageContext the message context to dispatch
     *
     * @see MessageContext
     * */
    public void dispatch(MessageContext messageContext) {
        if (messageContext == null) {
            logger.warn("A null message context was dispatched. Message will be ignored.");
            return;
        }

        MessageType type = messageContext.message().messageType();
        logger.info("Dispatching message of type '{}' sent by client {}...", type, messageContext.senderID());
        Consumer<MessageContext> handler = messageHandlers.get(type);

        if (handler != null) {
            logger.debug("Found handler for message type '{}'. Invoking now...", type);
            handler.accept(messageContext);
        } else {
            logger.warn("No handler registered for message type '{}'. Message sent by client {} will be ignored.",
                    type, messageContext.senderID());
        }
    }
}
