package de.lmu.roborally.game.cards;

import de.lmu.roborally.common.types.Position;
import de.lmu.roborally.game.GameMessageSender;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.game.Robot;
import de.lmu.roborally.network.message.CardType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The MoveTwoFields card moves the player's robot two fields forward
 * in the direction it is currently facing.
 * <p>
 * Enhanced with full collision detection. Robot may move 0, 1, or 2 fields
 * depending on obstacles encountered.
 */
public class MoveTwoFields extends Card {
    private static final Logger logger = LogManager.getLogger(MoveTwoFields.class);

    public MoveTwoFields() {
        super(CardType.MOVE_II);
    }

    @Override
    public void playCard(Player player, GameMessageSender sender) {
        logger.info("Player " + player.getName() + " plays Move II card");

        // Get the robot and board
        Robot robot = player.getRobot();

        // Store position before movement
        Position positionBefore = robot.getPosition();

        // Move the robot up to 2 fields with collision detection
        int fieldsMoved = game.moveRobot(player, 2, null);

        // Get the final position after movement
        Position positionAfter = robot.getPosition();

        // Discard the card
        player.discardCard();

        // Enhanced feedback based on actual movement vs intended movement
        switch (fieldsMoved) {
            case 0:
                logger.info("Move II BLOCKED: Robot stayed at (" +
                        positionBefore.x() + "," + positionBefore.y() +
                        ") - immediate collision!");
                break;

            case 1:
                logger.info("Move II PARTIAL: Robot moved 1/2 fields from (" +
                        positionBefore.x() + "," + positionBefore.y() + ") to (" +
                        positionAfter.x() + "," + positionAfter.y() + ") - blocked after 1 field");
                break;

            case 2:
                logger.info("Move II SUCCESS: Robot moved full 2 fields from (" +
                        positionBefore.x() + "," + positionBefore.y() + ") to (" +
                        positionAfter.x() + "," + positionAfter.y() + ")");
                break;

            default:
                logger.info("Move II UNEXPECTED: Moved " + fieldsMoved + " fields");
                break;
        }
    }

    @Override
    public boolean canPlay(Player player) {
        // Move II can always be attempted
        return true;
    }
}