package de.lmu.roborally.game.cards;

import de.lmu.roborally.game.GameMessageSender;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.factory.ServerMessageFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The SandboxRoutine upgrade card allows the player to play a second programming card
 * in the same register. This gives the player more flexibility in their programming
 * by executing two actions in one turn.
 * <p>
 * Cost: 3 Energy Cubes
 * Type: Permanent Upgrade
 * <p>
 * Effect: "You may play a second programming card this register.
 * Execute both cards in the order they were played."
 */
public class SandboxRoutine extends Card {
    private static final Logger logger = LogManager.getLogger(SandboxRoutine.class);

    public SandboxRoutine() {
        // SandboxRoutine is an upgrade card with cost 3 and is permanent
        super(CardType.SANDBOX_ROUTINE, 3, true);
    }


    @Override
    public void playCard(Player player, GameMessageSender sender) {
        logger.info("Player " + player.getName() + " plays SandboxRoutine upgrade card");

        // Pay the energy cost for the upgrade
        int energyBefore = player.getEnergyCubes();
        player.decreaseEnergy(getEnergyCost());
        int energyAfter = player.getEnergyCubes();

        logger.info("SandboxRoutine purchased: Energy decreased from " + energyBefore + " to " + energyAfter);

        // Add this upgrade to the player's programming deck as a permanent card
        // Since it's permanent, it stays in the deck and doesn't get discarded
        if (player.getDeck() != null) {
            player.getDeck().getProgrammingDeck().add(this);
            logger.info("SandboxRoutine added to player's programming deck as permanent upgrade");
        }

        // Send message about the upgrade being purchased
        sender.sendWithDelay(
                ServerMessageFactory.createCardPlayedMessage(
                        player.getClientID(),
                        CardType.SANDBOX_ROUTINE
                )
        );


        logger.info("SandboxRoutine effect: Player " + player.getName() +
                " can now play a second programming card in registers");
    }

    @Override
    public boolean canPlay(Player player) {
        // Check if player has enough energy
        if (!player.hasEnergy(getEnergyCost())) {
            logger.info("Player " + player.getName() + " doesn't have enough energy for SandboxRoutine (" +
                    player.getEnergyCubes() + "/" + getEnergyCost() + ")");
            return false;
        }

        // Check if player already has this upgrade by searching through their deck
        if (player.getDeck() != null && player.getDeck().getProgrammingDeck() != null) {
            boolean alreadyHas = player.getDeck().getProgrammingDeck().stream()
                    .anyMatch(card -> card.getCardType() == CardType.SANDBOX_ROUTINE);
            if (alreadyHas) {
                logger.info("Player " + player.getName() + " already has SandboxRoutine upgrade");
                return false;
            }
        }

        return true;
    }

}