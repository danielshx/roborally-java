package de.lmu.roborally.game.cards;

import de.lmu.roborally.game.GameMessageSender;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.game.Deck;
import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.Message;
import de.lmu.roborally.network.message.MessageType;
import de.lmu.roborally.network.message.payload.card.CardPlayedPayload;
import de.lmu.roborally.network.message.factory.ServerMessageFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The {@code Spam} card represents a damage card that clogs the programming deck.
 * When played in a register, it is removed from the player's cycle,
 * replaced by a random programming card (which is immediately executed),
 * and a replacement message is sent to the client.
 */
public class Spam extends Card {
    private static final Logger logger = LogManager.getLogger(Spam.class);

    public Spam() {
        super(CardType.SPAM);
    }

    @Override
    public void playCard(Player player, GameMessageSender sender) {
        // Get the current register slot (as used in game logic)
        int slot = game.getCurrentRegister();
        Deck deck = player.getDeck();

        // 1. Remove the Spam card from the cycle (move it to the damage pile)
        deck.getDamageCards().add(this);

        logger.info("Spam card played by " + player.getName() + " in register " + slot + ". Moved to damage pile.");


        Card nextCard = deck.drawProgrammingCard();

        if (nextCard == null) {
            logger.warn("Programming deck empty! No replacement card for slot " + slot + " for player " + player.getName());
            return;
        }

        // 3. Place the new card into the same register slot
        deck.getRegister().put(slot, nextCard);

        logger.info("Replacement card " + nextCard.getCardType() + " drawn for slot " + slot + " for player " + player.getName());

        // 4. Send ReplaceCard message to client so UI can update the register
        Message replaceCardMessage = ServerMessageFactory.createReplaceCardMessage(
                slot,
                nextCard.getCardType(),
                player.getClientID()
        );

        sender.sendWithDelay(replaceCardMessage);

        // 6. Immediately execute the new card (recursively if it's also Spam)
        nextCard.setGame(game);
        nextCard.playCard(player, sender);
    }

    @Override
    public boolean canPlay(Player player) {
        // Spam can always be played
        return true;
    }
}
