package de.lmu.roborally.game.board.Layers;

import de.lmu.roborally.common.types.Direction;
import de.lmu.roborally.game.Game;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.game.board.Tile;
import de.lmu.roborally.game.board.types.Layer;
import lombok.Getter;

import java.util.List;

public class Laser extends Layer {
    private final Direction direction;

    @Getter
    private final int strength;

    public Laser(Direction direction, int strength) {
        this.direction = direction;
        this.strength = strength;
    }

    // Implemented: Damage reporting via Game class
    @Override
    public void applyEffect(Game game, Player player) {
        game.takeDamage(player, strength);

        // Optional: Additional laser-specific effects here
        logger.info("Laser deals " + strength + " damage to " + player.getName());
    }

    @Override
    public String ressourcePath(Tile tile) {
        // Laser assets names:
        // Laser[1,2,3][nothing|H].png for (horizontal) lasers
        // Laser[1,2,3]Wall[North|East|South|West].png Lasers attached to walls with the direction being the firing direction

        String offest = "/de/lmu/roborally/assets/tiles/Elements/Lasers/" + "Laser" + strength + "/";
        String strengthStr = String.valueOf(strength);
        String directionStr = direction.name().toUpperCase();

        List<Wall> walls = tile.getLayer(Wall.class);
        List<Laser> lasers = tile.getLayer(Laser.class);

        if (walls.isEmpty()) {
            // Laser is not detached to a wall; decide if it is shot horizontal or vertical
            if (direction == Direction.NORTH || direction == Direction.SOUTH) {
                return offest + "Laser" + strengthStr + ".png";
            } else {
                return offest + "Laser" + strengthStr + "H.png";
            }
        } else {
            // If laser and wall direction are opposites, the laser is attached to a wall, otherwise the laser shoots
            // into the wall and is not attached to it

            // Check if the tile contains two lasers (relevant for Extra Crispy map)
            // This happens when two lasers are each attached to an opposite wall
            if (lasers.size() == 2) {
                // In this case do not show the laser shot from the opposite direction
                return offest + "Laser" + strengthStr + "Wall" + walls.getFirst().getDirections().getFirst().opposite() + ".png";
            }

            // On our maps, all tiles that contain a laser have at most one wall, so it is enough to check the first wall
            if (walls.getFirst().getDirections().contains(direction.opposite())) {
                // Laser is attached to wall
                return offest + "Laser" + strengthStr + "Wall" + directionStr + ".png";
            } else if (walls.getFirst().getDirections().contains(direction)) {
                // Laser is not attached to wall
                if (direction == Direction.NORTH || direction == Direction.SOUTH) {
                    return offest + "Laser" + strengthStr + directionStr + ".png";
                } else {
                    return offest + "Laser" + strengthStr + directionStr + "H.png";
                }
            } else {
                // This is for tiles that contain a wall and laser, but they do not interact with each other;
                // not relevant for our maps
                return "";
            }
        }
    }

}