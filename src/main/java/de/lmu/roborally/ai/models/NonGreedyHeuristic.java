package de.lmu.roborally.ai.models;

import de.lmu.roborally.ai.utils.Util;
import de.lmu.roborally.common.types.Direction;
import de.lmu.roborally.common.types.Position;
import de.lmu.roborally.game.Robot;
import de.lmu.roborally.game.board.Board;
import de.lmu.roborally.game.board.Layers.*;
import de.lmu.roborally.game.board.Tile;
import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.map.Orientation;
import lombok.extern.log4j.Log4j2;

import java.util.*;

/**
 * NonGreedyHeuristic is a heuristic strategy that simulates all permutations of the available cards
 * to select the best combination based on the current board state and robot position.
 */
@Log4j2
public class NonGreedyHeuristic implements IHeuristic {
    /**
     * {@inheritDoc}
     * <p>
     * This method is non-greedy it simulates all permutations of the available cards
     * and selects the best combination based on the current board state and robot position.
     */
    public List<CardType> selectAndRankCards(List<CardType> availableCards, Board board, Robot robot, int numberOfCards) {
        return selectAndRankCards(
                availableCards,
                board,
                robot.getPosition(),
                robot.getDirection(),
                numberOfCards,
                robot.getReachedCheckpoints().values().stream().filter(Boolean::booleanValue).toList().size(), null
        ).cards();
    }


    /**
     * Selects the direction to turn the robot when it is rebooted.
     * This method determines the direction based on the position of the next checkpoint.
     * It calculates the difference in x and y coordinates between the robot's current position and the target checkpoint position.
     * If the robot is already at the checkpoint, it returns the current direction.
     * If the movement is more vertical, it turns towards the north or south based on the y difference.
     * If the movement is more horizontal, it turns towards the east or west based on the x difference.
     *
     * @param board The current game board.
     * @param robot The robot that is being rebooted.
     *
     * @return The direction the robot should face after rebooting.
     */
    @Override
    public Direction selectRebootDirection(Board board, Robot robot) {
        // Turn into the direction of the next checkpoint

        Position targetPosition = Util.getCheckpointPosition(board, robot.getNextExpectedCheckpoint());
        Position robotPosition = robot.getPosition();
        Direction currentDirection = robot.getDirection();

        var xDiff = targetPosition.x() - robotPosition.x();
        var yDiff = targetPosition.y() - robotPosition.y();

        if (xDiff == 0 && yDiff == 0) {
            // If the robot is already at the checkpoint, no need to change direction
            return currentDirection;
        }

        if (xDiff == 0) {
            // To avoid division by zero
            currentDirection = (yDiff > 0) ? Direction.NORTH : Direction.SOUTH;
            log.debug("Selected direction for reboot: {}, due to xDiff being 0", currentDirection);
            return currentDirection;
        }

        var proportion = (double) yDiff / xDiff;

        if (Math.abs(proportion) > 1) {
            // More vertical movement needed
            if (yDiff > 0) {
                currentDirection = Direction.NORTH;
            } else {
                currentDirection = Direction.SOUTH;
            }
        } else {
            // More horizontal movement needed
            if (xDiff > 0) {
                currentDirection = Direction.EAST;
            } else {
                currentDirection = Direction.WEST;
            }
        }

        log.debug("Selected direction for reboot: {}, due to proportion: {}, xDiff: {}, yDiff: {}",
                currentDirection, proportion, xDiff, yDiff);

        return currentDirection;
    }


