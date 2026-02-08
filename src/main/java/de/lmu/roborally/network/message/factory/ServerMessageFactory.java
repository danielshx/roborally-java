package de.lmu.roborally.network.message.factory;

import de.lmu.roborally.game.board.MapFactory;
import de.lmu.roborally.network.message.*;
import de.lmu.roborally.network.message.map.Field;
import de.lmu.roborally.network.message.map.Orientation;
import de.lmu.roborally.network.message.payload.card.CardPlayedPayload;
import de.lmu.roborally.network.message.payload.chat.ReceivedChatPayload;
import de.lmu.roborally.network.message.payload.connection.AlivePayload;
import de.lmu.roborally.network.message.payload.connection.HelloClientPayload;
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

import java.util.List;

/**
 * Contains factory methods used for creating {@link Message} that are created server side and sent to the client.
 * */
public class ServerMessageFactory {

    // Connection Setup Messages (Protocol Section 2)

    public static Message createHelloClientMessage(String protocol) {
        return new Message(MessageType.HELLO_CLIENT, new HelloClientPayload(protocol));
    }

    public static Message createAliveMessage() {
        return new Message(MessageType.ALIVE, new AlivePayload());
    }

    public static Message createWelcomeMessage(int clientID) {
        return new Message(MessageType.WELCOME, new WelcomePayload(clientID));
    }

    // Lobby Messages (Protocol Section 3)

    public static Message createPlayerAddedMessage(int clientID, String name, int figure) {
        return new Message(MessageType.PLAYER_ADDED, new PlayerAddedPayload(clientID, name, figure));
    }

    public static Message createPlayerStatusMessage(int clientID, boolean ready) {
        return new Message(MessageType.PLAYER_STATUS, new PlayerStatusPayload(clientID, ready));
    }

    public static Message createSelectMapMessage(List<String> availableMaps) {
        return new Message(MessageType.SELECT_MAP, new SelectMapPayload(availableMaps));
    }

    public static Message createMapSelectedMessage(MapType map) {
        return new Message(MessageType.MAP_SELECTED, new MapSelectedPayload(map));
    }

    public static Message createGameStartedMessage(int energy, MapType mapType) {
        Field[][][] map = MapFactory.createMap(mapType);
        return new Message(MessageType.GAME_STARTED, new GameStartedPayload(energy, map));
    }

    // Chat Messages (Protocol Section 4)

    public static Message createReceivedChatMessage(String message, int from, boolean isPrivate) {
        return new Message(MessageType.RECEIVED_CHAT, new ReceivedChatPayload(message, from, isPrivate));
    }

    // Special Messages (Protocol Section 5)

    public static Message createErrorMessage(String error) {
        return new Message(MessageType.ERROR, new ErrorPayload(error));
    }

    public static Message createConnectionUpdate(int clientID, boolean isConnected, String action) {
        return new Message(MessageType.CONNECTION_UPDATE, new ConnectionUpdatePayload(clientID, isConnected, action));
    }

    // Playing Cards (Protocol Section 6)

    public static Message createCardPlayedMessage(int clientID, CardType card) {
        return new Message(MessageType.CARD_PLAYED, new CardPlayedPayload(clientID, card));
    }

    // Handle Move (Protocol Section 7)

    public static Message createCurrentPlayerMessage(int clientID) {
        return new Message(MessageType.CURRENT_PLAYER, new CurrentPlayerPayload(clientID));
    }

    public static Message createActivePhaseMessage(int phase) {
        return new Message(MessageType.ACTIVE_PHASE, new ActivePhasePayload(phase));
    }

    // Setup Phase (Protocol Section 7.1)

    public static Message createStartingPointTakenMessage(int x, int y, Orientation direction, int clientID) {
        return new Message(MessageType.STARTING_POINT_TAKEN, new StartingPointTakenPayload(x, y, direction, clientID));
    }

    // Upgrade Phase (Protocol Section 7.2)

    // Programming Phase (Protocol Section 7.3)

