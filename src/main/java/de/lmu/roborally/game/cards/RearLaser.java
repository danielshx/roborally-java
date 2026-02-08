package de.lmu.roborally.game.cards;

import de.lmu.roborally.common.types.Direction;
import de.lmu.roborally.common.types.Position;
import de.lmu.roborally.game.GameMessageSender;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.game.Robot;
import de.lmu.roborally.game.board.Board;
import de.lmu.roborally.game.board.Tile;
import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.factory.ServerMessageFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The {@code RearLaser} card allows the player's robot to fire a laser
 * from its rear, in addition to its standard forward-facing laser.
 * <p>
 * The rear laser follows normal shooting rules, hitting the first robot
 * in its line of sight and dealing one SPAM damage.
 */
public class RearLaser extends Card {
    private static final Logger logger = LogManager.getLogger(RearLaser.class);

    /**
     * Energy cost for RearLaser upgrade card
     */
    private static final int REAR_LASER_COST = 2;

    /**
     * Constructor for RearLaser as a regular programming card
     */
    public RearLaser() {
        // Note: CardType.REAR_LASER needs to be added to the CardType enum
        super(CardType.REAR_LASER); // This needs to be added to CardType enum
    }

    /**
     * Constructor for RearLaser as an upgrade card
     *
     * @param isPermanent Whether this upgrade is permanent
     */
    public RearLaser(boolean isPermanent) {
        super(CardType.REAR_LASER, REAR_LASER_COST, isPermanent);
    }

    @Override
    public void playCard(Player player, GameMessageSender sender) {
        logger.info("Player " + player.getName() + " plays RearLaser card - firing laser from rear");

        // Discard the RearLaser card after use (for upgrade cards)
        if (isUpgrade()) {
            player.discardCard();
            // Spend energy for upgrade card
            player.decreaseEnergy(getEnergyCost());
        }

        // Get player's robot
        Robot shootingRobot = player.getRobot();
        if (shootingRobot == null) {
            logger.info("RearLaser effect failed: Player has no robot");
            return;
        }

        // Get current robot position and direction
        Position robotPosition = shootingRobot.getPosition();
        Direction robotDirection = shootingRobot.getDirection();

        if (robotPosition == null || robotDirection == null) {
            logger.info("RearLaser effect failed: Robot position or direction is null");
            return;
        }

        // Calculate rear direction (opposite to current direction)
        Direction rearDirection = getOppositeDirection(robotDirection);

        logger.info("Robot at (" + robotPosition.x() + "," + robotPosition.y() +
                ") facing " + robotDirection + " - firing rear laser " + rearDirection);

        // Fire laser in rear direction
        Robot hitRobot = fireRearLaser(player, robotPosition, rearDirection, sender);

        // Send message about RearLaser card being played
        sender.sendWithDelay(
                ServerMessageFactory.createCardPlayedMessage(
                        player.getClientID(),
                        CardType.REAR_LASER
                )
        );

        if (hitRobot != null) {
            logger.info("RearLaser hit successful!");
        } else {
            logger.info("RearLaser fired but hit no target");
        }
    }

    /**
     * Fires the rear laser and returns the robot that was hit (if any)
     */
    private Robot fireRearLaser(Player shootingPlayer, Position startPosition, Direction laserDirection, GameMessageSender sender) {
        if (game == null || game.getBoard() == null) {
            logger.info("RearLaser: Game or board is null");
            return null;
        }

        Board board = game.getBoard();
        Position currentPos = startPosition;

        // Trace laser beam step by step until we hit something or reach board edge
        while (true) {
            // Calculate next position in laser direction
            Position nextPos = new Position(
                    currentPos.x() + laserDirection.getBasis().x(),
                    currentPos.y() + laserDirection.getBasis().y()
            );

            // Check if next position is out of bounds
            if (isOutOfBounds(board, nextPos)) {
                logger.info("RearLaser: Laser reached board edge at (" + nextPos.x() + "," + nextPos.y() + ")");
                break;
            }

            // Check for walls blocking the laser path
            if (hasWallBlockingLaser(board, currentPos, nextPos, laserDirection)) {
                logger.info("RearLaser: Laser blocked by wall between (" +
                        currentPos.x() + "," + currentPos.y() + ") and (" +
                        nextPos.x() + "," + nextPos.y() + ")");
                break;
            }

            // Check for robot at next position
            Robot targetRobot = findRobotAtPosition(board, nextPos);
            if (targetRobot != null) {
                // Don't hit the shooting robot itself
                if (targetRobot != shootingPlayer.getRobot()) {
                    logger.info("RearLaser: Hit robot at (" + nextPos.x() + "," + nextPos.y() + ")");

                    // Deal 1 SPAM damage to the hit robot
                    targetRobot.takeDamage(1);

                    // Find the player who owns this robot and give them a SPAM card
                    Player hitPlayer = findPlayerByRobot(targetRobot);
                    if (hitPlayer != null) {
                        giveSpamDamage(hitPlayer, sender);
                        logger.info("RearLaser: Player " + hitPlayer.getName() + " receives 1 SPAM damage");
                    }

                    return targetRobot;
                }
            }

            // Move to next position
            currentPos = nextPos;
        }

        return null; // No robot was hit
    }

