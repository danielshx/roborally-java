package de.lmu.roborally.game.cards;

import de.lmu.roborally.game.GameMessageSender;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.network.message.CardType;

/**
 * The TurnLeft card rotates the player's robot 90 degrees
 * counterclockwise without changing its position.
 * <p>
 * The robot remains in its current space, facing its new direction.
 */
public class TurnLeft extends Card {

    public TurnLeft() {
        super(CardType.TURN_LEFT);
    }

    @Override
    public void playCard(Player player, GameMessageSender sender) {

        game.rotateCounterClockwise(player, 1);

        // Discard the card
        player.discardCard();

    }

    @Override
    public boolean canPlay(Player player) {
        // Turn Left can always be played
        return true;
    }
}