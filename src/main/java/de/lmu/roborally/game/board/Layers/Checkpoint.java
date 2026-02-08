package de.lmu.roborally.game.board.Layers;

import de.lmu.roborally.game.Game;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.game.board.Tile;
import de.lmu.roborally.game.board.types.Layer;
import lombok.Getter;

/**
 * Represents a checkpoint on the game board.
 * Once all checkpoints are reached, in order, the game is won.
 */
public class Checkpoint extends Layer {

    @Getter
    private final int CheckPointNumber;

    public Checkpoint(int CheckPointNumber) {
        this.CheckPointNumber = CheckPointNumber;
    }

    @Override
    public String ressourcePath(Tile tile) {
        if (CheckPointNumber >= 1 && CheckPointNumber <= 5) {
            String[] checkpointNames = {"one", "two", "three", "four", "five"};
            return "/de/lmu/roborally/assets/tiles/Elements/Checkpoints/checkpoint-tile-" + checkpointNames[CheckPointNumber - 1] + ".png";
        }
        // Fallback
        return "de/lmu/roborally/assets/tiles/Elements/Checkpoints/checkpoint-tile-one.png";
    }

    @Override
    public void applyEffect(Game game, Player player) {
        game.handleCheckPointReached(player, CheckPointNumber);

    }
}
