package de.lmu.roborally.game.board;

import javafx.scene.image.Image;
import lombok.Getter;
import lombok.Setter;

import java.util.Arrays;
import java.util.Objects;

public class Board {

    @Getter
    private final Tile[][] grid;
    @Getter
    @Setter
    private Tile priorityAntennaTile;
    @Setter
    @Getter
    private Tile[] spawnTiles;
    @Getter
    @Setter
    private Tile[] rebootTiles;
    @Getter
    @Setter
    private Tile[] blueConveyorTiles;
    @Setter
    @Getter
    private Tile[] greenConveyorTiles;
    @Setter
    @Getter
    private Tile[] pushPlateTiles;
    @Setter
    @Getter
    private Tile[] gearTiles;
    @Setter
    @Getter
    private Tile[] laserTiles;
    @Setter
    @Getter
    private Tile[] energySpaceTiles;
    @Setter
    @Getter
    private Tile[] checkpointTiles;

    /**
     * Creates a new board with the specified dimensions.
     *
     * @param width  The width of the board
     * @param height The height of the board
     */
    public Board(int width, int height) {
        this.grid = new Tile[width][height];
    }

    public Image[][] render() {
        return Arrays
                .stream(grid)
                .parallel()
                .map(tiles ->
                        Arrays
                                .stream(tiles)
                                .filter(Objects::nonNull)
                                .map(Tile::render)
                                .toArray(Image[]::new))
                .toArray(Image[][]::new);
    }
}
