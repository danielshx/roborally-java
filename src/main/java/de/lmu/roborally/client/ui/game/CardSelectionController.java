package de.lmu.roborally.client.ui.game;

import de.lmu.roborally.client.ClientGameModel;
import de.lmu.roborally.client.lib.CardTypeRessource;
import de.lmu.roborally.client.lib.UIFramework.CommonApplicationCoordinator;
import de.lmu.roborally.client.ui.Util;
import de.lmu.roborally.client.ui.types.GameUI;
import de.lmu.roborally.network.message.CardType;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;

/**
 * Controls the card selection UI, displaying available cards in the player's hand
 * and allowing them to select cards for programming registers.
 */
public class CardSelectionController implements GameUI {
    private static final Logger logger = LogManager.getLogger(CardSelectionController.class);

    // Player information display
    public Label playerNameLabel;
    public Label robotNameLabel;
    public ImageView robotImage;
    public Label energyLabel;
    public Label checkpointLabel;
    public Label yourTurnLabel;

    public ProgressBar timerProgressBar;

    // Card selection area
    public HBox handContainer;
    public HBox selectedCardsContainer;
    public VBox cardSelectionArea;
    public Label instructionLabel;

    // Card stacks display
    public ImageView drawingStack;
    public ImageView discardStack;

    private final int TIMER_DURATION_SECONDS = 30;
    private ClientGameModel clientGameModel;
    private List<CardType> selectedCards = new ArrayList<>(Collections.nCopies(5, null));
    private Map<ImageView, CardType> cardToTypeMap = new HashMap<>();
    private Map<CardType, ImageView> typeToCardMap = new HashMap<>();

    /**
     * Sets the client game model and initializes listeners for UI updates.
     */
    @Override
    public void setClientGameModel(ClientGameModel model) {
        this.clientGameModel = model;

        // Initialize timer progress listener
        setupTimerProgressBar();

        // Update player information
        clientGameModel.username.onChange(unused -> Platform.runLater(this::updatePlayerInfo));
        clientGameModel.robots.onChange(unused -> Platform.runLater(this::updateRobotInfo));
        clientGameModel.energyCubes.onChange(unused -> Platform.runLater(this::updateEnergyDisplay));
        clientGameModel.checkpointCount.onChange(unused -> Platform.runLater(this::updateCheckpointDisplay));
        clientGameModel.ourTurn.onChange(unused -> Platform.runLater(this::updateTurnDisplay));

        // Update card displays
        clientGameModel.hand.onChange(unused -> Platform.runLater(this::updateHandDisplay));
        clientGameModel.discardStack.onChange(unused -> Platform.runLater(this::updateDiscardStackDisplay));

        // Initialize displays
        Platform.runLater(() -> {
            updatePlayerInfo();
            updateRobotInfo();
            updateEnergyDisplay();
            updateCheckpointDisplay();
            updateTurnDisplay();
            updateHandDisplay();
            updateDiscardStackDisplay();
            setupCardSelection();
        });
    }

    /**
     * Sets up the timer progress bar with countdown functionality.
     */
    private void setupTimerProgressBar() {
        Platform.runLater(() -> {
            timerProgressBar.setVisible(true);

            clientGameModel.countdown.onChange(newVal -> {
                Platform.runLater(() -> {
                    if (newVal > 0) {
                        timerProgressBar.setVisible(true);

                        double progress = (double) newVal / TIMER_DURATION_SECONDS;
                        timerProgressBar.setProgress(progress);

                        if (newVal <= 10) {
                            timerProgressBar.setStyle("-fx-accent: darkred;");
                        } else if (newVal <= 20) {
                            timerProgressBar.setStyle("-fx-accent: orange;");
                        } else {
                            timerProgressBar.setStyle("-fx-accent: green;");
                        }
                    } else {
                        timerProgressBar.setProgress(0);
                        timerProgressBar.setVisible(false);
                    }
                });
            });


            int currentCountdown = clientGameModel.countdown.get();
            if (currentCountdown > 0) {
                double progress = (double) currentCountdown / TIMER_DURATION_SECONDS;
                timerProgressBar.setProgress(progress);
            }
        });
    }

    /**
     * Updates the player name display.
     */
    private void updatePlayerInfo() {
        if (clientGameModel.username.get() != null) {
            playerNameLabel.setText(clientGameModel.username.get());
        }
    }

