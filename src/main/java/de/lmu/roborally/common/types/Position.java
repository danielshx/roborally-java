package de.lmu.roborally.common.types;

/**
 * Represents a classical Cartesian position in a 2D grid.
 *
 * @param x
 * @param y
 */
public record Position(int x, int y) {
    /**
     * Calculates amount of moves needed to get from this position to another position.
     *
     * @param other the other position
     *
     * @return the distance in moves
     */
    public int manhattanDistance(Position other) {
        return Math.abs(this.x - other.x) + Math.abs(this.y - other.y);
    }

    /**
     * Adds the given position to this position.
     *
     * @param basis the position to add
     *
     * @return a new Position that is the sum of this position and the given position
     */
    public Position add(Position basis) {
        return new Position(this.x + basis.x, this.y + basis.y);
    }
}

