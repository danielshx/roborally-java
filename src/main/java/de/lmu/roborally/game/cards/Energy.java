package de.lmu.roborally.game.cards;

import de.lmu.roborally.game.GameMessageSender;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.EnergySource;
import de.lmu.roborally.network.message.factory.ServerMessageFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The Energy card grants the player one energy cube,
 * which is added to their energy reserve for purchasing upgrades
 * or powering special abilities.
 * <p>
 * This is similar to PowerUp but may have different strategic implications
 * or be used in different contexts within the game.
 */
public class Energy extends Card {
    private static final Logger logger = LogManager.getLogger(Energy.class);

    public Energy() {
        // Note: Assuming there's an ENERGY CardType, adjust if different
        super(CardType.ENERGY_ROUTINE); // Change to CardType.ENERGY if it exists
    }

    @Override
    public void playCard(Player player, GameMessageSender sender) {
        logger.info("Player " + player.getName() + " plays Energy card");

        // Store energy before for comparison
        int energyBefore = player.getEnergyCubes();

        // Give player 1 energy cube
        player.increaseEnergy(1);

        // Get energy after for confirmation
        int energyAfter = player.getEnergyCubes();

        // Discard the card after use
        player.discardCard();

        // Create energy message for client notification
        sender.sendWithDelay(
                ServerMessageFactory.createEnergyMessage(
                        player.getClientID(),
                        1,
                        EnergySource.POWER_UP_CARD
                )
        );

        // Enhanced feedback
        logger.info("Energy card effect: Player " + player.getName() +
                " energy increased from " + energyBefore + " to " + energyAfter);

        // Optional: Remove energy cube from game bank if tracking total energy in game
        if (game != null && game.getCardBank() != null) {
            boolean bankSuccess = game.getCardBank().removeEnergyCube();
            if (bankSuccess) {
                logger.info("Energy cube taken from game bank. Remaining: " +
                        game.getCardBank().getEnergyCubes());
            } else {
                logger.info("Warning: No energy cubes left in game bank!");
                // In this case, you might want to handle differently
                // e.g., don't give energy to player, or allow unlimited energy
            }
        }

        // Optional: Check if player reached any energy thresholds for special abilities
        checkEnergyThresholds(player, energyAfter);
    }

    /**
     * Helper method to check if player reached important energy thresholds
     * for strategic feedback or automatic actions
     */
    private void checkEnergyThresholds(Player player, int currentEnergy) {
        // Check common upgrade costs or special ability thresholds
        if (currentEnergy == 1) {
            logger.info("Player " + player.getName() + " can now afford basic upgrades");
        } else if (currentEnergy == 3) {
            logger.info("Player " + player.getName() + " can now afford mid-tier upgrades");
        } else if (currentEnergy == 5) {
            logger.info("Player " + player.getName() + " can now afford high-tier upgrades");
        } else if (currentEnergy >= 10) {
            logger.info("Player " + player.getName() + " has maximum strategic energy reserves!");
        }
    }

    @Override
    public boolean canPlay(Player player) {
        // Energy cards can always be played
        // No prerequisites or restrictions
        return true;
    }
}