    /**
     * Updates the robot information display.
     */
    private void updateRobotInfo() {
        try {
            if (clientGameModel.robots.get(clientGameModel.playerID.get()) != null) {
                var robot = clientGameModel.robots.get(clientGameModel.playerID.get());

                String robotImagePath = "/" + Util.ROBOT_IMAGE_PATHS[robot.getFigure().ordinal()];
                robotImage.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream(robotImagePath))));
            }
        } catch (Exception e) {
            logger.warn("Could not update robot image", e);
        }
    }

    /**
     * Updates the energy display.
     */
    private void updateEnergyDisplay() {
        energyLabel.setText("Energy: " + clientGameModel.energyCubes.get());
    }

    /**
     * Updates the checkpoint display.
     */
    private void updateCheckpointDisplay() {
        checkpointLabel.setText("Checkpoints: " + clientGameModel.checkpointCount.get());
    }

    /**
     * Updates the turn display.
     */
    private void updateTurnDisplay() {
        if (clientGameModel.ourTurn.get()) {
            yourTurnLabel.setText("Your Turn - Select Cards");
        } else {
            yourTurnLabel.setText("Waiting for other players...");
        }
    }

    /**
     * Updates the hand display with available cards.
     */
    private void updateHandDisplay() {
        handContainer.getChildren().clear();
        cardToTypeMap.clear();
        typeToCardMap.clear();

        if (!clientGameModel.hand.get().isEmpty()) {
            // Update drawing stack image
            var topCard = clientGameModel.hand.get().getFirst();
            var res = CardTypeRessource.valueOf(topCard.name()).ressourcePath;

            // Create card images for each card in hand
            for (CardType card : clientGameModel.hand.get()) {
                ImageView cardView = createCardView(card);
                handContainer.getChildren().add(cardView);
                cardToTypeMap.put(cardView, card);
                typeToCardMap.put(card, cardView);
            }
        } else {
            drawingStack.setImage(null);
        }
    }

    /**
     * Updates the discard stack display.
     */
    private void updateDiscardStackDisplay() {
        if (!clientGameModel.discardStack.get().isEmpty()) {
            var topCard = clientGameModel.discardStack.get().getFirst();
            var res = CardTypeRessource.valueOf(topCard.name()).ressourcePath;
        } else {
            discardStack.setImage(null);
        }
    }

    /**
     * Creates a clickable and draggable card view for the given card type.
     */
    private ImageView createCardView(CardType card) {
        ImageView cardView = new ImageView();
        cardView.setFitHeight(120);
        cardView.setFitWidth(80);
        cardView.setPreserveRatio(true);
        cardView.setStyle("-fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);");

        try {
            var res = CardTypeRessource.valueOf(card.name()).ressourcePath;
            cardView.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/de/lmu/roborally/assets/cards/" + res))));
        } catch (Exception e) {
            logger.warn("Could not load card image for " + card.name(), e);
        }

        // Add click handler for card selection (fallback)
        cardView.setOnMouseClicked(event -> selectCard(cardView, card));

        // Add drag behavior
        cardView.setOnDragDetected(event -> {
            Dragboard db = cardView.startDragAndDrop(TransferMode.MOVE);
            ClipboardContent content = new ClipboardContent();
            content.putString(card.name());
            db.setContent(content);
            event.consume();
        });

        // Store card data
        cardView.setUserData(card);

        return cardView;
    }

    /**
     * Updates the game status display
     */
    private void updateGameStatus(String status) {
        if (instructionLabel != null) {
            instructionLabel.setText(status);

            if (status.toLowerCase().contains("select")) {
                instructionLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
            } else if (status.toLowerCase().contains("complete")) {
                instructionLabel.setStyle("-fx-text-fill: gold; -fx-font-weight: bold;");
            } else {
                instructionLabel.setStyle("-fx-text-fill: yellow; -fx-font-weight: bold;");
            }
        }
    }


    /**
     * Handles card selection when a card is clicked (fallback for non-drag interaction).
     */
    private void selectCard(ImageView cardView, CardType card) {
        // Check if UI is disabled
        if (handContainer.isDisable()) {
            return;
        }

        // Find the first empty slot in selected cards
        for (int i = 0; i < selectedCards.size(); i++) {
            if (selectedCards.get(i) == null) {
                // Prohibit placing "Again" card in the first register
                if (card == CardType.AGAIN && i == 0) {
                    updateGameStatus("An 'Again' card cannot be placed in the first register.");
                    return; // Stop the selection
                }

                selectedCards.set(i, card);

                // Send the card selection to server immediately
                clientGameModel.sendSelectCardsMessage(card, i);

                updateSelectedCardsDisplay();

                // Remove card from hand display
                handContainer.getChildren().remove(cardView);
                cardToTypeMap.remove(cardView);
                typeToCardMap.remove(card);

                // Update instruction text
                int remainingCards = 5 - (int) selectedCards.stream().filter(Objects::nonNull).count();
                if (remainingCards > 0) {
                    updateGameStatus("Select " + remainingCards + " more cards for programming");
                } else {
                    updateGameStatus("All cards selected! Programming complete.");
                }
                return;
            }
        }
    }

    /**
     * Updates the selected cards display with drag and drop support.
     */
    private void updateSelectedCardsDisplay() {
        selectedCardsContainer.getChildren().clear();

        for (int i = 0; i < selectedCards.size(); i++) {
            VBox slotContainer = new VBox(5);
            slotContainer.setAlignment(Pos.CENTER);
            slotContainer.setStyle("-fx-border-color: #666; -fx-border-width: 2; -fx-border-radius: 5; -fx-padding: 10;");

            Label slotLabel = new Label((i + 1) + ". Register");
            slotLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");

            StackPane slotView = new StackPane();
            slotView.setPrefHeight(120);
            slotView.setPrefWidth(80);
            slotView.setStyle("-fx-background-color: rgba(240,240,240,0); -fx-border-color: #ccc; -fx-border-width: 1; -fx-border-style: dashed;");

            final int slotIndex = i;
            CardType card = selectedCards.get(i);

            // Set up drag and drop for the slot
            setupSlotDragAndDrop(slotView, slotIndex);

            if (card != null) {
                // Create card image for the slot
                ImageView cardImage = new ImageView();
                cardImage.setFitHeight(120);
                cardImage.setFitWidth(80);
                cardImage.setPreserveRatio(true);
                cardImage.setStyle("-fx-cursor: hand;");

                try {
                    var res = CardTypeRessource.valueOf(card.name()).ressourcePath;
                    cardImage.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/de/lmu/roborally/assets/cards/" + res))));
                } catch (Exception e) {
                    logger.warn("Could not load card image for " + card.name(), e);
                }

                // Add click handler to remove card
                cardImage.setOnMouseClicked(event -> removeCard(slotIndex));

                // Add drag behavior to the card in the slot
                cardImage.setOnDragDetected(event -> {
                    Dragboard db = cardImage.startDragAndDrop(TransferMode.MOVE);
                    ClipboardContent content = new ClipboardContent();
                    content.putString(card.name());
                    db.setContent(content);
                    event.consume();
                });

                cardImage.setUserData(card);
                slotView.getChildren().add(cardImage);
                slotView.setStyle("-fx-background-color: rgba(255,255,255,0); -fx-border-color: #666; -fx-border-width: 2; -fx-border-radius: 5;");
            }

            slotContainer.getChildren().addAll(slotLabel, slotView);
            selectedCardsContainer.getChildren().add(slotContainer);
        }
    }

    /**
     * Sets up drag and drop functionality for a register slot.
     */
    private void setupSlotDragAndDrop(StackPane slotView, int slotIndex) {
        // Make the slot a drop target
        slotView.setOnDragOver(event -> {
            if (event.getGestureSource() != slotView && event.getDragboard().hasString()) {
                event.acceptTransferModes(TransferMode.MOVE);
            }
            event.consume();
        });

        slotView.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;

            if (db.hasString()) {
                String cardName = db.getString();
                CardType cardType = CardType.valueOf(cardName);

                // Prohibit placing "Again" card in the first register
                if (cardType == CardType.AGAIN && slotIndex == 0) {
                    updateGameStatus("An 'Again' card cannot be placed in the first register.");
                    event.setDropCompleted(false);
                    event.consume();
                    return;
                }

                // Check if the card is being dragged from the hand
                ImageView sourceCard = findCardInHand(cardType);

                if (sourceCard != null) {
                    // Remove any existing card from this slot first
                    if (selectedCards.get(slotIndex) != null) {
                        CardType oldCard = selectedCards.get(slotIndex);
                        selectedCards.set(slotIndex, null);
                        // Send removal message to server
                        clientGameModel.sendSelectCardsMessage(null, slotIndex);
                        // Return the old card to the hand
                        returnCardToHand(oldCard);
                    }

                    // Add the new card to the slot
                    selectedCards.set(slotIndex, cardType);

                    // Send the card selection to server immediately
                    clientGameModel.sendSelectCardsMessage(cardType, slotIndex);

                    // Remove card from hand display
                    handContainer.getChildren().remove(sourceCard);
                    cardToTypeMap.remove(sourceCard);
                    typeToCardMap.remove(cardType);

                    // Update displays
                    updateSelectedCardsDisplay();

                    // Update instruction text
                    int remainingCards = 5 - (int) selectedCards.stream().filter(Objects::nonNull).count();
                    if (remainingCards > 0) {
                        updateGameStatus("Select " + remainingCards + " more cards for programming");
                    } else {
                        updateGameStatus("All cards selected! Programming complete.");
                    }

                    success = true;
                } else {
                    // Check if card is being dragged from another slot
                    int sourceSlotIndex = findCardInSlots(cardType);
                    if (sourceSlotIndex != -1 && sourceSlotIndex != slotIndex) {
                        // Get the target card if any
                        CardType targetCard = selectedCards.get(slotIndex);

                        // Update the slots
                        selectedCards.set(slotIndex, cardType);
                        selectedCards.set(sourceSlotIndex, targetCard);

                        // Send both updates to server
                        clientGameModel.sendSelectCardsMessage(cardType, slotIndex);
                        clientGameModel.sendSelectCardsMessage(targetCard, sourceSlotIndex);

                        updateSelectedCardsDisplay();
                        success = true;
                    }
                }
            }

            event.setDropCompleted(success);
            event.consume();
        });
    }

    /**
     * Finds a card in the hand container.
     */
    private ImageView findCardInHand(CardType cardType) {
        return typeToCardMap.get(cardType);
    }

    /**
     * Finds the slot index containing the specified card.
     */
    private int findCardInSlots(CardType cardType) {
        for (int i = 0; i < selectedCards.size(); i++) {
            if (selectedCards.get(i) == cardType) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns a card to the hand display.
     */
    private void returnCardToHand(CardType card) {
        ImageView cardView = createCardView(card);
        handContainer.getChildren().add(cardView);
        cardToTypeMap.put(cardView, card);
        typeToCardMap.put(card, cardView);
    }

    /**
     * Removes a card from the selected cards and returns it to the hand.
     */
    private void removeCard(int slotIndex) {
        CardType card = selectedCards.get(slotIndex);
        if (card != null) {
            selectedCards.set(slotIndex, null);

            // Send removal message to server
            clientGameModel.sendSelectCardsMessage(null, slotIndex);

            // Return card to hand
            returnCardToHand(card);

            updateSelectedCardsDisplay();

            // Update instruction text
            int remainingCards = 5 - (int) selectedCards.stream().filter(Objects::nonNull).count();
            updateGameStatus("Select " + remainingCards + " more cards for programming");
        }
    }

    /**
     * Sets up the card selection interface.
     */
    private void setupCardSelection() {

        // Enable the interface
        handContainer.setDisable(false);

        updateSelectedCardsDisplay();
    }

    /**
     * Resets the card selection interface for a new round
     */
    public void resetForNewRound() {
        Platform.runLater(() -> {
            selectedCards.clear();
            selectedCards = new ArrayList<>(Collections.nCopies(5, null));
            cardToTypeMap.clear();
            typeToCardMap.clear();


            // Enable the interface
            handContainer.setDisable(false);

            updateSelectedCardsDisplay();
            setupCardSelection();
        });
    }

    @Override
    public void setCoordinator(CommonApplicationCoordinator coordinator) {
        // Implementation if needed
    }

    @Override
    public String getResourcePath() {
        return "/de/lmu/roborally/view/CardSelection.fxml";
    }

    public void initialize() {
        // Initialize selected cards container
        selectedCards = new ArrayList<>(Collections.nCopies(5, null));
        cardToTypeMap = new HashMap<>();
        typeToCardMap = new HashMap<>();
    }
}
