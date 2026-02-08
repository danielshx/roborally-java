package de.lmu.roborally.common.utils;

import de.lmu.roborally.client.ClientGameModel;
import de.lmu.roborally.network.message.payload.chat.ReceivedChatPayload;

public class Chat {
    /**
     * Formats a chat message for display.
     * Adds a "(private)" prefix for private messages.
     *
     * @param payload The chat message payload containing the sender and message.
     *                @param model   The client game model containing player information.
     *                               @return A formatted string representing the chat message.
     *                               If the sender is -1, it is considered a system message.
     *                               If the sender is the local player, it is prefixed with "You".
     *                               If the message is private, it is prefixed with "[private]".
     *                               The format is: "[private] [SenderName]: Message".
     */
    public static String formatChatMessage(ReceivedChatPayload payload, ClientGameModel model) {
        // NOTE: This implementation assumes ReceivedChatPayload has a boolean isPrivate() method.
        String senderName;
        if (payload.getFrom() == -1) {
            senderName = "System";
        } else {
            if (payload.getFrom() == model.playerID.get()) {
                senderName = "You";
            } else {
                senderName = model.players.get().get(payload.getFrom());
            }

            if (senderName == null) {
                senderName = "Unknown(" + payload.getFrom() + ")";
            }
        }
        String privateIndicator = payload.isPrivate() ? "[private] " : "";
        return String.format("%s[%s]: %s", privateIndicator, senderName, payload.getMessage());
    }
}
