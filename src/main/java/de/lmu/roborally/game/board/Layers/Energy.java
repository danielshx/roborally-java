package de.lmu.roborally.game.board.Layers;

import de.lmu.roborally.game.Game;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.game.board.Tile;
import de.lmu.roborally.game.board.types.Layer;
import de.lmu.roborally.network.message.EnergySource;
import lombok.Getter;
import lombok.Setter;

/**
 * Represents an energy space on the board where robots can gain energy.
 */
public class Energy extends Layer {

    @Getter
    @Setter
    public boolean isFull = true; // Indicates if there is energy available

    @Override
    public String ressourcePath(Tile tile) {
        if (isFull) {
            return "/de/lmu/roborally/assets/tiles/Elements/Power/EnergySpace.png";
        } else {
            return "/de/lmu/roborally/assets/tiles/Elements/Power/EnergySpaceEmpty.png";
        }
    }

    @Override
    public void applyEffect(Game game, Player player) {
        if (isFull) {
            game.updateEnergyCubes(player, 1, EnergySource.ENERGY_SPACE);
            isFull = false;
        }
    }
}
