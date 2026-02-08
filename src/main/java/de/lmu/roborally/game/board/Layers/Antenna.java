package de.lmu.roborally.game.board.Layers;

import de.lmu.roborally.common.types.Direction;
import de.lmu.roborally.common.types.Position;
import de.lmu.roborally.game.Game;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.game.Robot;
import de.lmu.roborally.game.board.Board;
import de.lmu.roborally.game.board.Tile;
import de.lmu.roborally.game.board.types.Layer;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * Represents an antenna on the game board.
 */
public class Antenna extends Layer {

    @Getter
    @Setter
    private static Direction direction;

    public Antenna(Direction direction) {
        Antenna.direction = direction;
    }

    public Antenna() {
        // Default constructor for serialization/deserialization
    }

    /**
     * Determines the order of players based on their robots' positions on the board relative to the antenna.
     *
     * @param board
     * @param players
     *
     * @return List of players ordered by their robots' positions relative to the antenna.
     *
     * 
     */
    public static List<Player> getPlayerOrder(Board board, List<Player> players) {
        // This method should return the order of players based on their robots' positions

        // Sort by the distance to the antenna and then clockwise direction around the antenna starting from the direction of the antenna

        if (players.isEmpty() || board == null) {
            return List.of();
        }

        Position antennaPosition = board.getPriorityAntennaTile().getPosition();

        return players.stream()
                .sorted((p1, p2) -> {
                    Robot r1 = p1.getRobot();
                    Robot r2 = p2.getRobot();

                    int distance1 = antennaPosition.manhattanDistance(r1.getPosition());
                    int distance2 = antennaPosition.manhattanDistance(r2.getPosition());

                    if (distance1 != distance2) {
                        return Integer.compare(distance1, distance2);
                    }
                    // If distances are equal
                    // Trick: Virtually turn the antenna clockwise and then one space forward
                    // This will give the next player in clockwise order

                    Direction virtualDirection = Direction.values()[(r1.getDirection().ordinal() + 1) % Direction.values().length];
                    Position virtualPosition1 = new Position(
                            r1.getPosition().x() + virtualDirection.getBasis().x(),
                            r1.getPosition().y() + virtualDirection.getBasis().y()
                    );

                    int distanceVirtual1 = antennaPosition.manhattanDistance(virtualPosition1);
                    int distanceVirtual2 = antennaPosition.manhattanDistance(r2.getPosition());

                    if (distanceVirtual1 != distanceVirtual2) {
                        return Integer.compare(distanceVirtual1, distanceVirtual2);
                    }

                    // If still equal, I was wrong about this trick, and a more robust solution is needed
                    // For now, we will raise an exception
                    throw new IllegalStateException("Players are at the same distance from the antenna and in the same direction, " +
                            "cannot determine order. Faulty implementation of getPlayerOrder() method.");

                })
                .toList();
    }

    @Override
    public String ressourcePath(Tile tile) {
        return switch (direction) {
            case NORTH -> "/de/lmu/roborally/assets/tiles/Elements/Antenna/NORTH.png";
            case EAST -> "/de/lmu/roborally/assets/tiles/Elements/Antenna/EAST.png";
            case SOUTH -> "/de/lmu/roborally/assets/tiles/Elements/Antenna/SOUTH.png";
            case WEST -> "/de/lmu/roborally/assets/tiles/Elements/Antenna/WEST.png";
            default -> throw new IllegalArgumentException("Invalid direction for antenna: " + direction);
        };
    }

    @Override
    public void applyEffect(Game game, Player player) {
        // The antenna does not apply any effect to the robot directly.
        // It is used to determine the order of players based on their robots' positions.
    }
}
