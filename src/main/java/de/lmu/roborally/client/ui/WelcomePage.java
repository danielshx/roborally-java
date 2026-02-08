package de.lmu.roborally.client.ui;

import de.lmu.roborally.ai.AIController;
import de.lmu.roborally.client.ApplicationCoordinator;
import de.lmu.roborally.client.ClientGameModel;
import de.lmu.roborally.client.lib.GameStage;
import de.lmu.roborally.client.lib.UIFramework.CommonApplicationCoordinator;
import de.lmu.roborally.client.ui.types.GameUI;
import de.lmu.roborally.common.utils.Sleep;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.InputStream;
import java.time.LocalDate;

public class WelcomePage implements GameUI {
    private static final Logger logger = LogManager.getLogger(WelcomePage.class);

    @FXML
    private TextField usernameField;

    @FXML
    private Button joinButton;

    @FXML
    private Button cancelButton;

    @FXML
    private Button rulesButton;

    @FXML
    private CheckBox aIBox;

    @FXML
    private Label errorLabel;

    private ApplicationCoordinator coordinator;
    private ClientGameModel clientGameModel;

    @FXML
    public void initialize() {
        usernameField.setDisable(false);
        usernameField.clear();
        errorLabel.setText("");

        // Set the default date and user
        usernameField.setPromptText("Please choose a Nickname");

        joinButton.setOnAction(event -> handleJoinButtonAction());

        cancelButton.setOnAction(event -> handleExit());

        rulesButton.setOnAction(event -> handleShowRules());


        usernameField.setOnAction(event -> {
            if (isJoinAllowed()) {
                joinButton.fire();
            } else {
                errorLabel.setText("Bitte gültige Daten eingeben.");
            }
        });

        aIBox.setOnAction(event -> {
            clientGameModel.isAI.set(aIBox.isSelected());
        });
    }


    /**
     * Set the application coordinator
     *
     * @param coordinator the application coordinator
     */
    @Override
    public <T extends CommonApplicationCoordinator> void setCoordinator(T coordinator) {
        if (coordinator instanceof ApplicationCoordinator appCoordinator) {
            this.coordinator = appCoordinator;
        } else {
            logger.error("Invalid coordinator type: {}", coordinator.getClass().getName());
        }
        coordinator.getStage().setResizable(false);
    }

    @Override
    public String getResourcePath() {
        return "/de/lmu/roborally/view/WelcomePage.fxml";
    }

    /**
     * Set the client game model
     *
     * @param model the client game model
     */
    public void setClientGameModel(ClientGameModel model) {
        this.clientGameModel = model;
        logger.info("ClientGameModel set in WelcomePage.");
        logger.info(this);
    }

    /**
     * Handle the join button action
     */
    private void handleJoinButtonAction() {
        errorLabel.setText(""); // Reset error

        String username = usernameField.getText().trim();

        if (username.isEmpty()) {
            errorLabel.setText("Bitte einen Benutzernamen eingeben.");
            return;
        }

        if (clientGameModel != null) {
            clientGameModel.username.set(username.trim());
        }

        // AI or human
        if (aIBox.isSelected()) {
            coordinator.getClientGameModel().viewStage.set(GameStage.AI);
        } else {
            coordinator.getClientGameModel().viewStage.set(GameStage.Select);
        }

    }

    private boolean isJoinAllowed() {
        String username = usernameField.getText().trim();

        return !username.isEmpty();
    }

    private void handleExit() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Exit Game");
        alert.setHeaderText("Are you sure that you want to exit the game?");
        alert.setContentText("'OK' closes the game.");

        ButtonType yesButton = new ButtonType("OK", ButtonBar.ButtonData.YES);
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(yesButton, cancelButton);

        alert.showAndWait().ifPresent(response -> {
            if (response == yesButton) {
                Platform.exit(); // oder: System.exit(0);
            }
        });
    }

    private void handleShowRules() {
        Stage ruleStage = new Stage();
        ruleStage.setTitle("RoboRally Regelwerk");

        VBox imageContainer = new VBox(20); // Abstand zwischen Seiten
        imageContainer.setPadding(new Insets(10));
        imageContainer.setAlignment(Pos.TOP_CENTER);

        // Lade alle 32 Seiten
        for (int i = 1; i <= 32; i++) {
            String fileName = String.format("/de/lmu/roborally/assets/rulebook/%04d.png", i);
            InputStream imageStream = getClass().getResourceAsStream(fileName);
            if (imageStream != null) {
                Image image = new Image(imageStream);
                ImageView imageView = new ImageView(image);
                imageView.setPreserveRatio(true);
                imageView.setFitWidth(800); // Optional: an Fensterbreite anpassen
                imageContainer.getChildren().add(imageView);
            } else {
                logger.error("Seite nicht gefunden: " + fileName);
            }
        }

        ScrollPane scrollPane = new ScrollPane(imageContainer);
        scrollPane.setFitToWidth(true);


        Scene scene = new Scene(scrollPane, 900, 800);
        ruleStage.setScene(scene);
        ruleStage.show();
    }


}


