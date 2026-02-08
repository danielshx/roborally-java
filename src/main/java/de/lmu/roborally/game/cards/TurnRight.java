package de.lmu.roborally.game.cards;

import de.lmu.roborally.game.GameMessageSender;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.network.message.CardType;

/**
 * The TurnRight card rotates the player's robot 90 degrees
 * clockwise without changing its position.
 * <p>
 * The robot remains in its current space, facing its new direction.
 */
public class TurnRight extends Card {

    public TurnRight() {
        super(CardType.TURN_RIGHT);
    }

    @Override
    public void playCard(Player player, GameMessageSender sender) {

        // Use the existing rotateClockwise method (1 turn = 90 degrees)
        game.rotateClockwise(player, 1);

        // Discard the card
        player.discardCard();

    }

    @Override
    public boolean canPlay(Player player) {
        // Turn Right can always be played
        return true;
    }
}