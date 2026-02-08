package de.lmu.roborally.common.utils;

import de.lmu.roborally.common.types.Position;

/**
 * Utility class for Cartesian coordinate operations.
 * Provides methods to calculate Manhattan distance and check linearity between two points.
 */
public class Cartesian {

    /**
     * Calculates the Manhattan distance between two points defined by their x and y coordinates.
     *
     * @param x1 the x-coordinate of the first point
     * @param y1 the y-coordinate of the first point
     * @param x2 the x-coordinate of the second point
     * @param y2 the y-coordinate of the second point
     * @return the Manhattan distance between the two points
     */
    public static int manhattanDistance(int x1, int y1, int x2, int y2) {
        return Math.abs(x1 - x2) + Math.abs(y1 - y2);
    }

    /**
     * Calculates the Manhattan distance between two positions.
     *
     * @param pos1 the first position
     * @param pos2 the second position
     * @return the Manhattan distance between the two positions
     */
    public static int manhattanDistance(Position pos1, Position pos2) {
        return manhattanDistance(pos1.x(), pos1.y(), pos2.x(), pos2.y());
    }

    /**
     * Checks if two points are linear, meaning they are either in the same row or the same column.
     *
     * @param x1 the x-coordinate of the first point
     * @param y1 the y-coordinate of the first point
     * @param x2 the x-coordinate of the second point
     * @param y2 the y-coordinate of the second point
     * @return true if the points are linear, false otherwise
     */
    public static boolean isLinear(int x1, int y1, int x2, int y2) {
        return (x1 == x2 || y1 == y2);
    }

    /**
     * Checks if two positions are linear, meaning they are either in the same row or the same column.
     *
     * @param pos1 the first position
     * @param pos2 the second position
     * @return true if the positions are linear, false otherwise
     */
    public static boolean isLinear(Position pos1, Position pos2) {
        return isLinear(pos1.x(), pos1.y(), pos2.x(), pos2.y());
    }
}
