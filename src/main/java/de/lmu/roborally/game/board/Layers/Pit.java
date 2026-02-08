package de.lmu.roborally.game.board.Layers;

import de.lmu.roborally.game.Game;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.game.board.Tile;
import de.lmu.roborally.game.board.types.Layer;

/**
 * A Pit is a type of Layer that destroys any Robot that steps on it.
 */
public class Pit extends Layer {
    @Override
    public String ressourcePath(Tile tile) {
        return "/de/lmu/roborally/assets/tiles/Elements/Pits/Pit(1).png";
    }

    @Override
    public void applyEffect(Game game, Player player) {
        game.destroyRobot(player);
    }
}
