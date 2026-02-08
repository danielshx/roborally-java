package de.lmu.roborally.game.cards;

import de.lmu.roborally.game.GameMessageSender;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.network.message.CardType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The Trojan card is a damage card that forces the player to draw and immediately
 * execute a random card from their programming deck.
 * <p>
 * This creates unpredictable and often unwanted robot actions, representing
 * the "trojan horse" concept where something appears harmless but causes chaos.
 * <p>
 * Trojan cards clog up the player's hand and create strategic disruption.
 */
public class Trojan extends Card {
    private static final Logger logger = LogManager.getLogger(Trojan.class);

    public Trojan() {
        super(CardType.TROJAN);
    }

    @Override
    public void playCard(Player player, GameMessageSender sender) {
        logger.info("Player " + player.getName() + " plays Trojan card - triggering random effect!");

        // First, discard the Trojan card itself
        player.discardCard();

        player.getDeck().getProgrammingDeck().add(new Spam());
        player.getDeck().getProgrammingDeck().add(new Spam());

        // Trojan effect: Draw the first card from the programming deck
        Card randomCard = player.getDeck().drawProgrammingCard();

        if (randomCard == null) {
            logger.info("No cards available in programming deck, trying to draw a random card");
            return;
        }

        // Set the game reference for the randomly drawn card
        randomCard.setGame(this.game);

        randomCard.playCard(player, sender);
    }

    @Override
    public boolean canPlay(Player player) {
        return true;
    }
}