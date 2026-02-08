package de.lmu.roborally.network.message.factory;

import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.MapType;
import de.lmu.roborally.network.message.Message;
import de.lmu.roborally.network.message.MessageType;
import de.lmu.roborally.network.message.payload.card.PlayCardPayload;
import de.lmu.roborally.network.message.payload.chat.SendChatPayload;
import de.lmu.roborally.network.message.payload.connection.AlivePayload;
import de.lmu.roborally.network.message.payload.connection.HelloServerPayload;
import de.lmu.roborally.network.message.payload.lobby.MapSelectedPayload;
import de.lmu.roborally.network.message.payload.lobby.PlayerValuesPayload;
import de.lmu.roborally.network.message.payload.lobby.SetStatusPayload;
import de.lmu.roborally.network.message.payload.move.phase.programming.SelectedCardPayload;
import de.lmu.roborally.network.message.payload.move.phase.setup.SetStartingPointPayload;
import de.lmu.roborally.network.message.payload.other.SelectedDamagePayload;

import java.util.List;

/**
 * Contains factory methods used for creating {@link Message} that are created client side and sent to the server.
 * */
public class ClientMessageFactory {

    // Connection Setup Messages (Protocol Section 2)

    public static Message createAliveMessage() {
        return new Message(MessageType.ALIVE, new AlivePayload());
    }

    public static Message createHelloServerMessage(String group, boolean isAI, String protocol) {
        return new Message(MessageType.HELLO_SERVER, new HelloServerPayload(group, isAI, protocol));
    }

    // Lobby Messages (Protocol Section 3)

    public static Message createPlayerValuesMessage(String name, int figure) {
        return new Message(MessageType.PLAYER_VALUES, new PlayerValuesPayload(name, figure));
    }

    public static Message createSetStatusMessage(boolean ready) {
        return new Message(MessageType.SET_STATUS, new SetStatusPayload(ready));
    }

    public static Message createMapSelectedMessage(MapType map) {
        return new Message(MessageType.MAP_SELECTED, new MapSelectedPayload(map));
    }

    // Chat Messages (Protocol Section 4)

    public static Message createSendChatMessage(String message, int to) {
        return new Message(MessageType.SEND_CHAT, new SendChatPayload(message, to));
    }

    // Playing Cards (Protocol Section 6)

    public static Message createPlayCardMessage(CardType card) {
        return new Message(MessageType.PLAY_CARD, new PlayCardPayload(card));
    }

    // Handle Move (Protocol Section 7)

    // Setup Phase (Protocol Section 7.1)

    public static Message createSetStartingPointMessage(int x, int y) {
        return new Message(MessageType.SET_STARTING_POINT, new SetStartingPointPayload(x, y));
    }

    // Upgrade Phase (Protocol Section 7.2)

    // Programming Phase (Protocol Section 7.3)

    public static Message createSelectedCardMessage(CardType card, int register) {
        return new Message(MessageType.SELECTED_CARD, new SelectedCardPayload(card, register));
    }

    // Actions, Events and Effects (Protocol Section 8)

    public static Message createSelectedDamageMessage(List<CardType> cards) {
        return new Message(MessageType.SELECTED_DAMAGE, new SelectedDamagePayload(cards));
    }

}
