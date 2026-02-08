package de.lmu.roborally.game.board;

import com.google.gson.Gson;
import de.lmu.roborally.common.types.Direction;
import de.lmu.roborally.common.types.Position;
import de.lmu.roborally.common.utils.ImageUtil;
import de.lmu.roborally.game.Renderable;
import de.lmu.roborally.game.Robot;
import de.lmu.roborally.game.board.types.Layer;
import de.lmu.roborally.network.message.map.BoardType;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import lombok.Getter;
import lombok.Setter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Getter
public class Tile {
    protected static final Map<String, Image> tileCache = new ConcurrentHashMap<>();
    private static final Logger logger = LogManager.getLogger(Tile.class);
    private final Position position; // Position of the tile on the board, used for rendering and game logic
    @Setter
    protected Board boardRef; // Reference to the board this tile belongs to
    @Setter
    @Getter
    private BoardType onBoard;
    @Setter
    private List<Layer> layer = new CopyOnWriteArrayList<>(); // List of layers on this tile, can include walls, lasers, etc.
    @Setter
    @Getter
    private Robot robot;

    public Tile(Position position) {
        this.position = position;
    }

    /**
     * Renders the tile as an image.
     * This method is responsible for creating a visual representation of the tile,
     * including its ground element and edge elements and any robot that might be on it.
     * <p>
     * The current implementation is extremely naive and inefficient.
     *
     * @return An ImageUtil representing the current state of the tile.
     *
     * 
     */
    public Image render() {
        List<Renderable> r = new ArrayList<>(layer);
        r.addFirst(robot);
        r.add(robot);

        Gson gson = new Gson();

        record RCache(String name, Renderable r) {
        }

        var Identifier = r.stream().filter(Objects::nonNull).map(m -> new RCache(m.getClass().getSimpleName(), m)).toList();

        // Check if the tile has been rendered before and cached
        if (tileCache.containsKey(gson.toJson(Identifier)) && robot == null) {
            return tileCache.get(gson.toJson(Identifier));
        }

        if (robot != null) {
            // If a robot is present, ensure it is rendered last
            //logger.info("Rendering tile with robot: " + robot);

        }

        // Filter out nulls and render each element to an ImageUtil
        Image[] images = r.stream()
                .filter(Objects::nonNull)
                .map(element -> element.render(this))
                .filter(Objects::nonNull) // Filter out null images
                .toArray(Image[]::new);

        // If no images are available, return a transparent image
        if (images.length == 0) {
            return new WritableImage(1, 1);
        }

        Image image = ImageUtil.combine(List.of(images));

        // Cache the rendered image for future use
        if (robot == null) {
            tileCache.put(gson.toJson(Identifier), image);
        }

        if (tileCache.size() > 512) {
            // Limit the cache size to 512 entries
            tileCache.entrySet().stream()
                    .limit(tileCache.size() - 512)
                    .forEach(entry -> tileCache.remove(entry.getKey()));
        }

        return image;
    }

    /**
     * Retrieves a neighboring element of the specified type in the given direction.
     * This method checks the neighboring tile based on the current tile's position
     * and the specified direction.
     * <p>
     *
     * @param type      The class type of the element to retrieve (e.g., Wall, Laser, etc.).
     *                  If null, the method will log a warning and return null.
     * @param direction The direction to look for the neighboring element.
     *                  If null, the method will log a warning and return null.
     *
     * 
     **/
    public <T extends Layer> T getNeighboringElement(Class<T> type, Direction direction) {
        if (type == null || direction == null) {
            logger.warn("Type or direction is null, cannot get neighboring element.");
            return null;
        }

        Position pos = getPosition().add(direction.getBasis());

        if (pos.x() < 0 || pos.y() < 0 || pos.x() >= boardRef.getGrid().length || pos.y() >= boardRef.getGrid()[0].length) {
            return null; // Out of bounds
        }

        Tile neighbor = boardRef.getGrid()[pos.x()][pos.y()];
        if (neighbor == null) {
            return null;
        }

        for (Layer layer : neighbor.getLayer()) {
            if (type.isInstance(layer)) {
                return type.cast(layer);
            }
        }
        return null;
    }

    /**
     * Checks if there is a neighboring element of the specified type in the given direction.
     * This method uses getNeighboringElement to determine if such an element exists.
     *
     * @param type      The class type of the element to check for (e.g., Wall, Laser, etc.).
     *                  If null, the method will log a warning and return false.
     * @param direction The direction to check for the neighboring element.
     *                  If null, the method will log a warning and return false.
     *
     * @return true if a neighboring element of the specified type exists in the given direction, false otherwise.
     */
    public <T extends Layer> boolean hasNeighboringElement(Class<T> type, Direction direction) {
        return getNeighboringElement(type, direction) != null;
    }

    /**
     * Retrieves all neighboring directions where a layer of the specified type exists.
     * This method iterates through all possible directions and checks for the presence
     * of the specified layer type in each direction.
     *
     * @param type The class type of the layer to check for (e.g., Wall, Laser, etc.).
     *             If null, the method will log a warning and return an empty array.
     *
     * @return An array of Direction objects representing the directions where the specified layer type exists.
     */
    public <T extends Layer> Direction[] getNeighboringDirection(Class<T> type) {
        if (type == null) {
            logger.warn("Type is null, cannot get neighboring directions.");
            return new Direction[0];
        }

        List<Direction> directions = new ArrayList<>();
        for (Direction direction : Direction.values()) {
            if (hasNeighboringElement(type, direction)) {
                directions.add(direction);
            }
        }
        return directions.toArray(new Direction[0]);
    }

    /**
     * Retrieves all layers of the specified type from this tile.
     * This method filters the tile's layers based on the provided type.
     *
     * @param type The class type of the layer to retrieve (e.g., Wall, Laser, etc.).
     *             If null, the method will log a warning and return an empty list.
     *
     * @return A list of layers of the specified type present on this tile.
     */
    public <T extends Layer> List<T> getLayer(Class<T> type) {
        return layer.stream()
                .filter(type::isInstance)
                .map(type::cast)
                .toList();
    }
}