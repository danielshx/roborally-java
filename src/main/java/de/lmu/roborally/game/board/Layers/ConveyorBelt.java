package de.lmu.roborally.game.board.Layers;

import de.lmu.roborally.common.types.Direction;
import de.lmu.roborally.common.utils.Sleep;
import de.lmu.roborally.game.Game;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.game.board.Tile;
import de.lmu.roborally.game.board.types.Layer;
import lombok.Getter;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Represents a conveyor belt on the game board.
 */
public class ConveyorBelt extends Layer {
    @Getter
    public final int distance;
    @Getter
    private final Direction targetDirection;

    private final List<Direction> inflowDirections = new CopyOnWriteArrayList<>();

    public List<Direction> getInflowDirections() {
        return inflowDirections;
    }

    public ConveyorBelt(Direction targetDirection, List<Direction> inflowDirections, int distance) {
        this.targetDirection = targetDirection;
        this.inflowDirections.addAll(inflowDirections);
        this.distance = distance;
    }

    @Override
    public String ressourcePath(Tile tile) {
        String base = "/de/lmu/roborally/assets/tiles/Elements/Conveyors/ConveyorbeltTypes/";
        String directionStr = capitalize(targetDirection.name()); // e.g. "North"

        // Count and identify inflowing directions
        boolean hasNorthInflow = inflowDirections.contains(Direction.NORTH);
        boolean hasEastInflow = inflowDirections.contains(Direction.EAST);
        boolean hasSouthInflow = inflowDirections.contains(Direction.SOUTH);
        boolean hasWestInflow = inflowDirections.contains(Direction.WEST);
        int inflowCount = inflowDirections.size();

        // Straight conveyor (one inflow direction opposite to target direction)
        if (inflowCount == 1) {
            Direction inflowDir = inflowDirections.get(0);
            if (inflowDir.opposite() == targetDirection) {
                return base + String.format("ConveyorStraight_%d_%s.png", distance, directionStr);
            }

            // Corner (one inflow not opposite to target direction)
            if (targetDirection == Direction.EAST && hasSouthInflow)
                return base + String.format("ConveyorCorner_%d_NorthToEast.png", distance);
            if (targetDirection == Direction.EAST && hasNorthInflow)
                return base + String.format("ConveyorCorner_%d_SouthToEast.png", distance);
            if (targetDirection == Direction.SOUTH && hasWestInflow)
                return base + String.format("ConveyorCorner_%d_EastToSouth.png", distance);
            if (targetDirection == Direction.SOUTH && hasEastInflow)
                return base + String.format("ConveyorCorner_%d_WestToSouth.png", distance);
            if (targetDirection == Direction.WEST && hasNorthInflow)
                return base + String.format("ConveyorCorner_%d_SouthToWest.png", distance);
            if (targetDirection == Direction.WEST && hasSouthInflow)
                return base + String.format("ConveyorCorner_%d_NorthToWest.png", distance);
            if (targetDirection == Direction.NORTH && hasEastInflow)
                return base + String.format("ConveyorCorner_%d_WestToNorth.png", distance);
            if (targetDirection == Direction.NORTH && hasWestInflow)
                return base + String.format("ConveyorCorner_%d_EastToNorth.png", distance);
        }

        // T-shape (two inflow directions perpendicular to target)
        if (inflowCount == 2) {
            // Two perpendicular inflows (east and west) with north target
            if (targetDirection == Direction.NORTH && hasEastInflow && hasWestInflow)
                return base + String.format("ConveyorT_%d_North.png", distance);
            if (targetDirection == Direction.SOUTH && hasEastInflow && hasWestInflow)
                return base + String.format("ConveyorT_%d_South.png", distance);
            if (targetDirection == Direction.EAST && hasNorthInflow && hasSouthInflow)
                return base + String.format("ConveyorT_%d_East.png", distance);
            if (targetDirection == Direction.WEST && hasNorthInflow && hasSouthInflow)
                return base + String.format("ConveyorT_%d_West.png", distance);
        }

        // Asymmetric T (one perpendicular inflow + opposite inflow)
        if (inflowCount >= 1) {
            if (targetDirection == Direction.NORTH && hasWestInflow)
                return base + String.format("ConveyorT_%d_WestToNorth.png", distance);
            if (targetDirection == Direction.NORTH && hasEastInflow)
                return base + String.format("ConveyorT_%d_EastToNorth.png", distance);
            if (targetDirection == Direction.SOUTH && hasWestInflow)
                return base + String.format("ConveyorT_%d_WestToSouth.png", distance);
            if (targetDirection == Direction.SOUTH && hasEastInflow)
                return base + String.format("ConveyorT_%d_EastToSouth.png", distance);
            if (targetDirection == Direction.EAST && hasNorthInflow)
                return base + String.format("ConveyorT_%d_NorthToEast.png", distance);
            if (targetDirection == Direction.EAST && hasSouthInflow)
                return base + String.format("ConveyorT_%d_SouthToEast.png", distance);
            if (targetDirection == Direction.WEST && hasNorthInflow)
                return base + String.format("ConveyorT_%d_NorthToWest.png", distance);
            if (targetDirection == Direction.WEST && hasSouthInflow)
                return base + String.format("ConveyorT_%d_SouthToWest.png", distance);
        }

        // Fallback case
        return base + String.format("ConveyorStraight_%d_%s.png", distance, directionStr);
    }


