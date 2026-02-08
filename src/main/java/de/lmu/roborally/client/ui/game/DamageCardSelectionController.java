package de.lmu.roborally.client.ui.game;

import de.lmu.roborally.client.ClientGameModel;
import de.lmu.roborally.client.lib.CardTypeRessource;
import de.lmu.roborally.client.lib.UIFramework.CommonApplicationCoordinator;
import de.lmu.roborally.client.ui.Util;
import de.lmu.roborally.client.ui.types.GameUI;
import de.lmu.roborally.network.message.CardType;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class DamageCardSelectionController implements GameUI {

    private static final Logger logger = LogManager.getLogger(DamageCardSelectionController.class);

    @FXML
    public ImageView robotImage;
    @FXML
    public Label playerNameLabel;
    @FXML
    public Label yourTurnLabel;
    @FXML
    public Label instructionLabel;
    @FXML
    public FlowPane damageCardContainer;
    @FXML
    public Button confirmButton;
    @FXML
    public ProgressBar timerProgressBar;

    private ClientGameModel clientGameModel;
    private final List<CardType> selectedCards = new ArrayList<>();
    private int cardsToSelect = 0;
    private final int TIMER_DURATION_SECONDS = 30;


    @Override
    public void setClientGameModel(ClientGameModel model) {
        this.clientGameModel = model;

        // Initialize timer progress listener
        setupTimerProgressBar();

        // Update player information
        clientGameModel.username.onChange(unused -> Platform.runLater(this::updatePlayerInfo));
        clientGameModel.robots.onChange(unused -> Platform.runLater(this::updateRobotInfo));
        clientGameModel.ourTurn.onChange(unused -> Platform.runLater(this::updateTurnDisplay));

        // Initialize displays
        Platform.runLater(() -> {
            updatePlayerInfo();
            updateRobotInfo();
            updateTurnDisplay();
        });

        clientGameModel.damageCardPiles.onChange(unused -> {
            setupDamageCardSelection();
        });
        setupDamageCardSelection();
    }

    public void setupDamageCardSelection() {
        if (clientGameModel.damageCardsToSelect.get() == 0) {
            clientGameModel.showDamageCardSelection.set(false);
        }
        Platform.runLater(() -> {
        this.cardsToSelect = clientGameModel.damageCardsToSelect.get();
        this.selectedCards.clear();
            damageCardContainer.getChildren().clear();
            confirmButton.setDisable(true);
            instructionLabel.setText("Select " + cardsToSelect + " damage card(s):");

            for (CardType card : clientGameModel.damageCardPiles.get()) {
                ImageView cardView = createCardView(card);
                damageCardContainer.getChildren().add(cardView);
            }
        });
    }

    private ImageView createCardView(CardType card) {
        String resourcePath = CardTypeRessource.fromCardType(card).ressourcePath;
        Image cardImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/de/lmu/roborally/assets/cards/" + resourcePath)));
        ImageView cardView = new ImageView(cardImage);
        cardView.setFitHeight(150);
        cardView.setPreserveRatio(true);
        cardView.setStyle("-fx-cursor: hand; -fx-border-color: transparent; -fx-border-width: 2;");

        cardView.setOnMouseClicked(event -> {
            selectCard(card, cardView);
        });

        return cardView;
    }

    private void selectCard(CardType card, ImageView cardView) {
        if (selectedCards.contains(card)) {
            selectedCards.remove(card);
            cardView.setStyle("-fx-cursor: hand; -fx-effect: none;");
        } else {
            if (selectedCards.size() < cardsToSelect) {
                selectedCards.add(card);
                cardView.setStyle("-fx-cursor: hand; -fx-effect: dropshadow(gaussian, #ffd700, 20, 0.6, 0, 0);");
            }
        }
        confirmButton.setDisable(selectedCards.size() != cardsToSelect);
    }

    @FXML
    private void confirmSelection() {
        if (selectedCards.size() == cardsToSelect) {
            clientGameModel.sendSelectDamageCard(new ArrayList<>(selectedCards));
            confirmButton.setDisable(true);
            instructionLabel.setText("Damage cards selected. Waiting for others...");
            clientGameModel.showDamageCardSelection.set(false);
        }
    }

    private void setupTimerProgressBar() {
        Platform.runLater(() -> {
            timerProgressBar.setVisible(true);

            clientGameModel.countdown.onChange(newVal -> {
                Platform.runLater(() -> {
                    if (newVal <= 0) {
                        timerProgressBar.setProgress(0);
                        timerProgressBar.setVisible(false);
                        return;
                    }

                    double progress = (double) newVal / TIMER_DURATION_SECONDS;
                    timerProgressBar.setProgress(progress);

                    if (newVal <= 10) {
                        timerProgressBar.setStyle("-fx-accent: darkred;");
                    } else if (newVal <= 20) {
                        timerProgressBar.setStyle("-fx-accent: orange;");
                    } else {
                        timerProgressBar.setStyle("-fx-accent: green;");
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

    private void updatePlayerInfo() {
        if (clientGameModel.username.get() != null) {
            playerNameLabel.setText(clientGameModel.username.get());
            playerNameLabel.setStyle("-fx-text-fill: gold; -fx-font-weight: bold; -fx-font-size: 24px;");
        }
    }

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

    private void updateTurnDisplay() {
        if (clientGameModel.ourTurn.get()) {
            yourTurnLabel.setText("Your Turn - Select Damage Card(s)");
            yourTurnLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
        } else {
            yourTurnLabel.setText("Waiting for other players...");
            yourTurnLabel.setStyle("-fx-text-fill: yellow;");
        }
    }

    @Override
    public void setCoordinator(CommonApplicationCoordinator coordinator) {
        // Not needed for this controller
    }

    @Override
    public String getResourcePath() {
        return "/de/lmu/roborally/view/DamageCardSelection.fxml";
    }

    public void initialize() {
        // Initialization logic
    }
}

