package de.lmu.roborally.game.cards;

import de.lmu.roborally.game.GameMessageSender;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.EnergySource;

/**
 * The PowerUp card grants the player one energy cube.
 */
public class PowerUp extends Card {

    public PowerUp() {
        super(CardType.POWER_UP);
    }

    @Override
    public void playCard(Player player, GameMessageSender sender) {
        int count = player.getEnergyCubes() + 1;
        game.updateEnergyCubes(player, count, EnergySource.POWER_UP_CARD);

        // Discard the card
        player.discardCard();

        // Remove energy cube from game bank
        if (game != null && game.getCardBank() != null) {
            game.getCardBank().removeEnergyCube();
        }
    }

    @Override
    public boolean canPlay(Player player) {
        // PowerUp can always be played
        return true;
    }
}