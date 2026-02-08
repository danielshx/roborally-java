package de.lmu.roborally.client.ui;

import de.lmu.roborally.client.ApplicationCoordinator;
import de.lmu.roborally.client.ClientGameModel;
import de.lmu.roborally.client.lib.UIFramework.CommonApplicationCoordinator;
import de.lmu.roborally.client.ui.types.GameUI;
import de.lmu.roborally.network.message.payload.Payload;
import de.lmu.roborally.network.message.payload.chat.ReceivedChatPayload;
import de.lmu.roborally.network.message.payload.chat.SendChatPayload;
import de.lmu.roborally.network.message.payload.special.ErrorPayload;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.Background;
import javafx.util.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;
import java.util.function.Consumer;

import static de.lmu.roborally.common.utils.Chat.formatChatMessage;

/**
 * Controller for the chat functionality, with enhanced message display.
 */
public class ChatController implements GameUI {
    private static final Logger logger = LogManager.getLogger(ChatController.class);

    public Label sendToLabel;

    @FXML
    private ComboBox<String> targetUserComboBox;

    @FXML
    private ListView<Payload> chatListView;

    @FXML
    private TextField messageTextField;

    @FXML
    private Button sendButton;

    private ClientGameModel clientGameModel;

    /**
     * Initialize method called by FXMLLoader.
     */
    @FXML
    public void initialize() {
        logger.info("ChatController FXML initialization");
        // Set up the cell factory for custom message rendering.
        chatListView.setCellFactory(unused -> new ChatMessageCell());
        // Ensure pressing Enter in the text field sends the message
        messageTextField.setOnAction(event -> sendMessage());
    }

    /**
     * Sends a chat message, either public or private depending on the ComboBox selection.
     */
    private void sendMessage() {
        if (messageTextField == null || messageTextField.getText().trim().isEmpty()) {
            return;
        }

        String message = messageTextField.getText().trim();
        String targetUserName = targetUserComboBox != null ? targetUserComboBox.getValue() : "All";

        int targetId = -1; // 0 for broadcast to all
        if (targetUserName != null && !"All".equals(targetUserName)) {
            // Find the ID for the username.
            // A reverse map would be more efficient, but for a small number of players this is acceptable.
            targetId = clientGameModel.players.get().entrySet().stream()
                    .filter(entry -> targetUserName.equals(entry.getValue()))
                    .map(Map.Entry::getKey)
                    .findFirst()
                    .orElse(0); // Default to broadcast if user not found (e.g. they disconnected)
        }

        logger.debug("Sending message: '{}' to user: {} (id: {})", message, targetUserName, targetId);

        SendChatPayload payload = new SendChatPayload(message, targetId);
        clientGameModel.sendChatMessage(payload);
        messageTextField.clear();
    }

