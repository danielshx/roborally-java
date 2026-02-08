package de.lmu.roborally.game.cards;

import de.lmu.roborally.game.GameMessageSender;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.network.message.CardType;

/**
 * The UTurn card rotates the player's robot 180 degrees
 * without changing its position.
 * <p>
 * The robot remains in its current space, facing the opposite direction.
 * This is equivalent to two clockwise rotations.
 */
public class UTurn extends Card {

    public UTurn() {
        super(CardType.U_TURN);
    }

    @Override
    public void playCard(Player player, GameMessageSender sender) {

        // rotate robot 180 degrees (2 clockwise turns)
        game.rotateClockwise(player, 2);

        // Discard the card
        player.discardCard();
    }

    @Override
    public boolean canPlay(Player player) {
        // U-Turn can always be played
        return true;
    }
}