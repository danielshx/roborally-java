package de.lmu.roborally.game.cards;

import de.lmu.roborally.common.types.Position;
import de.lmu.roborally.game.GameMessageSender;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.game.Robot;
import de.lmu.roborally.network.message.CardType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The MoveThreeFields card moves the player's robot three fields forward
 * in the direction it is currently facing.
 * <p>
 * Enhanced with full collision detection. Robot may move 0, 1, 2, or 3 fields
 * depending on obstacles encountered along the path.
 */
public class MoveThreeFields extends Card {
    private static final Logger logger = LogManager.getLogger(MoveThreeFields.class);

    public MoveThreeFields() {
        super(CardType.MOVE_III);
    }

    @Override
    public void playCard(Player player, GameMessageSender sender) {
        logger.info("Player " + player.getName() + " plays Move III card");

        // Get the robot and board
        Robot robot = player.getRobot();

        // Store position before movement
        Position positionBefore = robot.getPosition();

        // Move the robot up to 3 fields with collision detection
        int fieldsMoved = game.moveRobot(player, 3, null);

        // Get the final position after movement
        Position positionAfter = robot.getPosition();

        // Discard the card
        player.discardCard();

        // Detailed feedback based on actual vs intended movement
        String movementResult = switch (fieldsMoved) {
            case 0 -> "BLOCKED: Robot stayed at starting position - immediate collision!";
            case 1 -> "PARTIAL: Robot moved 1/3 fields - blocked after 1 field";
            case 2 -> "PARTIAL: Robot moved 2/3 fields - blocked after 2 fields";
            case 3 -> "SUCCESS: Robot moved full 3 fields as intended";
            default -> "UNEXPECTED: Moved " + fieldsMoved + " fields (unexpected result)";
        };

        logger.info("Move III " + movementResult +
                " From (" + positionBefore.x() + "," + positionBefore.y() +
                ") to (" + positionAfter.x() + "," + positionAfter.y() + ")");

        // Optional: Send detailed movement feedback to client
        if (fieldsMoved < 3) {
            logger.info("Movement was interrupted due to collision (walls, robots, or board edge)");

            // Optional: Send specific collision message
            // Message collisionMessage = new Message(MessageType.MOVEMENT_BLOCKED,
            //     new MovementBlockedPayload(player.getClientID(), 3, fieldsMoved, "collision"));
            // sender.sendWithDelay(collisionMessage);
        }
    }

    @Override
    public boolean canPlay(Player player) {
        // Move III can always be attempted
        return true;
    }
}