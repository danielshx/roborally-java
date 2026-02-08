package de.lmu.roborally.client.ui;

import de.lmu.roborally.client.ClientGameModel;
import de.lmu.roborally.client.lib.CardTypeRessource;
import de.lmu.roborally.network.message.CardType;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.*;
import javafx.util.Pair;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public class Util {

    public static final String[] ROBOT_IMAGE_PATHS = {
            "de/lmu/roborally/assets/robots/Hammer_Bot.png",
            "de/lmu/roborally/assets/robots/Smash_Bot.png",
            "de/lmu/roborally/assets/robots/Spin_Bot.png",
            "de/lmu/roborally/assets/robots/Tank_Bot.png",
            "de/lmu/roborally/assets/robots/Twitch_Bot.png",
            "de/lmu/roborally/assets/robots/Zoom_Bot.png"
    };
    private static final AtomicBoolean isSelectDialogInProgress = new AtomicBoolean(false);
    private static final AtomicBoolean isDnDInProgress = new AtomicBoolean(false);
    // Store reference to the currently active dialog for external cancellation
    private static Dialog<?> currentActiveDialog;

    public static ServerEndpoint showConnectDialog() {
        try {
            Dialog<Pair<String, String>> dialog = new Dialog<>();
            dialog.setTitle("Connect to Server");
            dialog.setHeaderText("Enter the server IP and port to connect");

            // Set the button types.
            ButtonType loginButtonType = new ButtonType("Connect", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(loginButtonType, ButtonType.CANCEL);

            // Create the ip and port labels and fields.
            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20, 150, 10, 10));

            TextField ip = new TextField();
            ip.setPromptText("localhost");
            ip.setText("sep21.dbs.ifi.lmu.de");
            TextField port = new TextField();
            port.setPromptText("8080");
            port.setText("52020");

            grid.add(new Label("IP:"), 0, 0);
            grid.add(ip, 1, 0);
            grid.add(new Label("Port:"), 0, 1);
            grid.add(port, 1, 1);

            // Enable/Disable login button depending on whether a ip was entered.
            Node loginButton = dialog.getDialogPane().lookupButton(loginButtonType);
            loginButton.setDisable(false);

            // Do some validation (using the Java 8 lambda syntax).
            ip.textProperty().addListener((observable, oldValue, newValue) -> {
                loginButton.setDisable(newValue.trim().isEmpty());
            });

            dialog.getDialogPane().setContent(grid);

            // Request focus on the ip field by default.
            Platform.runLater(ip::requestFocus);

            // Convert the result to an ip-port-pair when the login button is clicked.
            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == loginButtonType) {
                    return new Pair<>(ip.getText(), port.getText());
                }
                return null;
            });

            Optional<Pair<String, String>> result = dialog.showAndWait();

            if (result.isPresent()) {
                Pair<String, String> credentials = result.get();
                return new ServerEndpoint(credentials.getKey(), Integer.parseInt(credentials.getValue()));
            } else {
                // User cancelled the dialog
                return null;
            }
        } catch (Exception e) {
            return null;
        }
    }

    public static <T> T showSelectDialog(List<T> elements, String title, String header) {

        if (isSelectDialogInProgress.get()) {
            return null;
        }
        isSelectDialogInProgress.set(true);

        try {
            Dialog<T> dialog = new Dialog<>();
            dialog.setTitle(title);
            dialog.setHeaderText(header);

            // Set the button types.
            ButtonType selectButtonType = new ButtonType("Select", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(selectButtonType, ButtonType.CANCEL);

            // Create a choice box for the elements.
            ChoiceBox<T> choiceBox = new ChoiceBox<>();
            choiceBox.getItems().addAll(elements);
            choiceBox.getSelectionModel().selectFirst();

            dialog.getDialogPane().setContent(choiceBox);

            // Request focus on the choice box by default.
            Platform.runLater(choiceBox::requestFocus);

            // Convert the result to the selected element when the select button is clicked.
            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == selectButtonType) {
                    return choiceBox.getValue();
                }
                return null;
            });

            Optional<T> result = dialog.showAndWait();
            isSelectDialogInProgress.set(false);
            return result.orElse(null);
        } catch (Exception e) {
            isSelectDialogInProgress.set(false);
            return null;
        }
    }

    public static <T> T showSelectDialogWithCallback(List<T> elements, String title, String header, Consumer<T> onSelectionChanged) {

        if (isSelectDialogInProgress.get()) {
            return null;
        }
        isSelectDialogInProgress.set(true);

        try {
            Dialog<T> dialog = new Dialog<>();
            dialog.setTitle(title);
            dialog.setHeaderText(header);

            ButtonType selectButtonType = new ButtonType("Select", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(selectButtonType, ButtonType.CANCEL);

            ChoiceBox<T> choiceBox = new ChoiceBox<>();
            choiceBox.getItems().addAll(elements);
            choiceBox.getSelectionModel().selectFirst();

            // converts positions to format: Position 1 (0, 6)
            choiceBox.setConverter(new javafx.util.StringConverter<>() {
                @Override
                public String toString(T object) {
                    if (object instanceof de.lmu.roborally.common.types.Position pos) {
                        int index = elements.indexOf(pos) + 1;
                        return "Position " + index + " (" + pos.x() + ", " + pos.y() + ")";
                    }
                    return object.toString();
                }

                @Override
                public T fromString(String string) {
                    return null;
                }
            });


            if (!elements.isEmpty()) {
                onSelectionChanged.accept(elements.get(0));
            }



            choiceBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) {
                    onSelectionChanged.accept(newVal);
                }
            });

            dialog.getDialogPane().setContent(choiceBox);

            Platform.runLater(choiceBox::requestFocus);

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == selectButtonType) {
                    return choiceBox.getValue();
                }
                return null;
            });

            Optional<T> result = dialog.showAndWait();
            isSelectDialogInProgress.set(false);
            return result.orElse(null);

        } catch (Exception e) {
            isSelectDialogInProgress.set(false);
            return null;
        }
    }


    /**
     * Shows a JavaFX dialog for drag-and-drop card programming.
     *
     * @param title        The dialog title
     * @param headerText   Explanatory text at the top of the dialog
     * @param cards        List of available cards to program with
     * @param onCardPlaced Callback that's called when a card is placed in a register (index, cardType)
     * @return The selected cards or null if canceled
     */
    public static List<CardType> showDragDropCardSelectionDialog(String title, String headerText,
                                                                 List<CardType> cards, Consumer<Pair<Integer, CardType>> onCardPlaced,
                                                                 String playerName, Image robotImage, ClientGameModel clientGameModel) {

        if (isDnDInProgress.get()) {
            // If a dialog is already open, cancel it
            cancelCurrentCardSelectionDialog();
        }
        isDnDInProgress.set(true);

        Dialog<List<CardType>> dialog = new Dialog<>();

        // Player info (name and robot image)
        HBox playerInfoBox = new HBox(10);
        playerInfoBox.setPadding(new Insets(10));
        playerInfoBox.setAlignment(Pos.CENTER_LEFT);

        ImageView robotIcon = new ImageView(robotImage);
        robotIcon.setFitHeight(32);
        robotIcon.setFitWidth(32);
        robotIcon.setPreserveRatio(true);

        Label nameLabel = new Label(playerName);
        nameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        playerInfoBox.getChildren().addAll(robotIcon, nameLabel);

        // Add a countdown timer if a game model is provided
        if (clientGameModel != null) {
            Label countdownLabel = new Label();
            countdownLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
            // Bind to the countdown property
            clientGameModel.countdown.onChange(newVal -> {
                Platform.runLater(() -> countdownLabel.setText("Time: " + newVal));
            });
            countdownLabel.setText("Time: " + clientGameModel.countdown.get());


            // Use a spacer to push the countdown to the right
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            playerInfoBox.getChildren().addAll(spacer, countdownLabel);
        }

        dialog.setTitle(title);
        dialog.setHeaderText(headerText);
        dialog.setResizable(true);

        // Set the button types
        ButtonType confirmButtonType = new ButtonType("Confirm", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirmButtonType, ButtonType.CANCEL);

        // Create main layout
        BorderPane mainLayout = new BorderPane();

        // Create card source area (hand)
        TilePane cardSource = new TilePane();
        cardSource.setPrefColumns(5);
        cardSource.setPrefRows(2);
        cardSource.setHgap(10);
        cardSource.setVgap(10);
        cardSource.setPadding(new Insets(10));
        cardSource.setStyle("-fx-background-color: #f0f0f0; -fx-border-color: #cccccc; -fx-border-width: 1px;");

        // Create 5 register slots
        HBox registerArea = new HBox(10);
        registerArea.setPadding(new Insets(20));
        registerArea.setAlignment(Pos.CENTER);

        List<StackPane> registerSlots = new ArrayList<>();
        CardType[] selectedCards = new CardType[5];
        // Track which card views are placed in slots to be able to return them
        Map<StackPane, StackPane> sourceCardToSlotMap = new HashMap<>();

        // Store the mapping in the dialog for access from child components
        dialog.getDialogPane().getProperties().put("sourceCardToSlotMap", sourceCardToSlotMap);

        for (int i = 0; i < 5; i++) {
            StackPane slot = createRegisterSlot(i + 1);
            final int slotIndex = i;

            // Make the slot a drop target
            slot.setOnDragOver(event -> {
                if (event.getGestureSource() != slot && event.getDragboard().hasString()) {
                    event.acceptTransferModes(TransferMode.MOVE);
                }
                event.consume();
            });

            slot.setOnDragDropped(event -> {
                Dragboard db = event.getDragboard();
                boolean success = false;

                if (db.hasString()) {
                    // Get the source card pane that was dragged
                    StackPane sourceCardPane = (StackPane) event.getGestureSource();
                    CardType cardType = (CardType) sourceCardPane.getUserData();

                    // Remove any existing card from this slot first
                    if (selectedCards[slotIndex] != null) {
                        // Find which source card is in this slot
                        StackPane previousSourceCard = null;
                        for (Map.Entry<StackPane, StackPane> entry : sourceCardToSlotMap.entrySet()) {
                            if (entry.getValue() == slot) {
                                previousSourceCard = entry.getKey();
                                break;
                            }
                        }

                        if (previousSourceCard != null) {
                            // Remove mapping
                            sourceCardToSlotMap.remove(previousSourceCard);
                            // If the source card is still in the UI (not removed from cardSource),
                            // make it visible again
                            if (previousSourceCard.getParent() != null) {
                                previousSourceCard.setVisible(true);
                                previousSourceCard.setDisable(false);
                            }
                        }

                        // Clear the slot visually
                        clearSlot(slot, slotIndex, onCardPlaced);
                    }

                    // Update the slot with the new card
                    updateSlotWithCard(slot, cardType, slotIndex, onCardPlaced);
                    selectedCards[slotIndex] = cardType;

                    // Store the mapping between source card and slot
                    sourceCardToSlotMap.put(sourceCardPane, slot);

                    // Hide the source card (instead of removing it, to keep the layout stable)
                    sourceCardPane.setVisible(false);
                    sourceCardPane.setDisable(true);

                    // Call the callback if provided
                    if (onCardPlaced != null) {
                        onCardPlaced.accept(new Pair<>(slotIndex, cardType));
                    }

                    success = true;
                }

                event.setDropCompleted(success);
                event.consume();

                // Check if all registers are filled
                boolean allFilled = Arrays.stream(selectedCards).noneMatch(Objects::isNull);
                dialog.getDialogPane().lookupButton(confirmButtonType).setDisable(!allFilled);
            });

            // Store the slot index as a property for the updateSlotWithCard method to access
            slot.getProperties().put("slotIndex", slotIndex);

            registerSlots.add(slot);
            registerArea.getChildren().add(slot);
        }

        // Create draggable card elements
        for (CardType card : cards) {
            StackPane cardPane = createDraggableCard(card);
            cardSource.getChildren().add(cardPane);
        }

        // Add a clear all button
        Button clearButton = new Button("Clear All");
        clearButton.setOnAction(e -> {
            for (int i = 0; i < registerSlots.size(); i++) {
                clearSlot(registerSlots.get(i), i, onCardPlaced);
                selectedCards[i] = null;
            }

            // Make all source cards visible again
            for (Map.Entry<StackPane, StackPane> entry : sourceCardToSlotMap.entrySet()) {
                entry.getKey().setVisible(true);
                entry.getKey().setDisable(false);
            }

            // Clear all card-to-slot mappings
            sourceCardToSlotMap.clear();
            dialog.getDialogPane().lookupButton(confirmButtonType).setDisable(true);
        });

        VBox topArea = new VBox(10);
        topArea.getChildren().addAll(playerInfoBox, new Label("Available Cards:"), cardSource);

        VBox bottomArea = new VBox(10);
        bottomArea.setAlignment(Pos.CENTER);
        bottomArea.getChildren().addAll(new Label("Programming Registers:"), registerArea, clearButton);

        mainLayout.setTop(topArea);
        mainLayout.setCenter(bottomArea);

        ScrollPane scrollPane = new ScrollPane(mainLayout);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(600);
        scrollPane.setPrefWidth(800);
        dialog.getDialogPane().setContent(scrollPane);

        // Initially disable the confirm button
        Node confirmButton = dialog.getDialogPane().lookupButton(confirmButtonType);
        confirmButton.setDisable(true);

        // Convert the result to selected cards when the confirm button is clicked
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == confirmButtonType) {
                return Arrays.asList(selectedCards);
            }
            return null;
        });

        // Create a reference to hold and access the dialog externally
        currentActiveDialog = dialog;

        // Show the dialog and process the result
        Optional<List<CardType>> result = dialog.showAndWait();

        // Reset the reference after dialog is closed
        currentActiveDialog = null;

        isDnDInProgress.set(false);

        return result.orElse(null);
    }

    /**
     * Shows a JavaFX dialog for drag-and-drop card programming.
     * Overloaded version without the callback parameter.
     *
     * @param title      The dialog title
     * @param headerText Explanatory text at the top of the dialog
     * @param cards      List of available cards to program with
     *
     * @return The selected cards or null if canceled
     */
    public static List<CardType> showDragDropCardSelectionDialog(String title, String headerText, List<CardType> cards) {
        return showDragDropCardSelectionDialog(title, headerText, cards, null, "Unknown Player", new Image(Objects.requireNonNull(Util.class.getResourceAsStream("/de/lmu/roborally/assets/robots/DummyRobot.PNG"))), null);
    }

    /**
     * Cancels the currently active drag-drop card selection dialog if one exists
     */
    public static void cancelCurrentCardSelectionDialog() {
        Platform.runLater(() -> {
            if (currentActiveDialog != null) {
                currentActiveDialog.setResult(null);
                currentActiveDialog.close();
            }
        });
    }

    /**
     * Creates a drop target register slot
     */
    private static StackPane createRegisterSlot(int registerNumber) {
        StackPane slot = new StackPane();
        slot.setPrefSize(100, 140);
        slot.setStyle("-fx-background-color: #e0e0e0; -fx-border-color: #999999; -fx-border-width: 2px; -fx-border-radius: 5px;");

        Label numberLabel = new Label("Register " + registerNumber);
        numberLabel.setStyle("-fx-font-weight: bold;");
        slot.getChildren().add(numberLabel);

        // Store the register number as user data
        slot.setUserData(registerNumber);

        return slot;
    }

    /**
     * Creates a draggable card representation
     */
    private static StackPane createDraggableCard(CardType card) {
        StackPane cardPane = new StackPane();
        cardPane.setPrefSize(100, 140);
        cardPane.setStyle("-fx-background-color: white; -fx-border-color: #666666; -fx-border-width: 1px; -fx-border-radius: 5px;");

        // Try to load card image if available
        try {
            String imagePath = null;
            for (CardTypeRessource cardTypeRessource : CardTypeRessource.values()) {
                if (cardTypeRessource.cardType == card) {
                    imagePath = cardTypeRessource.ressourcePath;
                    break;
                }
            }

            if (imagePath != null) {
                Image image = new Image(Objects.requireNonNull(Util.class.getResourceAsStream("/de/lmu/roborally/assets/cards/" + imagePath)));
                ImageView imageView = new ImageView(image);

                imageView.setFitHeight(cardPane.getPrefHeight());
                imageView.setFitWidth(cardPane.getPrefWidth());
                imageView.setPreserveRatio(true);
                cardPane.getChildren().add(imageView);
            } else {
                Label cardLabel = new Label(card.toString());
                cardLabel.setStyle("-fx-font-weight: bold;");
                cardPane.getChildren().add(cardLabel);
            }
        } catch (Exception e) {
            // Fallback to text if image can't be loaded
            Label cardLabel = new Label(card.toString());
            cardLabel.setStyle("-fx-font-weight: bold;");
            cardPane.getChildren().add(cardLabel);
        }

        // Set up drag behavior
        cardPane.setOnDragDetected(event -> {
            Dragboard db = cardPane.startDragAndDrop(TransferMode.MOVE);
            ClipboardContent content = new ClipboardContent();
            content.putString(card.name());
            db.setContent(content);
            event.consume();
        });

        // Store card data
        cardPane.setUserData(card);

        return cardPane;
    }

    /**
     * Updates a slot with a card
     */
    private static void updateSlotWithCard(StackPane slot, CardType card, int slotIndex, Consumer<Pair<Integer, CardType>> onCardPlaced) {
        // Clear existing content
        clearSlot(slot, slotIndex, null);

        // Create a copy of the card view
        StackPane cardView = createDraggableCard(card);

        // Add ability to remove card from slot by clicking
        cardView.setOnMouseClicked(event -> {
            Consumer<Pair<Integer, CardType>> callback = (Consumer<Pair<Integer, CardType>>) slot.getProperties().get("callback");

            // Find the DialogPane to access the sourceCardToSlotMap
            DialogPane dialogPane = findDialogPane(slot);
            if (dialogPane != null) {
                Map<StackPane, StackPane> sourceCardToSlotMap = (Map<StackPane, StackPane>) dialogPane.getProperties().get("sourceCardToSlotMap");
                if (sourceCardToSlotMap != null) {
                    StackPane sourceCard = null;
                    for (Map.Entry<StackPane, StackPane> entry : sourceCardToSlotMap.entrySet()) {
                        if (entry.getValue() == slot) {
                            sourceCard = entry.getKey();
                            break;
                        }
                    }

                    if (sourceCard != null) {
                        // Make the original card visible again
                        sourceCard.setVisible(true);
                        sourceCard.setDisable(false);
                        // Remove the mapping
                        sourceCardToSlotMap.remove(sourceCard);
                    }
                }

                // Update the model - find the confirm button and disable it
                Node confirmButton = dialogPane.lookupButton(
                        dialogPane.getButtonTypes().stream()
                                .filter(bt -> bt.getButtonData() == ButtonBar.ButtonData.OK_DONE)
                                .findFirst().orElse(null)
                );
                if (confirmButton != null) {
                    confirmButton.setDisable(true);
                }
            }

            // Clear the slot visually
            clearSlot(slot, slotIndex, callback);
        });

        // Store callback reference for later use when clearing
        slot.getProperties().put("callback", onCardPlaced);

        // Add the new card view to the slot
        Label registerLabel = new Label("Register " + (slotIndex + 1));
        registerLabel.setStyle("-fx-font-weight: bold;");
        slot.getChildren().addAll(cardView, registerLabel);
    }

    /**
     * Helper method to find the DialogPane ancestor of a Node
     */
    private static DialogPane findDialogPane(Node node) {
        Parent parent = node.getParent();
        while (parent != null) {
            if (parent instanceof DialogPane) {
                return (DialogPane) parent;
            }
            parent = parent.getParent();
        }
        return null;
    }

    /**
     * Clears a slot of its card
     */
    private static void clearSlot(StackPane slot) {
        clearSlot(slot, -1, null);
    }

    /**
     * Clears a slot of its card and optionally calls the callback
     *
     * @param slot      The slot to clear
     * @param slotIndex The index of the slot
     * @param callback  Optional callback to notify about removal
     */
    private static void clearSlot(StackPane slot, int slotIndex, Consumer<Pair<Integer, CardType>> callback) {
        // If we have a card in this slot and a callback, notify about removal with null cardType
        if (slot.getChildren().size() > 1 && callback != null && slotIndex >= 0) {
            callback.accept(new Pair<>(slotIndex, null));
        }

        // Keep only the first child (register number label)
        if (slot.getChildren().size() > 1) {
            slot.getChildren().subList(1, slot.getChildren().size()).clear();
        }
    }

    public static void showOkDialog(String title, String message) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setContentText(message);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);
        dialog.showAndWait();
    }

    public record ServerEndpoint(String ip, int port) {
    }
}

