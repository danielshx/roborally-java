package de.lmu.roborally.game.cards;

import de.lmu.roborally.game.GameMessageSender;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.factory.ServerMessageFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * SpamFolder upgrade card - removes all Spam cards from player's deck.
 * Cost: 1 Energy Cube, Permanent upgrade
 */
public class SpamFolder extends Card {
    private static final Logger logger = LogManager.getLogger(SpamFolder.class);

    public SpamFolder() {
        super(CardType.SPAM_FOLDER, 1, true);
    }

    /**
     * Counts how many Spam cards would be removed
     */
    public static int countRemovableSpam(Player player) {
        if (player.getDeck() == null) return 0;

        int count = 0;

        // Count in programming deck
        count += (int) player.getDeck().getProgrammingDeck().stream()
                .filter(card -> card.getCardType() == CardType.SPAM)
                .count();

        // Count in hand
        if (player.getDeck().getHandCards() != null) {
            count += (int) player.getDeck().getHandCards().stream()
                    .filter(card -> card.getCardType() == CardType.SPAM)
                    .count();
        }

        // Count in discard pile
        if (player.getDeck().getDiscardPile() != null) {
            count += (int) player.getDeck().getDiscardPile().stream()
                    .filter(card -> card.getCardType() == CardType.SPAM)
                    .count();
        }

        return count;
    }


    @Override
    public void playCard(Player player, GameMessageSender sender) {
        logger.info("Player " + player.getName() + " plays SpamFolder upgrade");

        // Pay energy cost
        int energyBefore = player.getEnergyCubes();
        player.decreaseEnergy(getEnergyCost());

        // Remove all Spam cards from player's deck
        int spamRemoved = removeAllSpamCards(player);

        logger.info("SpamFolder removed " + spamRemoved + " Spam cards from " +
                player.getName() + "'s deck");
        logger.info("Energy cost: " + energyBefore + " -> " + player.getEnergyCubes());

        // Add SpamFolder to deck as permanent upgrade
        if (player.getDeck() != null) {
            player.getDeck().getProgrammingDeck().add(this);
        }

        // Send notification
        sender.sendWithDelay(
                ServerMessageFactory.createCardPlayedMessage(
                        player.getClientID(),
                        CardType.SPAM_FOLDER
                )
        );

    }

    @Override
    public boolean canPlay(Player player) {
        // Check energy
        if (!player.hasEnergy(getEnergyCost())) {
            return false;
        }

        // Check if player already has SpamFolder
        if (player.getDeck() != null && player.getDeck().getProgrammingDeck() != null) {
            boolean alreadyHas = player.getDeck().getProgrammingDeck().stream()
                    .anyMatch(card -> card.getCardType() == CardType.SPAM_FOLDER);
            return !alreadyHas;
        }

        return true;
    }

    /**
     * Removes all Spam cards from player's deck, hand, and registers
     */
    private int removeAllSpamCards(Player player) {
        if (player.getDeck() == null) return 0;

        int totalRemoved = 0;

        // Remove from programming deck
        totalRemoved += player.getDeck().getProgrammingDeck().removeIf(
                card -> card.getCardType() == CardType.SPAM
        ) ? 1 : 0;

        // Remove from hand cards
        if (player.getDeck().getHandCards() != null) {
            totalRemoved += player.getDeck().getHandCards().removeIf(
                    card -> card.getCardType() == CardType.SPAM
            ) ? 1 : 0;
        }

        // Remove from discard pile
        if (player.getDeck().getDiscardPile() != null) {
            totalRemoved += player.getDeck().getDiscardPile().removeIf(
                    card -> card.getCardType() == CardType.SPAM
            ) ? 1 : 0;
        }

        // Remove from registers (optional - might want to keep current register spam)
        if (player.getDeck().getRegister() != null) {
/*            totalRemoved += (int) player.getDeck().getRegister().values().removeIf(
                    card -> card != null && card.getCardType() == CardType.SPAM
            );*/
        }

        return totalRemoved;
    }
}