package de.lmu.roborally.game.cards;

import de.lmu.roborally.common.types.Position;
import de.lmu.roborally.game.GameMessageSender;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.game.Robot;
import de.lmu.roborally.network.message.CardType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The MoveOneField card moves the player's robot one field forward
 * in the direction it is currently facing.
 * <p>
 * Enhanced with full collision detection including walls, robots, and board boundaries.
 */
public class MoveOneField extends Card {
    private static final Logger logger = LogManager.getLogger(MoveOneField.class);

    public MoveOneField() {
        super(CardType.MOVE_I);
    }

    @Override
    public void playCard(Player player, GameMessageSender sender) {
        logger.info("Player " + player.getName() + " plays Move I card");

        // Get the robot and board
        Robot robot = player.getRobot();

        // Store position before movement
        Position positionBefore = robot.getPosition();

        // Move the robot 1 field with collision detection
        // moveRobot now returns the actual number of fields moved
        int fieldsMoved = game.moveRobot(player, 1, null);

        // Get the final position after movement
        Position positionAfter = robot.getPosition();

        // Discard the card
        player.discardCard();


        // Enhanced feedback based on collision results
        if (fieldsMoved == 0) {
            logger.info("Move I BLOCKED: Robot stayed at (" +
                    positionBefore.x() + "," + positionBefore.y() + ") - collision detected!");

            // Optional: Send collision message to client
            // Message collisionMessage = new Message(MessageType.COLLISION, 
            //     new CollisionPayload(player.getClientID(), "Movement blocked"));
            // sender.sendWithDelay(collisionMessage);

        } else if (fieldsMoved == 1) {
            logger.info("Move I SUCCESS: Robot moved from (" +
                    positionBefore.x() + "," + positionBefore.y() + ") to (" +
                    positionAfter.x() + "," + positionAfter.y() + ")");
        }
    }

    @Override
    public boolean canPlay(Player player) {
        // Move I can always be attempted (collision checking happens during execution)
        return true;
    }
}
