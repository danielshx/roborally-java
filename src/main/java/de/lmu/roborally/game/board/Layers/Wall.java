package de.lmu.roborally.game.board.Layers;

import de.lmu.roborally.common.types.Direction;
import de.lmu.roborally.game.Game;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.game.board.Tile;
import de.lmu.roborally.game.board.types.Layer;

import java.util.List;

// Wall assets names:
// WallStraigt[North|East|South|West].png
// WallCorner[NorthEast|SouthEast|SouthWest|NorthWest].png

/**
 * Represents a Wall on the board, which can be oriented in one or two directions.
 */
public class Wall extends Layer {
    private final List<Direction> directions;

    public Wall(List<Direction> direction) {
        this.directions = direction;
    }

    @Override
    public String ressourcePath(Tile tile) {
        var offest = "/de/lmu/roborally/assets/tiles/Elements/Walls/";

        if (directions.size() == 1) {
            var dirName = directions.get(0).name().toLowerCase();
            dirName = dirName.substring(0, 1).toUpperCase() + dirName.substring(1);

            return offest + "WallStraight" + dirName + ".png";
        } else if (directions.size() == 2 && areAdjacent(directions)) {
            var dir1 = directions.get(0).name().toLowerCase();
            var dir2 = directions.get(1).name().toLowerCase();
            String cornerName;

            if (dir1.equals("north") && dir2.equals("east")) {
                cornerName = "NorthEast";
            } else if (dir1.equals("south") && dir2.equals("east")) {
                cornerName = "SouthEast";
            } else if (dir1.equals("south") && dir2.equals("west")) {
                cornerName = "SouthWest";
            } else if (dir1.equals("north") && dir2.equals("west")) {
                cornerName = "NorthWest";
            } else {
                throw new IllegalArgumentException("Invalid wall directions: " + directions);
            }

            return offest + "WallCorner" + cornerName + ".png";
        } else {
            throw new IllegalArgumentException("Invalid wall directions: " + directions);
        }
    }

    private boolean areAdjacent(List<Direction> dirs) {
        return dirs.contains(Direction.NORTH) && dirs.contains(Direction.EAST) ||
                dirs.contains(Direction.EAST) && dirs.contains(Direction.SOUTH) ||
                dirs.contains(Direction.SOUTH) && dirs.contains(Direction.WEST) ||
                dirs.contains(Direction.WEST) && dirs.contains(Direction.NORTH);
    }

    public List<Direction> getDirections() {
        return directions;
    }

    @Override
    public void applyEffect(Game game, Player player) {

    }
}
