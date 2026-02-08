package de.lmu.roborally.game.board.parser;

import de.lmu.roborally.common.types.Direction;
import de.lmu.roborally.common.types.Position;
import de.lmu.roborally.game.board.Board;
import de.lmu.roborally.game.board.Layers.*;
import de.lmu.roborally.game.board.Tile;
import de.lmu.roborally.network.message.map.BoardType;
import de.lmu.roborally.network.message.map.Field;
import de.lmu.roborally.network.message.map.FieldType;
import de.lmu.roborally.network.message.map.Orientation;
import de.lmu.roborally.network.message.payload.lobby.GameStartedPayload;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Parser for game boards using the Field-based implementation
 */
public class MapParser {

    /**
     * Creates a Board object from the GameStartedPayload
     *
     * @param payload The GameStartedPayload containing game map data
     *
     * @return A new Board object populated with data from the payload
     *
     *
     */
    public static Board createBoardFromPayload(GameStartedPayload payload) {
        Field[][][] gameMap = payload.getGameMap();

        // Determine board dimensions
        int width = gameMap.length;
        int height = (width > 0) ? gameMap[0].length : 0;

        Board board = new Board(width, height);

        // Lists for special tiles
        Map<String, List<Tile>> specialTiles = new HashMap<>();
        specialTiles.put("blueConveyor", new ArrayList<>());
        specialTiles.put("greenConveyor", new ArrayList<>());
        specialTiles.put("pushPanel", new ArrayList<>());
        specialTiles.put("gear", new ArrayList<>());
        specialTiles.put("laser", new ArrayList<>());
        specialTiles.put("energy", new ArrayList<>());
        specialTiles.put("checkpoint", new ArrayList<>());
        specialTiles.put("spawn", new ArrayList<>());
        specialTiles.put("reboot", new ArrayList<>());
        specialTiles.put("antenna", new ArrayList<>());

        // Process the game map
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {

                if (gameMap[x][y] == null || gameMap[x][y].length == 0) {
                    continue; // Skip empty tiles
                }
                Position position = new Position(x, y);
                Tile tile = new Tile(position);
                board.getGrid()[x][y] = tile;

                for (int layerI = 0; layerI < gameMap[x][y].length; layerI++) {
                    if (gameMap[x][y][layerI] == null) {
                        continue; // Skip empty layers
                    }


                    // Process the field at this position
                    Field field = gameMap[x][y][layerI];
                    processField(tile, field, specialTiles);

                    tile.setBoardRef(board);
                }

                if (!tile.getLayer().isEmpty() && tile.getLayer().stream().noneMatch(layer -> layer instanceof EmptyField)) {
                    tile.getLayer().addFirst(new EmptyField());
                }
            }
        }

        // Set special tile collections on the board
        board.setBlueConveyorTiles(specialTiles.get("blueConveyor").toArray(new Tile[0]));
        board.setGreenConveyorTiles(specialTiles.get("greenConveyor").toArray(new Tile[0]));
        board.setPushPlateTiles(specialTiles.get("pushPanel").toArray(new Tile[0]));
        board.setGearTiles(specialTiles.get("gear").toArray(new Tile[0]));
        board.setLaserTiles(specialTiles.get("laser").toArray(new Tile[0]));
        board.setEnergySpaceTiles(specialTiles.get("energy").toArray(new Tile[0]));
        board.setCheckpointTiles(specialTiles.get("checkpoint").toArray(new Tile[0]));
        board.setSpawnTiles(specialTiles.get("spawn").toArray(new Tile[0]));
        board.setRebootTiles(specialTiles.get("reboot").toArray(new Tile[0]));

        // Set priority antenna tile if found
        if (!specialTiles.get("antenna").isEmpty()) {
            board.setPriorityAntennaTile(specialTiles.get("antenna").getFirst());
        }

