package de.lmu.roborally.common;

import com.google.gson.*;
import de.lmu.roborally.network.message.Message;
import de.lmu.roborally.network.message.MessageType;
import de.lmu.roborally.network.message.payload.Payload;
import de.lmu.roborally.network.message.payload.card.CardPlayedPayload;
import de.lmu.roborally.network.message.payload.card.PlayCardPayload;
import de.lmu.roborally.network.message.payload.chat.ReceivedChatPayload;
import de.lmu.roborally.network.message.payload.chat.SendChatPayload;
import de.lmu.roborally.network.message.payload.connection.AlivePayload;
import de.lmu.roborally.network.message.payload.connection.HelloClientPayload;
import de.lmu.roborally.network.message.payload.connection.HelloServerPayload;
import de.lmu.roborally.network.message.payload.connection.WelcomePayload;
import de.lmu.roborally.network.message.payload.lobby.*;
import de.lmu.roborally.network.message.payload.move.ActivePhasePayload;
import de.lmu.roborally.network.message.payload.move.CurrentPlayerPayload;
import de.lmu.roborally.network.message.payload.move.phase.activation.CurrentCardsPayload;
import de.lmu.roborally.network.message.payload.move.phase.activation.ReplaceCardPayload;
import de.lmu.roborally.network.message.payload.move.phase.programming.*;
import de.lmu.roborally.network.message.payload.move.phase.setup.SetStartingPointPayload;
import de.lmu.roborally.network.message.payload.move.phase.setup.StartingPointTakenPayload;
import de.lmu.roborally.network.message.payload.other.*;
import de.lmu.roborally.network.message.payload.special.ConnectionUpdatePayload;
import de.lmu.roborally.network.message.payload.special.ErrorPayload;

import java.lang.reflect.Type;

/**
 * This class is responsible for deserializing JSON messages into Message objects.
 */
public class MessageDeserializer implements JsonDeserializer<Message> {

