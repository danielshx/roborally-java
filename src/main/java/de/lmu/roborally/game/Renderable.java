package de.lmu.roborally.game;

import de.lmu.roborally.game.board.Tile;
import javafx.scene.image.Image;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Objects;

/**
 * Interface for objects that can be rendered to an JavaFX ImageUtil.
 */
public interface Renderable {
    Logger logger = LogManager.getLogger(Renderable.class);

    /**
     * Returns the path to the resource that should be rendered.
     *
     * @return the resource path as a string
     *
     * 
     */
    String ressourcePath(Tile tile);

    /**
     * Renders the object to the screen.
     *
     * @return an ImageUtil representing the object
     *
     * 
     */
    default Image render(Tile tile) {
        try {
            return new Image(Objects.requireNonNull(getClass().getResourceAsStream(ressourcePath(tile))));
        } catch (NullPointerException e) {
            logger.error("Resource not found: {}", ressourcePath(tile), e);
            return null;
        }
    }
}
