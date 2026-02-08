package de.lmu.roborally.game.cards;

import de.lmu.roborally.game.GameMessageSender;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.Message;
import de.lmu.roborally.network.message.MessageType;
import de.lmu.roborally.network.message.payload.card.CardPlayedPayload;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The {@code Worm} card is a damage card that forces the player
 * to immediately reboot their robot.
 * <p>
 * When programmed, the player must discard all remaining
 * programming cards in their registers and hand, take two SPAM
 * damage cards, and place their robot on the nearest reboot token.
 */
public class Worm extends Card {
    private static final Logger logger = LogManager.getLogger(Worm.class);

    public Worm() {
        super(CardType.WORM);
    }

    @Override
    public void playCard(Player player, GameMessageSender sender) {
        logger.info("Player " + player.getName() + " plays Worm card - forcing immediate reboot!");

        // Send message about the worm card being played
        CardPlayedPayload wormPayload = new CardPlayedPayload(
                player.getClientID(),
                CardType.WORM
        );
        Message wormMessage = new Message(MessageType.CARD_PLAYED, wormPayload);
        sender.sendWithDelay(wormMessage);

        // Worm effect: Immediate reboot sequence
        player.discardCard();
        sender.getGame().destroyRobot(player);


        logger.info("Worm reboot sequence completed for " + player.getName());
    }

    @Override
    public boolean canPlay(Player player) {
        return true; // Worm cards can always be "played" (they are damage cards that force execution)
    }
}