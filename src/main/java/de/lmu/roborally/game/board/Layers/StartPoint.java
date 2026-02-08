package de.lmu.roborally.game.board.Layers;

import de.lmu.roborally.game.Game;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.game.board.Tile;
import de.lmu.roborally.game.board.types.Layer;

/**
 * A StartPoint is a special ground element that represents the starting position of a robot on the board.
 */
public class StartPoint extends Layer {
    @Override
    public String ressourcePath(Tile tile) {
        return "/de/lmu/roborally/assets/tiles/Elements/Spawn/StartPoint.png";
    }

    @Override
    public void applyEffect(Game game, Player player) {

    }
}
