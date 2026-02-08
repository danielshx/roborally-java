package de.lmu.roborally.common.types;

import de.lmu.roborally.network.message.map.Orientation;
import lombok.Getter;

/**
 * Enum representing the four cardinal directions in the game.
 */
public enum Direction {
    NORTH(new Position(0, -1)),
    EAST(new Position(1, 0)),
    SOUTH(new Position(0, 1)),
    WEST(new Position(-1, 0));

    @Getter
    private final Position basis;

    /**
     * Constructs a Direction with the specified basis position.
     *
     * @param basis The position that represents the direction.
     */
    Direction(Position basis) {
        this.basis = basis;
    }

    /**
     * Converts an Orientation to a Direction.
     *
     * @param orientation The orientation to convert.
     * @return The corresponding direction.
     * @throws IllegalArgumentException if the orientation is unknown.
     */
    public static Direction fromOrientation(Orientation orientation) {
        return switch (orientation) {
            case TOP -> Direction.NORTH;
            case RIGHT -> Direction.EAST;
            case BOTTOM -> Direction.SOUTH;
            case LEFT -> Direction.WEST;
            default -> throw new IllegalArgumentException("Unknown orientation: " + orientation);
        };
    }

    /**
     * Returns the opposite direction.
     *
     * @return The opposite direction.
     */
    public Direction opposite() {
        return switch (this) {
            case NORTH -> SOUTH;
            case EAST -> WEST;
            case SOUTH -> NORTH;
            case WEST -> EAST;
            default -> throw new IllegalStateException("Unexpected value: " + this);
        };
    }

    /**
     * Rotates the direction based on the given orientation.
     *
     * @param rotation The orientation to rotate the direction.
     * @return The new direction after rotation.
     */
    public Direction rotate(Orientation rotation) {
        return switch (rotation) {
            case CLOCKWISE -> switch (this) {
                case NORTH -> EAST;
                case EAST -> SOUTH;
                case SOUTH -> WEST;
                case WEST -> NORTH;
            };
            case COUNTERCLOCKWISE -> switch (this) {
                case NORTH -> WEST;
                case EAST -> NORTH;
                case SOUTH -> EAST;
                case WEST -> SOUTH;
            };
            default -> throw new IllegalStateException("Unexpected value: " + rotation);
        };
    }
}