    @Override
    public void applyEffect(Game game, Player player) {
        logger.debug("Activating conveyor belt for player {}: distance={}, direction={}", player.getClientID(), distance, targetDirection);
        if (distance <= 1) {
            game.moveRobot(player, distance, targetDirection);
        } else {
            var outflowTile = game.getBoard().getGrid()[player.getRobot().getPosition().x()][player.getRobot().getPosition().y()].getNeighboringElement(ConveyorBelt.class, targetDirection);
            if (outflowTile == null) {
                game.moveRobot(player, distance, targetDirection);
            } else {
                // Allow for turning if the next conveyor belt is in another direction
                Sleep.synchronousSleep(200);
                game.moveRobot(player, 1, targetDirection);
                Sleep.synchronousSleep(200);
                game.moveRobot(player, distance - 1, outflowTile.targetDirection);
                Sleep.synchronousSleep(200);

                int rotationSteps = (outflowTile.targetDirection.ordinal() - targetDirection.ordinal() + 4) % 4;
                logger.debug("Rotating robot for player {} by {} steps ({} degrees)", player.getClientID(), rotationSteps, rotationSteps * 90);
                if (rotationSteps == 1) { // 90 degrees clockwise
                    game.rotateClockwise(player, 1);
                } else if (rotationSteps == 2) { // 180 degrees
                    game.rotateClockwise(player, 2);
                } else if (rotationSteps == 3) { // 90 degrees counter-clockwise
                    game.rotateCounterClockwise(player, 1);
                }
            }
        }
    }

    private String capitalize(String name) {
        return name.charAt(0) + name.substring(1).toLowerCase();
    }


}