    /**
     * Deserializes a JSON element into a Message object.
     *
     * @param jsonElement The JSON element to deserialize.
     * @param type The type of the object to deserialize into.
     * @param context The context for deserialization.
     * @return A Message object representing the deserialized JSON.
     * @throws JsonParseException If the JSON is not in the expected format or contains unknown message types.
     */
    @Override
    public Message deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext context) throws JsonParseException {
        JsonObject JSONObject = jsonElement.getAsJsonObject();
        MessageType messageType = context.deserialize(JSONObject.get("messageType"), MessageType.class);

        Payload payload = switch (messageType) {
            case HELLO_CLIENT -> context.deserialize(JSONObject.get("messageBody"), HelloClientPayload.class);
            case ALIVE -> context.deserialize(JSONObject.get("messageBody"), AlivePayload.class);
            case HELLO_SERVER -> context.deserialize(JSONObject.get("messageBody"), HelloServerPayload.class);
            case WELCOME -> context.deserialize(JSONObject.get("messageBody"), WelcomePayload.class);
            case PLAYER_VALUES -> context.deserialize(JSONObject.get("messageBody"), PlayerValuesPayload.class);
            case PLAYER_ADDED -> context.deserialize(JSONObject.get("messageBody"), PlayerAddedPayload.class);
            case SET_STATUS -> context.deserialize(JSONObject.get("messageBody"), SetStatusPayload.class);
            case PLAYER_STATUS -> context.deserialize(JSONObject.get("messageBody"), PlayerStatusPayload.class);
            case SELECT_MAP -> context.deserialize(JSONObject.get("messageBody"), SelectMapPayload.class);
            case MAP_SELECTED -> context.deserialize(JSONObject.get("messageBody"), MapSelectedPayload.class);
            case GAME_STARTED -> context.deserialize(JSONObject.get("messageBody"), GameStartedPayload.class);
            case SEND_CHAT -> context.deserialize(JSONObject.get("messageBody"), SendChatPayload.class);
            case RECEIVED_CHAT -> context.deserialize(JSONObject.get("messageBody"), ReceivedChatPayload.class);
            case ERROR -> context.deserialize(JSONObject.get("messageBody"), ErrorPayload.class);
            case CONNECTION_UPDATE -> context.deserialize(JSONObject.get("messageBody"), ConnectionUpdatePayload.class);
            case PLAY_CARD -> context.deserialize(JSONObject.get("messageBody"), PlayCardPayload.class);
            case CARD_PLAYED -> context.deserialize(JSONObject.get("messageBody"), CardPlayedPayload.class);
            case CURRENT_PLAYER -> context.deserialize(JSONObject.get("messageBody"), CurrentPlayerPayload.class);
            case ACTIVE_PHASE -> context.deserialize(JSONObject.get("messageBody"), ActivePhasePayload.class);
            case SET_STARTING_POINT ->
                    context.deserialize(JSONObject.get("messageBody"), SetStartingPointPayload.class);
            case STARTING_POINT_TAKEN ->
                    context.deserialize(JSONObject.get("messageBody"), StartingPointTakenPayload.class);
            case YOUR_CARDS -> context.deserialize(JSONObject.get("messageBody"), YourCardsPayload.class);
            case NOT_YOUR_CARDS -> context.deserialize(JSONObject.get("messageBody"), NotYourCardsPayload.class);
            case SHUFFLE_CODING -> context.deserialize(JSONObject.get("messageBody"), ShuffleCodingPayload.class);
            case SELECTED_CARD -> context.deserialize(JSONObject.get("messageBody"), SelectedCardPayload.class);
            case CARD_SELECTED -> context.deserialize(JSONObject.get("messageBody"), CardSelectedPayload.class);
            case SELECTION_FINISHED ->
                    context.deserialize(JSONObject.get("messageBody"), SelectionFinishedPayload.class);
            case TIMER_STARTED -> context.deserialize(JSONObject.get("messageBody"), TimerStartedPayload.class);
            case TIMER_ENDED -> context.deserialize(JSONObject.get("messageBody"), TimerEndedPayload.class);
            case CARDS_YOU_GOT_NOW -> context.deserialize(JSONObject.get("messageBody"), CardsYouGotNowPayload.class);
            case CURRENT_CARDS -> context.deserialize(JSONObject.get("messageBody"), CurrentCardsPayload.class);
            case REPLACE_CARD -> context.deserialize(JSONObject.get("messageBody"), ReplaceCardPayload.class);
            case MOVEMENT -> context.deserialize(JSONObject.get("messageBody"), MovementPayload.class);
            case PLAYER_TURNING -> context.deserialize(JSONObject.get("messageBody"), PlayerTurningPayload.class);
            case DRAW_DAMAGE -> context.deserialize(JSONObject.get("messageBody"), DrawDamagePayload.class);
            case PICK_DAMAGE -> context.deserialize(JSONObject.get("messageBody"), PickDamagePayload.class);
            case SELECTED_DAMAGE -> context.deserialize(JSONObject.get("messageBody"), SelectedDamagePayload.class);
            case ANIMATION -> context.deserialize(JSONObject.get("messageBody"), AnimationPayload.class);
            case REBOOT -> context.deserialize(JSONObject.get("messageBody"), RebootPayload.class);
            case REBOOT_DIRECTION -> context.deserialize(JSONObject.get("messageBody"), RebootDirectionPayload.class);
            case ENERGY -> context.deserialize(JSONObject.get("messageBody"), EnergyPayload.class);
            case CHECK_POINT_REACHED ->
                    context.deserialize(JSONObject.get("messageBody"), CheckPointReachedPayload.class);
            case GAME_FINISHED -> context.deserialize(JSONObject.get("messageBody"), GameFinishedPayload.class);
            default -> throw new JsonParseException("Unknown message type: " + messageType);
        };

        return new Message(messageType, payload);
    }
}
