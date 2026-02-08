package de.lmu.roborally.game.board.Layers;

import de.lmu.roborally.common.types.Direction;
import de.lmu.roborally.game.Game;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.game.board.Tile;
import de.lmu.roborally.game.board.types.Layer;
import lombok.Getter;

/**
 * Special tile that allows a robot to reboot.
 */
public class RestartPoint extends Layer {
    @Getter
    private static Direction direction;

    public RestartPoint() {
        direction = Direction.NORTH; // Default direction if not specified
    }

    public RestartPoint(Direction direction) {
        RestartPoint.direction = direction;
    }

    @Override
    public String ressourcePath(Tile tile) {
        switch (direction) {
            case NORTH:
                return "/de/lmu/roborally/assets/tiles/Elements/Spawn/RestartPointNorth.png";
            case EAST:
                return "/de/lmu/roborally/assets/tiles/Elements/Spawn/RestartPointEast.png";
            case SOUTH:
                return "/de/lmu/roborally/assets/tiles/Elements/Spawn/RestartPointSouth.png";
            case WEST:
                return "/de/lmu/roborally/assets/tiles/Elements/Spawn/RestartPointWest.png";
        }

        return "/de/lmu/roborally/assets/tiles/Elements/Spawn/RestartPointNorth.png";
    }

    @Override
    public void applyEffect(Game game, Player player) {
        // No specific effect for the restart point
    }
}
