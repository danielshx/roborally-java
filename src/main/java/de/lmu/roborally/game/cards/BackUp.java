package de.lmu.roborally.game.cards;

import de.lmu.roborally.common.types.Direction;
import de.lmu.roborally.common.types.Position;
import de.lmu.roborally.game.GameMessageSender;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.game.Robot;
import de.lmu.roborally.network.message.CardType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The BackUp card moves the player's robot one field backward
 * (opposite to the direction it is currently facing).
 * <p>
 * Enhanced with full collision detection for backward movement.
 */
public class BackUp extends Card {
    private static final Logger logger = LogManager.getLogger(BackUp.class);

    public BackUp() {
        super(CardType.BACK_UP);
    }

    @Override
    public void playCard(Player player, GameMessageSender sender) {
        logger.info("Player " + player.getName() + " plays Back Up card");

        // Get the robot and board
        Robot robot = player.getRobot();

        // Store position before movement
        Position positionBefore = robot.getPosition();

        // Calculate backward direction (opposite of current direction)
        Direction currentDirection = robot.getDirection();
        Direction backwardDirection = getOppositeDirection(currentDirection);

        // Move the robot 1 field backward with collision detection
        int fieldsMoved = game.moveRobot(player, 1, backwardDirection);

        // Get the final position after movement
        Position positionAfter = robot.getPosition();

        // Discard the card
        player.discardCard();

        // Feedback for backward movement
        if (fieldsMoved == 0) {
            logger.info("Back Up BLOCKED: Robot stayed at (" +
                    positionBefore.x() + "," + positionBefore.y() +
                    ") - backward movement blocked!");
        } else {
            logger.info("Back Up SUCCESS: Robot moved backward from (" +
                    positionBefore.x() + "," + positionBefore.y() + ") to (" +
                    positionAfter.x() + "," + positionAfter.y() + ")");
        }
    }

    /**
     * Helper method to get the opposite direction for backward movement
     */
    private Direction getOppositeDirection(Direction direction) {
        return switch (direction) {
            case NORTH -> Direction.SOUTH;
            case SOUTH -> Direction.NORTH;
            case EAST -> Direction.WEST;
            case WEST -> Direction.EAST;
        };
    }

    @Override
    public boolean canPlay(Player player) {
        // Back Up can always be attempted
        return true;
    }
}