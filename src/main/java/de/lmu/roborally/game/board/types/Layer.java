package de.lmu.roborally.game.board.types;

import de.lmu.roborally.common.types.Direction;
import de.lmu.roborally.common.types.Position;
import de.lmu.roborally.game.Game;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.game.Renderable;
import de.lmu.roborally.game.board.Tile;

import java.util.Arrays;
import java.util.List;

/**
 * Represents a ground element of a game board tile, e.g. pit, checkpoint, gear.
 */
public abstract class Layer implements Renderable {
    /**
     * Executes the effect of this ground element on the given robot.
     * Is called when the field is entered.
     *
     * @param player the affected player
     *
     * 
     */
    public abstract void applyEffect(Game game, Player player);

    /**
     * Returns all neighbors of the specified type that are around the given tile.
     *
     * @param type the type of the neighbor to search for
     * @param tile the tile around which the neighbors are searched
     * @param <T>  the type of the neighbor to search for
     *
     * @return a list of neighbors of the specified type
     *
     * 
     */
    public <T extends Layer> List<T> getNeighbors(Class<T> type, Tile tile) {
        Position pos = tile.getPosition();
        Tile[][] grid = tile.getBoardRef().getGrid();

        return Arrays
                .stream(Direction.values())
                .parallel()
                .map(Direction::getBasis) // Get the direction vectors
                .map(dir -> new Position(pos.x() + dir.x(), pos.y() + dir.y())) // Calculate the neighbor position
                .filter(neighborPos -> neighborPos.x() >= 0 && neighborPos.x() < grid.length && // Check bounds
                        neighborPos.y() >= 0 && neighborPos.y() < grid[0].length)
                .map(neighborPos -> grid[neighborPos.x()][neighborPos.y()].getLayer())
                .filter(type::isInstance) // Filter by the specified type
                .map(type::cast) // Cast to the specified type
                .toList(); // Collect into a list
    }
}
