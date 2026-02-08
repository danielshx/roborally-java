package de.lmu.roborally.game.cards;

import de.lmu.roborally.game.GameMessageSender;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.factory.ServerMessageFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Speed upgrade - adds +1 movement to all movement cards.
 * Cost: 2 Energy Cubes, Permanent upgrade
 */
public class Speed extends Card {
    private static final Logger logger = LogManager.getLogger(Speed.class);

    public Speed() {
        super(CardType.SPEED_ROUTINE, 2, true);
    }

    /**
     * Checks if a player has the Speed upgrade
     */
    public static boolean hasUpgrade(Player player) {
        if (player.getDeck() == null || player.getDeck().getProgrammingDeck() == null) {
            return false;
        }

        return player.getDeck().getProgrammingDeck().stream()
                .anyMatch(card -> card.getCardType() == CardType.SPEED_ROUTINE);
    }

    /**
     * Gets the movement bonus for cards with Speed
     */
    public static int getMovementBonus(Player player) {
        return hasUpgrade(player) ? 1 : 0;
    }

    /**
     * Checks if a card type benefits from Speed
     */
    public static boolean isMovementCard(CardType cardType) {
        return cardType == CardType.MOVE_I ||
                cardType == CardType.MOVE_II ||
                cardType == CardType.MOVE_III ||
                cardType == CardType.BACK_UP;
    }


    @Override
    public void playCard(Player player, GameMessageSender sender) {
        logger.info("Player " + player.getName() + " plays Speed upgrade");

        // Pay energy cost
        int energyBefore = player.getEnergyCubes();
        player.decreaseEnergy(getEnergyCost());

        logger.info("Speed purchased: Energy " + energyBefore + " -> " + player.getEnergyCubes());
        logger.info("Effect: All movement cards now move +1 additional field");

        // Add Speed to deck as permanent upgrade
        if (player.getDeck() != null) {
            player.getDeck().getProgrammingDeck().add(this);
        }

        // Send notification
        sender.sendWithDelay(
                ServerMessageFactory.createCardPlayedMessage(
                        player.getClientID(),
                        CardType.SPEED_ROUTINE
                )
        );

    }

    @Override
    public boolean canPlay(Player player) {
        // Check energy
        if (!player.hasEnergy(getEnergyCost())) {
            return false;
        }

        // Check if player already has Speed
        return !hasUpgrade(player);
    }
}