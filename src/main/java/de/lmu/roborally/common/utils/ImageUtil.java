package de.lmu.roborally.common.utils;

import javafx.application.Platform;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

import java.util.List;

/**
 * Utility class for image manipulation.
 * Provides methods to rotate and combine images.
 */
public class ImageUtil {
    /**
     * Rotates an image by the specified angle.
     *
     * @param img   the image to rotate
     * @param angle the angle in degrees to rotate the image
     * @return a new Image that is the rotated version of the original image
     */
    public static javafx.scene.image.Image rotateImage(javafx.scene.image.Image img, double angle) {
        int width = (int) img.getWidth();
        int height = (int) img.getHeight();

        // Create a canvas large enough to hold the rotated image
        Canvas canvas = new Canvas(width, height);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Move to center, rotate, move back, then draw the image
        gc.save();
        gc.translate(width / 2.0, height / 2.0);
        gc.rotate(angle);
        gc.translate(-width / 2.0, -height / 2.0);
        gc.drawImage(img, 0, 0);
        gc.restore();

        // Convert canvas content to an ImageUtil
        WritableImage rotated = new WritableImage(width, height);

        Platform.runLater(() -> {
            canvas.snapshot(null, rotated);
        });


        return rotated;
    }

    /**
     * Combines a list of images into a single image.
     * The images are drawn on top of each other in the order they appear in the list.
     *
     * @param images the list of images to combine
     * @return a new Image that is the combination of all provided images
     */
    public static javafx.scene.image.Image combine(List<Image> images) {
        // If no images are available, return a transparent image
        if (images == null || images.isEmpty()) {
            return new WritableImage(1, 1);
        }

        // Calculate the maximum width and height of the images to create a canvas
        Number width = images.stream()
                .mapToDouble(Image::getWidth)
                .max()
                .orElse(0);
        Number height = images.stream()
                .mapToDouble(Image::getHeight)
                .max()
                .orElse(0);

        // Create a canvas with the maximum width and height
        Canvas canvas = new Canvas(width.intValue(), height.intValue());
        for (Image image : images) {
            if (image != null) {
                // Draw each image onto the canvas in the top-left corner
                canvas.getGraphicsContext2D().drawImage(image, 0, 0);
            }
        }

        // Create a WritableImage from the canvas snapshot
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        WritableImage image = new WritableImage(width.intValue(), height.intValue());

        Platform.runLater(() -> canvas.snapshot(params, image));
        return image;
    }
}