    @Override
    public void setClientGameModel(ClientGameModel model) {
        this.clientGameModel = model;
        logger.info("Initializing ChatController with model");

        if (model == null) {
            logger.error("Client game model is null during initialization");
            return;
        }

        // Set up event handlers
        if (sendButton != null) {
            sendButton.setOnAction(a -> sendMessage());
        } else {
            logger.warn("Send button is null during initialization");
        }

        // Create a reusable consumer to update the player list in the ComboBox
        Consumer<Map<Integer, String>> playerListUpdater = playersMap -> Platform.runLater(() -> {
            if (targetUserComboBox != null) {
                String selected = targetUserComboBox.getValue();
                targetUserComboBox.getItems().clear();
                targetUserComboBox.getItems().add("All"); // For broadcast messages
                if (playersMap != null) {
                    targetUserComboBox.getItems().addAll(playersMap.values());
                }
                targetUserComboBox.setValue(selected != null && targetUserComboBox.getItems().contains(selected) ? selected : "All");
            }
        });

        // Listen for changes and populate initially
        clientGameModel.players.onChange(playerListUpdater);
        playerListUpdater.accept(clientGameModel.players.get());

        // Create a reusable consumer to update the message list
        Consumer<List<Payload>> messageUpdater = payloads -> Platform.runLater(() -> {
            if (chatListView != null) {
                int oldSize = chatListView.getItems().size();
                if (payloads.size() > oldSize) {
                    Payload newPayload = payloads.get(payloads.size() - 1);
                    chatListView.getItems().add(newPayload);
                    chatListView.scrollTo(chatListView.getItems().size() - 1);
                    animateNewMessage();
                } else {
                    chatListView.getItems().setAll(payloads);
                }
            }
        });

        // Listen for changes and populate initially
        model.messages.onChange(messageUpdater);
        messageUpdater.accept(model.messages.get());

        Consumer<Boolean> aiStateUpdater = isAI -> Platform.runLater(() -> {
            boolean visible = !isAI;
            if (sendToLabel != null) sendToLabel.setVisible(visible);
            if (targetUserComboBox != null) targetUserComboBox.setVisible(visible);
            if (messageTextField != null) messageTextField.setVisible(visible);
            if (sendButton != null) sendButton.setVisible(visible);
        });

        // Listen for AI state changes
        model.isAI.onChange(aiStateUpdater);
        aiStateUpdater.accept(model.isAI.get());
    }

    private void animateNewMessage() {
        Platform.runLater(() -> {
            Set<Node> cells = chatListView.lookupAll(".list-cell");
            cells.stream()
                    .filter(c -> c instanceof ListCell<?> cell && cell.getIndex() == chatListView.getItems().size() - 1)
                    .findFirst()
                    .ifPresent(node -> {
                        node.setOpacity(0);
                        node.setTranslateX(-50);

                        TranslateTransition slideIn = new TranslateTransition(Duration.millis(300), node);
                        slideIn.setToX(0);
                        slideIn.setInterpolator(Interpolator.EASE_OUT);

                        FadeTransition fadeIn = new FadeTransition(Duration.millis(250), node);
                        fadeIn.setToValue(1);

                        new ParallelTransition(slideIn, fadeIn).play();
                    });
        });
    }

    @Override
    public void setCoordinator(CommonApplicationCoordinator coordinator) {}

    @Override
    public String getResourcePath() {
        return "/de/lmu/roborally/view/Chat.fxml";
    }

    /**
     * A custom ListCell to display chat messages with special formatting based on type.
     */
    private class ChatMessageCell extends ListCell<Payload> {
        Label messageLabel = new Label();

        ChatMessageCell() {
            messageLabel.setWrapText(true);
            // Bind the preferred width of the label to the width of the ListView,
            // subtracting a small amount for padding and to prevent horizontal scrollbars.
            messageLabel.prefWidthProperty().bind(chatListView.widthProperty().subtract(35));
        }

        @Override
        protected void updateItem(Payload payload, boolean empty) {
            super.updateItem(payload, empty);
            setGraphic(empty || payload == null ? null : messageLabel);
            if (payload instanceof ReceivedChatPayload chatPayload) {
                messageLabel.setText(formatChatMessage(chatPayload, clientGameModel));
                if (chatPayload.isPrivate()) {
                    if (chatPayload.getFrom() == -1) {
                        // Client internal message (e.g., from server)
                        messageLabel.setStyle("-fx-text-fill: #9323e3; -fx-font-style: italic;"); // Purple
                    } else {
                        // Private message between players
                        messageLabel.setStyle("-fx-text-fill: #3c3cff; -fx-font-style: italic;"); // Blue
                    }
                } else {
                    // Public messages will have default styling
                    messageLabel.setStyle(""); // Reset style
                }
            } else if (payload instanceof ErrorPayload errorPayload) {
                messageLabel.setText("Error: " + errorPayload.getError());
                messageLabel.setStyle("-fx-text-fill: #d5252e; -fx-font-weight: bold;"); // Red
            }
        }
    }
}