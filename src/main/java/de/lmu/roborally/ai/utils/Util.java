package de.lmu.roborally.ai.utils;

import de.lmu.roborally.common.types.Direction;
import de.lmu.roborally.common.types.Position;
import de.lmu.roborally.game.board.Board;
import de.lmu.roborally.game.board.Layers.Checkpoint;
import de.lmu.roborally.game.board.Layers.Pit;
import de.lmu.roborally.game.board.Layers.Wall;
import de.lmu.roborally.game.board.Tile;
import de.lmu.roborally.network.message.CardType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class Util {
    public static Position getCheckpointPosition(Board board, int checkpointIndex) {
        Checkpoint firstCheckpoint = Arrays.stream(board.getCheckpointTiles())
                .map(tile -> tile.getLayer(Checkpoint.class))
                .flatMap(Collection::stream).filter(checkpoint -> checkpoint.getCheckPointNumber() == checkpointIndex)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No checkpoints found on the board."));

        return Arrays.stream(board.getCheckpointTiles())
                .filter(tile -> tile.getLayer().contains(firstCheckpoint))
                .map(Tile::getPosition)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No checkpoint found for position " + firstCheckpoint));

    }

    /**
     * Finds all permutations of the available cards up to a given size k.
     *
     * @param availableCards The list of available cards to choose from.
     * @param k              The size of the permutations to find.
     * @param current        The current permutation being built.
     * @param permutations   The list to store the found permutations.
     */
    public static void findPermutations(List<CardType> availableCards, int k, List<CardType> current, List<List<CardType>> permutations) {
        if (current.size() == k) {
            permutations.add(new ArrayList<>(current));
            return;
        }

        if (current.size() > k) {
            return;
        }

        for (int i = 0; i < availableCards.size(); i++) {
            CardType card = availableCards.get(i);

            List<CardType> remaining = new ArrayList<>(availableCards);
            remaining.remove(card);

            current.add(card);
            findPermutations(remaining, k, current, permutations);
            current.removeLast(); // Backtrack
        }
    }

    /**
     * Checks if the robot can move in the specified direction for the given distance.
     * This method checks for walls, pits, push panels, and board boundaries.
     *
     * @param board     The game board.
     * @param start     The starting position.
     * @param distance  The distance to check.
     * @param direction The direction of movement.
     *
     * @return the amount of distance that can be moved in the given direction before a collision occurs.
     */
    public static int collisionCheck(Board board, Position start, int distance, Direction direction) {
        int moved = 0;
        Position current = start;

        // Handle negative distance (backing up)
        if (distance < 0) {
            direction = direction.opposite();
            distance = Math.abs(distance);
        }

        for (int i = 0; i < distance; i++) {
            Position next = new Position(current.x() + direction.getBasis().x(), current.y() + direction.getBasis().y());

            // Check for board boundaries first
            if (next.x() < 0 || next.x() >= board.getGrid().length || next.y() < 0 || next.y() >= board.getGrid()[0].length) {
                return moved; // Collision with board boundary
            }

            Tile currentTile = board.getGrid()[current.x()][current.y()];
            Tile nextTile = board.getGrid()[next.x()][next.y()];

            List<Wall> walls = currentTile.getLayer(Wall.class);
            if (!walls.isEmpty()) {
                // Check if the current tile has a wall that blocks the direction
                Direction finalDirection = direction;
                if (walls.stream().anyMatch(w -> w.getDirections().contains(finalDirection))) {
                    return moved; // Collision with wall
                }
            }

            List<Wall> nextTileWalls = nextTile.getLayer(Wall.class);
            if (!nextTileWalls.isEmpty()) {
                // Check if the next tile has a wall that blocks the opposite direction
                Direction finalDirection1 = direction;
                if (nextTileWalls.stream().anyMatch(w -> w.getDirections().contains(finalDirection1.opposite()))) {
                    return moved; // Collision with wall
                }
            }

            // Check for pits
            if (!nextTile.getLayer(Pit.class).isEmpty()) {
                return moved; // Fell into a pit
            }
            moved++;
            current = next;
        }
        return moved;
    }

    public record PermutationResult(List<CardType> cards, Position virtualPosition, Direction virtualDirection, int virtualReachedCheckpoint) {}
}