    /**
     * Gets the opposite direction for rear laser firing
     */
    private Direction getOppositeDirection(Direction direction) {
        switch (direction) {
            case NORTH:
                return Direction.SOUTH;
            case SOUTH:
                return Direction.NORTH;
            case EAST:
                return Direction.WEST;
            case WEST:
                return Direction.EAST;
            default:
                throw new IllegalArgumentException("Unknown direction: " + direction);
        }
    }

    /**
     * Checks if the position is outside the board boundaries
     */
    private boolean isOutOfBounds(Board board, Position pos) {
        return pos.x() < 0 || pos.y() < 0 ||
                pos.x() >= board.getGrid().length ||
                pos.y() >= board.getGrid()[0].length;
    }

    /**
     * Checks if there's a wall blocking the laser between two positions
     * This is a simplified implementation - you might need to adjust based on your wall system
     */
    private boolean hasWallBlockingLaser(Board board, Position fromPos, Position toPos, Direction laserDirection) {
        // TODO: Implement proper wall checking based on your wall system
        // This is a placeholder implementation

        Tile fromTile = board.getGrid()[fromPos.x()][fromPos.y()];
        Tile toTile = board.getGrid()[toPos.x()][toPos.y()];

        // For now, assume no walls block lasers (simplified)
        // In a real implementation, you'd check for walls on tile edges
        return false;
    }

    /**
     * Finds a robot at the specified position
     */
    private Robot findRobotAtPosition(Board board, Position pos) {
        Tile tile = board.getGrid()[pos.x()][pos.y()];
        return tile != null ? tile.getRobot() : null;
    }

    /**
     * Finds the player who owns the specified robot
     */
    private Player findPlayerByRobot(Robot robot) {
        if (game == null) return null;

        for (Player player : game.getPlayers()) {
            if (player.getRobot() == robot) {
                return player;
            }
        }
        return null;
    }

    /**
     * Gives SPAM damage card to the hit player
     */
    private void giveSpamDamage(Player player, GameMessageSender sender) {
        // Create a SPAM card and add it to player's damage cards
        Spam spamCard = new Spam();
        spamCard.setGame(this.game);

        // Add SPAM card to player's damage pile
        if (player.getDeck() != null) {
            player.getDeck().getDamageCards().add(spamCard);

            // Send damage message to client
            // sender.sendWithDelay(
            //         ServerMessageFactory.createDrawDamageMessage(
            //                  player.getClientID(),
            //                 java.util.List.of(CardType.SPAM),
            //                1
            //        )
            //  );
        }
    }

    @Override
    public boolean canPlay(Player player) {
        // RearLaser can be played if player has a robot
        if (player.getRobot() == null) {
            return false;
        }

        // For upgrade cards, check energy cost
        if (isUpgrade() && player.getEnergyCubes() < getEnergyCost()) {
            return false;
        }

        // Check if robot has valid position and direction
        Robot robot = player.getRobot();
        return robot.getPosition() != null && robot.getDirection() != null;
    }

    /**
     * Checks if this RearLaser card would be effective
     */
    public boolean wouldBeEffective(Player player) {
        return canPlay(player);

        // TODO: Could analyze if there are any robots in rear line of sight
        // For now, assume it's always potentially effective if playable
    }

}