        return board;
    }

    /**
     * Processes a field and updates the tile and special tiles collections accordingly
     *
     * @param tile         The tile to update
     * @param field        The field data to process
     * @param specialTiles Collections of special tiles to update
     *
     * 
     */
    private static void processField(Tile tile, Field field, Map<String, List<Tile>> specialTiles) {
        FieldType type = field.getType();
        BoardType boardType = field.getIsOnBoard();

        tile.setOnBoard(boardType);

        // Set the appropriate ground element based on field type
        switch (type) {
            case EMPTY:
                tile.getLayer().add(new EmptyField());
                break;

            case START_POINT:
                StartPoint startPoint = new StartPoint();
                tile.getLayer().add(startPoint);
                specialTiles.get("spawn").add(tile);
                break;

            case CONVEYOR_BELT: {
                Direction targetDir = fromOrientationEnum(field.getOrientations().getFirst());
                List<Direction> inflowDirections = field.getOrientations().subList(1, field.getOrientations().size())
                        .stream()
                        .map(MapParser::fromOrientationEnum)
                        .toList();
                int speed = field.getSpeed();

                ConveyorBelt conveyor = new ConveyorBelt(targetDir, inflowDirections, speed);
                tile.getLayer().add(conveyor);

                if (speed == 2) {
                    specialTiles.get("blueConveyor").add(tile);
                } else {
                    specialTiles.get("greenConveyor").add(tile);
                }
                break;
            }

            case PUSH_PANEL: {
                if (field.getOrientations() != null && !field.getOrientations().isEmpty()) {
                    Direction dir = fromOrientationEnum(field.getOrientations().get(0));
                    List<Integer> regs = field.getRegisters() != null ? field.getRegisters() : List.of();
                    PushPanel pushPanel = new PushPanel(dir, regs, 1);
                    tile.getLayer().add(pushPanel);
                    specialTiles.get("pushPanel").add(tile);
                }
                break;
            }

            case GEAR:
                Gear gear = new Gear(field.getOrientations().contains(Orientation.CLOCKWISE));
                tile.getLayer().add(gear);
                specialTiles.get("gear").add(tile);
                break;

            case PIT:
                tile.getLayer().add(new Pit());
                break;

            case ENERGY_SPACE:
                tile.getLayer().add(new Energy());
                specialTiles.get("energy").add(tile);
                break;

            case WALL: {
                if (field.getOrientations() != null) {
                    tile.getLayer().add(new Wall(field.getOrientations().stream().map(MapParser::fromOrientationEnum).toList()));
                }
                break;
            }

            case LASER: {
                if (field.getOrientations() != null) {
                    for (Orientation orientation : field.getOrientations()) {
                        Direction dir = fromOrientationEnum(orientation);
                        int strength = field.getCount(); // Anzahl der Laserstrahlen
                        Laser laser = new Laser(dir, strength);
                        tile.getLayer().add(laser);
                    }
                }
                specialTiles.get("laser").add(tile);
                break;
            }

            case ANTENNA:
                tile.getLayer().add(new Antenna(Direction.fromOrientation(field.getOrientations().getFirst())));
                specialTiles.get("antenna").add(tile);
                break;

            case CHECK_POINT:
                Checkpoint checkpoint = new Checkpoint(field.getCount());
                tile.getLayer().add(checkpoint);
                specialTiles.get("checkpoint").add(tile);
                break;

            case RESTART_POINT:
                Direction restartDirection = field.getOrientations() != null && !field.getOrientations().isEmpty()
                        ? fromOrientationEnum(field.getOrientations().getFirst())
                        : Direction.NORTH; // Default direction if not specified
                tile.getLayer().add(new RestartPoint(restartDirection));
                specialTiles.get("reboot").add(tile);
                break;
        }
    }

    /**
     * Maps an {@link Orientation} to a {@link Direction}.
     * Only TOP, RIGHT, BOTTOM, and LEFT are supported.
     *
     * @param orientation the orientation to convert
     *
     * @return the matching direction
     *
     * @throws IllegalArgumentException if unsupported
     */

    private static Direction fromOrientationEnum(Orientation orientation) {
        return switch (orientation) {
            case TOP -> Direction.NORTH;
            case RIGHT -> Direction.EAST;
            case BOTTOM -> Direction.SOUTH;
            case LEFT -> Direction.WEST;
            case CLOCKWISE, COUNTERCLOCKWISE ->
                    throw new IllegalArgumentException("Invalid orientation for directional conversion: " + orientation);
        };
    }

}
