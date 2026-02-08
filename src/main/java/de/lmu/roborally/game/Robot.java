package de.lmu.roborally.game;

import de.lmu.roborally.common.types.Direction;
import de.lmu.roborally.common.types.Position;
import de.lmu.roborally.game.board.Board;
import de.lmu.roborally.game.board.Layers.Pit;
import de.lmu.roborally.game.board.Layers.Wall;
import de.lmu.roborally.game.board.Layers.Antenna;
import de.lmu.roborally.game.board.Tile;
import de.lmu.roborally.game.utils.Robots;
import de.lmu.roborally.network.message.map.Orientation;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a robot in the RoboRally game.
 * This behaves like a static element on the board, but it can be moved by the player(s).
 */
public class Robot implements Renderable {

    @Getter
    private final Map<Integer, Boolean> reachedCheckpoints = new HashMap<>();
    @Getter
    private int nextExpectedCheckpoint = 1;
    @Getter
    private final Robots figure;
    @Getter
    @Setter
    private Direction direction;
    @Getter
    @Setter
    private Position position;

    public Robot(Direction direction, Position position, Robots figure) {
        this.direction = direction;
        this.position = position;
        this.figure = figure;

    }

    public static Orientation directionToOrientation(Direction direction) {
        return switch (direction) {
            case NORTH -> Orientation.TOP;
            case SOUTH -> Orientation.BOTTOM;
            case EAST -> Orientation.RIGHT;
            case WEST -> Orientation.LEFT;
        };
    }

    public static Direction orientationToDirection(Orientation orientation) {
        return switch (orientation) {
            case TOP -> Direction.NORTH;
            case BOTTOM -> Direction.SOUTH;
            case RIGHT -> Direction.EAST;
            case LEFT -> Direction.WEST;
            default -> throw new IllegalStateException("Unexpected value: " + orientation);
        };
    }


    // Methods used by Edge- and GroundElements to simulate effect on robot
    public void initializeCheckpoints(int totalCheckpoints) {
        reachedCheckpoints.clear();
        for (int i = 1; i <= totalCheckpoints; i++) {
            reachedCheckpoints.put(i, false);
        }
    }

    public void reboot(Position position) {
        this.setDirection(Direction.NORTH);
        this.setPosition(position);
    }

    public boolean reachCheckpoint(int checkPointNumber) {
        if (checkPointNumber == nextExpectedCheckpoint) {
            reachedCheckpoints.put(checkPointNumber, true);
            nextExpectedCheckpoint++;
            return true;
        }
        return false; // Wrong checkpoint order -> ignore
    }

    public void setStartpoint(Position position) {
        this.position = position;
    }

    // From laser
    public void takeDamage(int amount) {
        // For upgrade Cards
    }

    /**
     * Checks for all types of collisions for a move from current to next position
     */
    CollisionResult checkCollision(Board boardRef, Position currentPos, Position nextPos, Direction moveDirection) {
        // 1. Check board boundaries
        if (isOutOfBounds(boardRef, nextPos)) {
            return new CollisionResult(true, "Board boundary", null);
        }

        // 2. Check for walls at current position (exit wall)
        Tile currentTile = boardRef.getGrid()[currentPos.x()][currentPos.y()];
        if (currentTile != null && hasWallInDirection(currentTile, moveDirection)) {
            return new CollisionResult(true, "Wall at current tile blocking exit", null);
        }

        // 3. Check for walls at target position (entry wall)
        Tile targetTile = boardRef.getGrid()[nextPos.x()][nextPos.y()];
        if (targetTile != null && hasWallInDirection(targetTile, getOppositeDirection(moveDirection))) {
            return new CollisionResult(true, "Wall at target tile blocking entry", null);
        }

        if (targetTile != null && !targetTile.getLayer(Antenna.class).isEmpty()) {
            return new CollisionResult(true, "Antenna at target tile blocking entry", null);
        }

        // 4. Check for robot at target position
        Robot robotAtTarget = findRobotAtPosition(boardRef, nextPos);
        if (robotAtTarget != null)
            logger.info("DEBUG: ROBOT ON POSSION: " + robotAtTarget.getPosition());
        if (robotAtTarget != null && robotAtTarget != this) {
            // Don't block yet - we'll try to push the robot
            return new CollisionResult(false, "Robot at target (will attempt push)", robotAtTarget);
        }

        // 5. Check for pit or other dangerous ground elements
        if (targetTile != null && !targetTile.getLayer(Pit.class).isEmpty()) {
            // Pits don't block movement but will destroy the robot
            return new CollisionResult(false, "Dangerous ground element", null);
        }

        // No collision detected
        return new CollisionResult(false, "No collision", null);
    }

    /**
     * Checks if the position is outside the board boundaries
     */
    private boolean isOutOfBounds(Board boardRef, Position pos) {
        return pos.x() < 0 || pos.y() < 0 ||
                pos.x() >= boardRef.getGrid().length ||
                pos.y() >= boardRef.getGrid()[0].length;
    }

    /**
     * Checks if there's a wall in the specified direction at the given tile
     */
    private boolean hasWallInDirection(Tile tile, Direction direction) {
        for (var layer : tile.getLayer()) {
            if (layer instanceof Wall wall) {
                // Check if the wall's directions contain the specified direction
                try {
                    var wallDirections = wall.getDirections();
                    if (wallDirections.contains(direction)) {
                        return true;
                    }
                } catch (Exception e) {
                    logger.error("Error checking wall direction: " + e.getMessage());
                }
            }
        }
        return false;
    }

    /**
     * Gets the opposite direction for wall checking
     */
    private Direction getOppositeDirection(Direction direction) {
        return switch (direction) {
            case NORTH -> Direction.SOUTH;
            case SOUTH -> Direction.NORTH;
            case EAST -> Direction.WEST;
            case WEST -> Direction.EAST;
        };
    }

    /**
     * Finds a robot at the specified position
     */
    private Robot findRobotAtPosition(Board boardRef, Position pos) {
        Tile tile = boardRef.getGrid()[pos.x()][pos.y()];
        return tile != null ? tile.getRobot() : null;
    }

    /**
     * Checks if the ground element at the tile is dangerous (like a pit)
     */
    private boolean isDangerousGroundElement(Tile tile) {
        if (tile.getLayer() != null) {
            String elementType = tile.getLayer().getClass().getSimpleName();
            return elementType.equals("Pit"); // Add other dangerous elements as needed
        }
        return false;
    }

    @Override
    public String ressourcePath(Tile tile) {
        // figure.resourcePath

        String s = "/de/lmu/roborally/assets/" + figure.resourcePath.replace(".png", "") + "/" + direction.name().toUpperCase() + ".png";
        // logger.info("Robot ressourcePath: " + s);
        return s;
    }

    /**
     * Helper class to encapsulate collision check results
     */
    static class CollisionResult {
        final boolean blocked;
        final String reason;
        final Robot robotAtTarget;

        CollisionResult(boolean blocked, String reason, Robot robotAtTarget) {
            this.blocked = blocked;
            this.reason = reason;
            this.robotAtTarget = robotAtTarget;
        }
    }
}