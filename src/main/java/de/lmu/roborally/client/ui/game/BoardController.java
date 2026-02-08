package de.lmu.roborally.client.ui.game;


import de.lmu.roborally.client.ClientGameModel;
import de.lmu.roborally.client.lib.UIFramework.CommonApplicationCoordinator;
import de.lmu.roborally.client.ui.types.GameUI;
import de.lmu.roborally.common.utils.Sleep;
import de.lmu.roborally.game.board.Board;
import de.lmu.roborally.game.board.Tile;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Controls the rendering and visual updates of the game board.
 * This class is responsible for initializing the board view, rendering the initial state,
 * and updating it in response to changes in the game model.
 */
public class BoardController implements GameUI {
    private static final Logger logger = LogManager.getLogger(BoardController.class);

    /**
     * Executor service for handling board updates in a separate thread to avoid
     * blocking the main application thread.
     */
    private final ExecutorService updateExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Board-Update-Task");
        t.setDaemon(true);
        return t;
    });
    /**
     * Stores the previously rendered images to optimize updates by only changing
     * tiles that have been modified.
     */
    Image[][] oldImages = null;
    /**
     * The current state of the game board being displayed.
     */
    private Board currentBoard;

    /**
     * The GridPane that holds the visual representation of the board tiles.
     */
    @FXML
    private GridPane boardGrid;

    /**
     * A container for the boardGrid, used to manage layout and resizing.
     */
    @FXML
    private StackPane gridContainer;

    /**
     * A 2D array of ImageViews, where each ImageView represents a cell on the board.
     */
    private ImageView[][] cellImageViews;

    /**
     * The size of each cell in the grid, calculated to fit the container.
     */
    private double cellSize;

    /**
     * Highlighter for start position
     */
    private final Map<String, Rectangle> highlightOverlays = new HashMap<>();

    /**
     * Flag to track if resize listeners have been initialized
     */
    private boolean listenersInitialized = false;

    /**
     * Initializes the controller. This method is called automatically by JavaFX.
     */
    public void initialize() {

    }

    /**
     * Initializes and renders the full game board from scratch.
     * This is called once at the start of the game.
     *
     * @param board The board to render.
     */
    public void renderBoard(Board board) {
        if (currentBoard == null) {
            currentBoard = board;
        }

        Tile[][] grid = board.getGrid();
        int width = grid.length;
        
        // Check if grid is empty or invalid
        if (width == 0) {
            logger.error("Board grid is empty or invalid. Cannot render board.");
            return;
        }
        
        int height = grid[0].length;
        
        // Additional safety check for height
        if (height == 0) {
            logger.error("Board grid height is 0. Cannot render board.");
            return;
        }

        // Clear previous content if any
        boardGrid.getChildren().clear();
        boardGrid.getColumnConstraints().clear();
        boardGrid.getRowConstraints().clear();

        // Center the grid in the container
        boardGrid.setAlignment(Pos.CENTER);

        // Setup board size calculation
        setupBoardDimensions(width, height);

        // Pre-render all images at once for better performance
        Image[][] renderedGrid = board.render();

        // Use a more efficient approach to add all cells
        populateBoard(renderedGrid, width, height);

        currentBoard = board;
    }

    /**
     * Sets up the board dimensions based on the container size.
     *
     * @param width  The number of columns in the board.
     * @param height The number of rows in the board.
     */
    private void setupBoardDimensions(int width, int height) {
        // Calculate the cell size based on the container dimensions
        double containerWidth = gridContainer.getWidth();
        double containerHeight = gridContainer.getHeight();

        // If the container size is not yet determined, use max dimensions
        if (containerWidth <= 0) containerWidth = gridContainer.getMaxWidth();
        if (containerHeight <= 0) containerHeight = gridContainer.getMaxHeight();

        // Determine size for square cells
        cellSize = Math.min(containerWidth / width, containerHeight / height);

        // Calculate total grid dimensions
        double gridWidth = cellSize * width;
        double gridHeight = cellSize * height;

        // Set the grid's size to exactly fit the cells
        boardGrid.setPrefSize(gridWidth, gridHeight);

        // Add column constraints
        for (int col = 0; col < width; col++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setMinWidth(0);
            cc.setPrefWidth(cellSize);
            boardGrid.getColumnConstraints().add(cc);
        }

        // Add row constraints
        for (int row = 0; row < height; row++) {
            RowConstraints rc = new RowConstraints();
            rc.setMinHeight(0);
            rc.setPrefHeight(cellSize);
            boardGrid.getRowConstraints().add(rc);
        }

        // Only add listeners once to prevent duplicate listeners that cause drift
        if (!listenersInitialized) {
            gridContainer.widthProperty().addListener((a, b, newVal) -> {
                if (newVal.doubleValue() > 0 && currentBoard != null) {
                    recalculateBoardSize();
                }
            });

            gridContainer.heightProperty().addListener((a, b, newVal) -> {
                if (newVal.doubleValue() > 0 && currentBoard != null) {
                    recalculateBoardSize();
                }
            });

            listenersInitialized = true;
        }
    }

    /**
     * Recalculates the board size when the container size changes.
     * This ensures the board remains properly scaled within its container.
     */
    public void recalculateBoardSize() {
        if (currentBoard == null) return;

        Tile[][] grid = currentBoard.getGrid();
        int width = grid.length;
        
        // Check if grid is empty or invalid
        if (width == 0) {
            logger.error("Board grid is empty or invalid. Cannot recalculate board size.");
            return;
        }
        
        int height = grid[0].length;
        
        // Additional safety check for height
        if (height == 0) {
            logger.error("Board grid height is 0. Cannot recalculate board size.");
            return;
        }

        // Recalculate cell size
        double containerWidth = gridContainer.getWidth();
        double containerHeight = gridContainer.getHeight();
        double newCellSize = Math.min(containerWidth / width, containerHeight / height);

        if (newCellSize <= 0) {
            return;
        }

        cellSize = newCellSize;

        // Update grid dimensions
        double gridWidth = cellSize * width;
        double gridHeight = cellSize * height;

        boardGrid.setPrefSize(gridWidth, gridHeight);

        // Update all cell sizes
        for (javafx.scene.Node node : boardGrid.getChildren()) {
            if (node instanceof StackPane cell) {
                cell.setPrefSize(cellSize, cellSize);
                cell.setMinSize(0, 0);

                // Update the image size
                if (!cell.getChildren().isEmpty() && cell.getChildren().getFirst() instanceof ImageView view) {
                    view.setFitWidth(cellSize);
                    view.setFitHeight(cellSize);
                }
            }
        }

        // Update column and row constraints
        boardGrid.getColumnConstraints().clear();
        boardGrid.getRowConstraints().clear();

        for (int col = 0; col < width; col++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setMinWidth(0);
            cc.setPrefWidth(cellSize);
            boardGrid.getColumnConstraints().add(cc);
        }

        for (int row = 0; row < height; row++) {
            RowConstraints rc = new RowConstraints();
            rc.setMinHeight(0);
            rc.setPrefHeight(cellSize);
            boardGrid.getRowConstraints().add(rc);
        }
    }

    /**
     * Populates the board grid with rendered tile cells.
     *
     * @param renderedGrid The pre-rendered images for each tile.
     * @param width        The width of the board.
     * @param height       The height of the board.
     */
    private void populateBoard(Image[][] renderedGrid, int width, int height) {
        cellImageViews = new ImageView[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                ImageView view = new ImageView(renderedGrid[x][y]);
                view.setPreserveRatio(true);
                view.setFitWidth(cellSize);
                view.setFitHeight(cellSize);
                view.setSmooth(true);

                Rectangle overlay = new Rectangle();
                overlay.setMouseTransparent(true);
                overlay.setVisible(false);
                overlay.setFill(Color.color(1, 1, 0, 0.35));
                overlay.setStroke(Color.GOLD);
                overlay.setStrokeWidth(2.0);




                StackPane cell = new StackPane();
                overlay.widthProperty().bind(cell.widthProperty());
                overlay.heightProperty().bind(cell.heightProperty());
                cell.getChildren().addAll(view, overlay);
                StackPane.setAlignment(overlay, Pos.CENTER);

                highlightOverlays.put(x + "," + y, overlay);



                boardGrid.add(cell, x, y);
                cellImageViews[x][y] = view;
            }
        }
    }

    /**
     * Updates the board display with a new board state.
     * This method runs on a separate thread to avoid blocking the UI.
     * It compares the new state with the old one and only updates the changed tiles.
     *
     * @param newBoard The new board state to update to.
     */
    public void updateBoard(Board newBoard) {
        updateExecutor.submit(() -> {

            if (currentBoard == null) {
                Platform.runLater(() -> renderBoard(newBoard));
                return;
            }
            Platform.runLater(() -> {
                if (newBoard == null) {
                    logger.warn("Received null board update, ignoring.");
                    return;
                }
                Image[][] renderedGrid = newBoard.render();
                try {
                    for (int x = 0; x < renderedGrid.length; x++) {
                        for (int y = 0; y < renderedGrid[0].length; y++) {
                            if (oldImages == null || !oldImages[x][y].equals(renderedGrid[x][y])) {
                                cellImageViews[x][y].setImage(renderedGrid[x][y]);
                            }
                        }
                    }
                    oldImages = renderedGrid;
                    currentBoard = newBoard;

                } catch (Exception e) {
                    logger.error("Error updating board: ", e);
                }
            });
        });
    }

    public void highlightTile(int x, int y) {
        logger.info("Highlighting tile at position ({}, {})", x, y);
        Platform.runLater(() -> {
            highlightOverlays.values().forEach(r -> r.setVisible(false));

            Rectangle overlay = highlightOverlays.get(x + "," + y);
            if (overlay != null) {
                overlay.setVisible(true);
            } else {
                logger.warn("No overlay found for position ({}, {})", x, y);
            }
        });
    }

    private boolean initialBoardResize = false;
    /**
     * Sets the client game model and registers for board updates.
     *
     * @param model The client game model.
     */
    @Override
    public void setClientGameModel(ClientGameModel model) {

        // Register for board updates from the model
        model.board.onChange(this::updateBoard);

        // If the model already has a board, render it
        if (model.board.get() != null) {
            renderBoard(model.board.get());
        }
        model.board.onChange(unused -> {
            if (!initialBoardResize && model.board.get() != null) {
                initialBoardResize = true;
                logger.info("Board resize detected, recalculating board size.");
                Timeline timeline = new Timeline();
                timeline.setCycleCount(Timeline.INDEFINITE);
                timeline.getKeyFrames().add(new javafx.animation.KeyFrame(javafx.util.Duration.millis(250), e -> recalculateBoardSize()));
                timeline.play();
            }
        });
    }

    /**
     * Sets the application coordinator. This is not used in this controller.
     *
     * @param coordinator The application coordinator.
     */
    @Override
    public void setCoordinator(CommonApplicationCoordinator coordinator) {
        // Not used in this controller, but required by the interface
    }

    /**
     * Gets the path to the FXML resource for this view.
     *
     * @return The resource path for the Board.fxml file.
     */
    @Override
    public String getResourcePath() {
        return "/de/lmu/roborally/view/Board.fxml";
    }

    public void clearAllHighlights() {
        Platform.runLater(() -> {
            highlightOverlays.values().forEach(r -> r.setVisible(false));
        });
    }
}