    public static Message createYourCardsMessage(List<CardType> cardsInHand) {
        return new Message(MessageType.YOUR_CARDS, new YourCardsPayload(cardsInHand));
    }

    public static Message createNotYourCardsMessage(int clientID, int cardsInHand) {
        return new Message(MessageType.NOT_YOUR_CARDS, new NotYourCardsPayload(clientID, cardsInHand));
    }

    public static Message createShuffleCodingMessage(int clientID) {
        return new Message(MessageType.SHUFFLE_CODING, new ShuffleCodingPayload(clientID));
    }

    public static Message createCardSelectedMessage(int clientID, int register, boolean filled) {
        return new Message(MessageType.CARD_SELECTED, new CardSelectedPayload(clientID, register, filled));
    }

    public static Message createSelectionFinishedMessage(int clientID) {
        return new Message(MessageType.SELECTION_FINISHED, new SelectionFinishedPayload(clientID));
    }

    public static Message createTimerStartedMessage() {
        return new Message(MessageType.TIMER_STARTED, new TimerStartedPayload());
    }

    public static Message createTimerEndedMessage(List<Integer> clientIDs) {
        return new Message(MessageType.TIMER_ENDED, new TimerEndedPayload(clientIDs));
    }

    public static Message createCardsYouGotNowMessage(List<CardType> cards) {
        return new Message(MessageType.CARDS_YOU_GOT_NOW, new CardsYouGotNowPayload(cards));
    }

    // Activation Phase (Protocol Section 7.4)

    public static Message createCurrentCardsMessage(List<ActiveCard> activeCards) {
        return new Message(MessageType.CURRENT_CARDS, new CurrentCardsPayload(activeCards));
    }

    public static Message createReplaceCardMessage(int register, CardType newCard, int clientID) {
        return new Message(MessageType.REPLACE_CARD, new ReplaceCardPayload(register, newCard, clientID));
    }

    // Actions, Events and Effects (Protocol Section 8)

    public static Message createMovementMessage(int clientID, int x, int y) {
        return new Message(MessageType.MOVEMENT, new MovementPayload(clientID, x, y));
    }

    public static Message createPlayerTurningMessage(int clientID, Orientation rotation) {
        return new Message(MessageType.PLAYER_TURNING, new PlayerTurningPayload(clientID, rotation));
    }

    public static Message createDrawDamageMessage(int clientID, List<CardType> cards) {
        return new Message(MessageType.DRAW_DAMAGE, new DrawDamagePayload(clientID, cards));
    }

    public static Message createPickDamageMessage(int count, List<CardType> availablePiles) {
        return new Message(MessageType.PICK_DAMAGE, new PickDamagePayload(count, availablePiles));
    }

    public static Message createSelectedDamageMessage(List<CardType> cards) {
        return new Message(MessageType.SELECTED_DAMAGE, new SelectedDamagePayload(cards));
    }

    public static Message createAnimationMessage(String type) {
        return new Message(MessageType.ANIMATION, new AnimationPayload(type));
    }

    public static Message createRebootMessage(int clientID) {
        return new Message(MessageType.REBOOT, new RebootPayload(clientID));
    }

    public static Message createRebootDirectionMessage(Orientation direction) {
        return new Message(MessageType.REBOOT_DIRECTION, new RebootDirectionPayload(direction));
    }

    public static Message createEnergyMessage(int clientID, int count, EnergySource source) {
        return new Message(MessageType.ENERGY, new EnergyPayload(clientID, count, source));
    }

    public static Message createCheckPointReachedMessage(int clientID, int number) {
        return new Message(MessageType.CHECK_POINT_REACHED, new CheckPointReachedPayload(clientID, number));
    }

    public static Message createGameFinishedMessage(int clientID) {
        return new Message(MessageType.GAME_FINISHED, new GameFinishedPayload(clientID));
    }

    /*public static Message createPlayerTurningMessage(String clientID, Orientation orientation) {
        int id = Integer.parseInt(clientID);
        return new Message(MessageType.PLAYER_TURNING, new PlayerTurningPayload(id, orientation));
    }*/

}