    /**
     * Selects and ranks cards based on the current position, direction, target number of cards, and reached checkpoints.
     *
     * @param availableCards     The cards available to choose from.
     * @param board              The game board.
     * @param position           The current position of the robot.
     * @param direction          The current direction of the robot.
     * @param targetNumber       The number of cards to select.
     * @param reachedCheckpoints The number of checkpoints already reached.
     * @param previousCard       The previously selected card, if any. This is used for the again card.
     *
     * @return A list of selected cards that reduce the distance to the next checkpoint.
     */
    public Util.PermutationResult selectAndRankCards(List<CardType> availableCards, Board board, Position position, Direction direction, int targetNumber, int reachedCheckpoints, CardType previousCard) {
        // What set of cards reduces the manhattan distance to the next checkpoint the most?

        try {
            // Get the current next checkpoint for the position
            // Find the next checkpoint for the position
            Checkpoint chkpoint = Arrays.stream(board.getCheckpointTiles()).
                    map(tile -> tile.getLayer(Checkpoint.class))
                    .flatMap(Collection::stream)
                    .filter(checkpoint1 -> checkpoint1.getCheckPointNumber() == reachedCheckpoints + 1)
                    .findFirst()
                    .orElse(null);

            if (chkpoint == null) {
                // If no checkpoint found, fall back to random selection
                log.warn("No checkpoint found for reached checkpoints: {}", reachedCheckpoints);
                return new Util.PermutationResult(
                        availableCards.stream()
                                .limit(Math.min(targetNumber, availableCards.size()))
                                .collect(java.util.stream.Collectors.toList()),
                        position,
                        direction,
                        reachedCheckpoints
                );
            }

            // Get the position of the checkpoint
            var targetPosition = Arrays.stream(board.getCheckpointTiles())
                    .filter(tile -> tile.getLayer().contains(chkpoint))
                    .map(Tile::getPosition)
                    .findFirst()
                    .orElse(null);

            if (targetPosition == null) {
                // If no checkpoint position found, fall back to random selection
                log.warn("No position found for checkpoint: {}", chkpoint);
                return new Util.PermutationResult(
                        availableCards.stream()
                                .limit(Math.min(targetNumber, availableCards.size()))
                                .collect(java.util.stream.Collectors.toList()),
                        position,
                        direction,
                        reachedCheckpoints
                );
            }

            // Calculate the manhattan distance to the checkpoint
            int distanceToCheckpoint = position.manhattanDistance(targetPosition);

            List<List<CardType>> permutations = new ArrayList<>();

            // Limit permutations to a reasonable number
            Util.findPermutations(availableCards, targetNumber, new ArrayList<>(), permutations);

            // If the previous Card is null, again card cannot be the first card
            if (previousCard != null) {
                permutations.removeIf(permutation -> permutation.getFirst() == CardType.AGAIN);
            }

            List<CardType> bestPermutation = new ArrayList<>();
            Position bestPosition = null;
            Direction bestDirection = null;
            int bestCheckpoints = reachedCheckpoints;

            int minDistance = distanceToCheckpoint;

            var respawnPos = Arrays.stream(board.getSpawnTiles()).findFirst().orElse(null).getPosition();

            for (List<CardType> permutation : permutations) {
                Position currentPosition = position;
                Direction currentDirection = direction;
                boolean collision = false;
                int currentReachedCheckpoints = reachedCheckpoints;
                Position currentTargetPosition = targetPosition;

                int lasers = 0;

                var perm_prev = previousCard;
                for (CardType cardType : permutation) {
                    CardHeuristicMap card = CardHeuristicMap.getByCardType(cardType);
                    int moveDistance = card.moveDistance;
                    int turnDistance = card.turnDistance;

                    if (perm_prev != null && cardType == CardType.AGAIN) {
                        CardHeuristicMap prevCardMap = CardHeuristicMap.getByCardType(perm_prev);
                        moveDistance = prevCardMap.moveDistance;
                        turnDistance = prevCardMap.turnDistance;
                    }
                    perm_prev = cardType; // Update previous card for the next iteration

                    if (moveDistance != 0) {
                        int moveAmount = Util.collisionCheck(board, currentPosition, moveDistance, currentDirection);
                        if (Math.abs(moveAmount) != Math.abs(moveDistance)) {
                            collision = true;
                        }

                        Direction moveDirection = moveDistance < 0 ? currentDirection.opposite() : currentDirection;
                        currentPosition = new Position(
                                currentPosition.x() + moveDirection.getBasis().x() * Math.abs(moveAmount),
                                currentPosition.y() + moveDirection.getBasis().y() * Math.abs(moveAmount)
                        );

/*
                        // Check if we reached a checkpoint at this position
                        if (currentPosition.x() >= 0 && currentPosition.x() < board.getGrid().length &&
                                currentPosition.y() >= 0 && currentPosition.y() < board.getGrid()[0].length) {

                            Tile currentTile = board.getGrid()[currentPosition.x()][currentPosition.y()];
                            if (currentTile != null) {
                                // Check for checkpoint
                                final int checkpointToFind = currentReachedCheckpoints + 1;
                                var checkpointOpt = currentTile.getLayer(Checkpoint.class).stream()
                                        .filter(cp -> cp.getCheckPointNumber() == checkpointToFind)
                                        .findFirst();
                                if (checkpointOpt.isPresent()) {
                                    // We reached the next checkpoint! Update target to the following checkpoint
                                    currentReachedCheckpoints++;

                                    // Find the next checkpoint after this one
                                    final int nextCheckpointToFind = currentReachedCheckpoints + 1;
                                    Checkpoint nextCheckpoint = Arrays.stream(board.getCheckpointTiles())
                                            .map(tile -> tile.getLayer(Checkpoint.class))
                                            .flatMap(Collection::stream)
                                            .filter(cp -> cp.getCheckPointNumber() == nextCheckpointToFind)
                                            .findFirst()
                                            .orElse(null);

                                    if (nextCheckpoint != null) {
                                        //targetPosition = nextCheckpoint.getPosition();
                                        var finalNextCheckpoint = nextCheckpoint;
                                        targetPosition = Arrays.stream(board.getCheckpointTiles())
                                                .filter(tile -> tile.getLayer(Checkpoint.class).stream().anyMatch(cp -> cp.getCheckPointNumber() == finalNextCheckpoint.getCheckPointNumber()))
                                                .map(Tile::getPosition)
                                                .findFirst()
                                                .orElse(targetPosition);
                                    }
                                }
                            }
                        }
*/

                        // Check for board elements like gears or conveyor belts
                        if (currentPosition.x() >= 0 && currentPosition.x() < board.getGrid().length &&
                                currentPosition.y() >= 0 && currentPosition.y() < board.getGrid()[0].length) {

                            Tile currentTile = board.getGrid()[currentPosition.x()][currentPosition.y()];
                            if (currentTile != null) {
                                // Check for laser
                                var laserOpt = currentTile.getLayer(Laser.class).stream().findFirst();
                                if (laserOpt.isPresent()) {
                                    lasers += laserOpt.get().getStrength();
                                }

                                // Check for conveyor belt
                                var conveyorOpt = currentTile.getLayer(ConveyorBelt.class).stream().findFirst();
                                if (conveyorOpt.isPresent()) {
                                    var conveyor = conveyorOpt.get();
                                    var moveDirection2 = conveyor.getTargetDirection();
                                    var neighbor = currentTile.getNeighboringElement(ConveyorBelt.class, moveDirection2);
                                    if (conveyor.distance == 2 && neighbor != null && neighbor.getTargetDirection() != moveDirection2) {
                                        // If the conveyor belt is a corner, we need to move in the direction of the neighbor
                                        currentPosition = new Position(
                                                currentPosition.x() + moveDirection2.getBasis().x(),
                                                currentPosition.y() + moveDirection2.getBasis().y()
                                        );
                                        currentPosition = new Position(
                                                currentPosition.x() + neighbor.getTargetDirection().getBasis().x(),
                                                currentPosition.y() + neighbor.getTargetDirection().getBasis().y()
                                        );

                                        int rotationSteps = (currentDirection.ordinal() - neighbor.getTargetDirection().ordinal() + 4) % 4;
                                        if (rotationSteps == 1) { // 90 degrees clockwise
                                            currentDirection = currentDirection.rotate(Orientation.CLOCKWISE);
                                        } else if (rotationSteps == 2) { // 180 degrees
                                            currentDirection = currentDirection.rotate(Orientation.CLOCKWISE);
                                            currentDirection = currentDirection.rotate(Orientation.CLOCKWISE);
                                        } else if (rotationSteps == 3) { // 90 degrees counter-clockwise
                                            currentDirection = currentDirection.rotate(Orientation.COUNTERCLOCKWISE);
                                        }
                                    } else {
                                        currentPosition = new Position(
                                                currentPosition.x() + moveDirection2.getBasis().x() * conveyor.distance,
                                                currentPosition.y() + moveDirection2.getBasis().y() * conveyor.distance
                                        );

                                        if (currentPosition.x() < 0 || currentPosition.x() >= board.getGrid().length ||
                                                currentPosition.y() < 0 || currentPosition.y() >= board.getGrid()[0].length) {
                                            currentPosition = respawnPos; // Move to respawn position if out of bounds
                                            break;
                                        }

                                        if (!board.getGrid()[currentPosition.x()][currentPosition.y()].getLayer(Pit.class).isEmpty()) {
                                            currentPosition = respawnPos; // Move to respawn position if pit is reached
                                            break;
                                        }
                                    }
                                }

                                // Check for gear
                                var gearOpt = currentTile.getLayer(Gear.class).stream().findFirst();
                                if (gearOpt.isPresent()) {
                                    var gear = gearOpt.get();
                                    if (gear.isClockwise()) {
                                        currentDirection = currentDirection.rotate(Orientation.CLOCKWISE);
                                    } else {
                                        currentDirection = currentDirection.rotate(Orientation.COUNTERCLOCKWISE);
                                    }
                                }

                                // Check for push panels
                                var pushPanelOpt = currentTile.getLayer(PushPanel.class).stream().findFirst();
                                if (pushPanelOpt.isPresent()) {
                                    var pushPanel = pushPanelOpt.get();
                                    if (pushPanel.getPushDirection() != null) {
                                        // Move in the direction of the push panel
                                        for (int i = 0; i < pushPanel.getPushStrength(); i++) {
                                            currentPosition = new Position(
                                                    currentPosition.x() + pushPanel.getPushDirection().getBasis().x(),
                                                    currentPosition.y() + pushPanel.getPushDirection().getBasis().y()
                                            );
                                        }

                                        if (currentPosition.x() < 0 || currentPosition.x() >= board.getGrid().length ||
                                                currentPosition.y() < 0 || currentPosition.y() >= board.getGrid()[0].length) {
                                            currentPosition = respawnPos; // Move to respawn position if out of bounds
                                            break;
                                        }

                                        if (!board.getGrid()[currentPosition.x()][currentPosition.y()].getLayer(Pit.class).isEmpty()) {
                                            currentPosition = respawnPos; // Move to respawn position if pit is reached
                                            break;
                                        }
                                    }
                                }

                                // Check again for checkpoint after conveyor/gear movement
                                currentTile = board.getGrid()[currentPosition.x()][currentPosition.y()];
                                final int checkpointToFind2 = currentReachedCheckpoints + 1;
                                var checkpointOpt2 = currentTile.getLayer(Checkpoint.class).stream()
                                        .filter(cp -> cp.getCheckPointNumber() == checkpointToFind2)
                                        .findFirst();
                                if (checkpointOpt2.isPresent()) {
                                    // We reached the next checkpoint! Update target to the following checkpoint
                                    currentReachedCheckpoints++;

                                    // Find the next checkpoint after this one
                                    final int nextCheckpointToFind2 = currentReachedCheckpoints + 1;
                                    Checkpoint nextCheckpoint = Arrays.stream(board.getCheckpointTiles())
                                            .map(tile -> tile.getLayer(Checkpoint.class))
                                            .flatMap(Collection::stream)
                                            .filter(cp -> cp.getCheckPointNumber() == nextCheckpointToFind2)
                                            .findFirst()
                                            .orElse(null);

                                    if (nextCheckpoint != null) {
                                        //targetPosition = nextCheckpoint.getPosition();
                                        targetPosition = Arrays.stream(board.getCheckpointTiles())
                                                .filter(tile -> tile.getLayer(Checkpoint.class).stream().anyMatch(cp -> cp.getCheckPointNumber() == nextCheckpoint.getCheckPointNumber()))
                                                .map(Tile::getPosition)
                                                .findFirst()
                                                .orElse(targetPosition);

                                    }
                                }
                            }
                        }
                    } else if (turnDistance != 0) {
                        currentDirection = Direction.values()[(currentDirection.ordinal() + turnDistance + Direction.values().length) % Direction.values().length];
                    }
                }

                int newDistance = currentPosition.manhattanDistance(currentTargetPosition);
                int adjustedDistance = newDistance;
                adjustedDistance += lasers;
                adjustedDistance += (currentReachedCheckpoints - reachedCheckpoints) * 10; // Penalize for not reaching checkpoints

                if (adjustedDistance < minDistance && !collision) {
                    minDistance = adjustedDistance;
                    bestPermutation = permutation;
                    bestPosition = currentPosition;
                    bestDirection = currentDirection;
                    bestCheckpoints = currentReachedCheckpoints;
                }
            }

            // If we found a good permutation, use it
            if (!bestPermutation.isEmpty()) {
                return new Util.PermutationResult(bestPermutation, bestPosition, bestDirection, bestCheckpoints);
            }
        } catch (Exception e) {
            // If any error occurs, fall back to random selection
            log.fatal("Error in heuristic selection: {}", e.getMessage(), e);
        }
        return new Util.PermutationResult(
                availableCards.stream()
                        .limit(Math.min(targetNumber, availableCards.size()))
                        .collect(java.util.stream.Collectors.toList()),
                position,
                direction,
                reachedCheckpoints
        );
    }


    public Position selectBestAvailableSpawnPoint(Board board, List<Position> availablePositions) {
        Position checkpointPosition = Util.getCheckpointPosition(board, 1);

        // Find the position with the minimum distance to the checkpoint

        return availablePositions.stream()
                .min(Comparator.comparingInt(pos -> pos.manhattanDistance(checkpointPosition)))
                .orElseThrow(() -> new IllegalStateException("No available positions found."));
    }
}