/*    @Override
    public ImageUtil render(Tile tile) {

        // TODO: This is a naive boilerplate implementation.

        // Get neighboring conveyor belts
        List<ConveyorBelt> neighbors = this.getNeighbors(ConveyorBelt.class, tile);

        // Currently, our tileset only has 4 images for conveyor belts:
        // 1. A straight conveyor belt
        // 2. A corner conveyor belt (right 90)
        // 3. A T-shaped conveyor belt, where the right side points into the conveyor belt direction
        // 4. A T where the left and right side point into the conveyor belt direction

        // Determine which image to use based on the neighbors' directions
        String basePath = "/de/lmu/roborally/assets/images/";
        String imagePath;
        double rotation = 0;

        // Count neighbors that connect to this conveyor belt
        int connectedNeighbors = 0;
        boolean hasNorth = false, hasEast = false, hasSouth = false, hasWest = false;

        // Check if neighbors are connected (pointing to this tile or this tile points to them)
        for (ConveyorBelt neighbor : neighbors) {
            Position neighborPos = new Position(
                    tile.getPosition().x() + neighbor.getDirection().getBasis().x(),
                    tile.getPosition().y() + neighbor.getDirection().getBasis().y()
            );

            // Check if the neighbor's position matches our tile's position + its direction
            // Or if our direction points to the neighbor
            if (neighborPos.equals(tile.getPosition()) ||
                    (tile.getPosition().x() + direction.getBasis().x() == neighborPos.x() &&
                            tile.getPosition().y() + direction.getBasis().y() == neighborPos.y())) {

                connectedNeighbors++;

                // Determine which side the neighbor is on
                if (neighbor.getDirection() == Direction.NORTH || direction == Direction.SOUTH) hasNorth = true;
                if (neighbor.getDirection() == Direction.EAST || direction == Direction.WEST) hasEast = true;
                if (neighbor.getDirection() == Direction.SOUTH || direction == Direction.NORTH) hasSouth = true;
                if (neighbor.getDirection() == Direction.WEST || direction == Direction.EAST) hasWest = true;
            }
        }

        // Decide which image to use based on connection pattern
        if (connectedNeighbors == 1 || (connectedNeighbors == 0)) {
            // Straight conveyor belt
            imagePath = basePath + "conveyor_straight_" + distance + ".png";

            // Set rotation based on direction
            switch (direction) {
                case NORTH -> rotation = 0;
                case EAST -> rotation = 90;
                case SOUTH -> rotation = 180;
                case WEST -> rotation = 270;
            }
        } else if (connectedNeighbors == 2) {
            // Check if it's a corner (two perpendicular directions)
            if ((hasNorth && hasEast) || (hasSouth && hasWest)) {
                imagePath = basePath + "conveyor_corner_" + distance + ".png";

                // Set rotation for corner
                if (hasNorth && hasEast) rotation = 0;
                else if (hasEast && hasSouth) rotation = 90;
                else if (hasSouth && hasWest) rotation = 180;
                else rotation = 270; // hasWest && hasNorth
            } else {
                // It's straight conveyor belt
                imagePath = basePath + "conveyor_straight_" + distance + ".png";

                // Set rotation based on direction
                if (hasNorth || hasSouth) rotation = 0;
                else rotation = 90; // hasEast || hasWest
            }
        } else if (connectedNeighbors == 3) {
            // T-shaped conveyor belt
            imagePath = basePath + "conveyor_t_" + distance + ".png";

            // Set rotation for T-shape
            if (!hasNorth) rotation = 0;
            else if (!hasEast) rotation = 90;
            else if (!hasSouth) rotation = 180;
            else rotation = 270; // !hasWest
        } else {
            // X-shaped conveyor belt (all 4 directions)
            imagePath = basePath + "conveyor_cross_" + distance + ".png";
            rotation = 0; // No rotation needed for cross
        }

        // Create the image with the appropriate rotation
        ImageUtil image = new ImageUtil(Objects.requireNonNull(getClass().getResourceAsStream(imagePath)));

        // If rotation is needed, create a rotated version of the image
        if (rotation != 0) {
            javafx.scene.transform.Rotate rotate = new javafx.scene.transform.Rotate(rotation, image.getWidth() / 2, image.getHeight() / 2);
            javafx.scene.image.ImageView imageView = new javafx.scene.image.ImageView(image);
            imageView.getTransforms().add(rotate);

            // Create a snapshot of the rotated image
            javafx.scene.SnapshotParameters params = new javafx.scene.SnapshotParameters();
            params.setFill(javafx.scene.paint.Color.TRANSPARENT);
            return imageView.snapshot(params, null);
        }

        return image;
    }*/
