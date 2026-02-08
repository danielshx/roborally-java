package de.lmu.roborally.game.board.Layers;

import de.lmu.roborally.game.Game;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.game.board.Tile;
import de.lmu.roborally.game.board.types.Layer;

/**
 * Represents an empty field on the game board.
 *
 * Note: This class should be replaced with since storing an empty field is a waste of memory and instruction cycles.
 */
public class EmptyField extends Layer {
    @Override
    public String ressourcePath(Tile tile) {
        return "/de/lmu/roborally/assets/tiles/Elements/EmptyTile.png";
    }

    @Override
    public void applyEffect(Game game, Player player) {
        // No effect for empty fields
    }
}
