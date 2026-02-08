package de.lmu.roborally.game.board.Layers;

import de.lmu.roborally.game.Game;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.game.board.Tile;
import de.lmu.roborally.game.board.types.Layer;

/**
 * Represents a gear element on the board that rotates the robot
 */
public class Gear extends Layer {

    private final boolean clockwise;

    public Gear(boolean clockwise) {
        this.clockwise = clockwise;
    }

    public boolean isClockwise() {
        return clockwise;
    }

    @Override
    public String ressourcePath(Tile tile) {
        return clockwise
                ? "/de/lmu/roborally/assets/tiles/Elements/Gears/GearClockwise.png"
                : "/de/lmu/roborally/assets/tiles/Elements/Gears/GearCounterclockwise.png";
    }

    @Override
    public void applyEffect(Game game, Player player) {
        if (clockwise) {
            game.rotateClockwise(player, 1);
        } else {
            game.rotateCounterClockwise(player, 1);
        }
    }
}
