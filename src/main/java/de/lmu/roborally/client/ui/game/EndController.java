package de.lmu.roborally.client.ui.game;

import de.lmu.roborally.client.ClientGameModel;
import de.lmu.roborally.client.lib.GameStage;
import de.lmu.roborally.client.lib.UIFramework.CommonApplicationCoordinator;
import de.lmu.roborally.client.ui.types.GameUI;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Point2D;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
import javafx.animation.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.Random;



public class EndController implements GameUI {
    public Label winnerTitle;
    public ImageView mainMenuButton;
    @FXML
    private Label winnerLabel;

    @FXML
    private StackPane confettiPane;


    private CommonApplicationCoordinator coordinator;
    private ClientGameModel model;

    private Timeline confettiTimeline;

    @Override
    public void setClientGameModel(ClientGameModel model) {
        this.model = model;

        model.wonByName.onChange(name -> {
            updateWinnerLabel();
        });
        updateWinnerLabel();
    }

    private void updateWinnerLabel() {
        Platform.runLater(() -> {
            if (model.isWinner.get()) {
                winnerLabel.setText("Congratulations! You have won!");
                setupWinnerLabelAnimation();
                launchConfetti(confettiPane);
            } else {
                winnerLabel.setText(model.wonByName.get() + " has won the game.");
            }
        });
    }

    // pulsating winner label animation
    private void setupWinnerLabelAnimation() {

        winnerLabel.setStyle("-fx-text-fill: gold;");

        // Scale animation
        ScaleTransition scale = new ScaleTransition(Duration.seconds(1), winnerLabel);
        scale.setFromX(1.0);
        scale.setFromY(1.0);
        scale.setToX(1.1);
        scale.setToY(1.1);
        scale.setCycleCount(ScaleTransition.INDEFINITE);
        scale.setAutoReverse(true);

        // Fade animation
        FadeTransition fade = new FadeTransition(Duration.seconds(1), winnerLabel);
        fade.setFromValue(1.0);
        fade.setToValue(0.7);
        fade.setCycleCount(FadeTransition.INDEFINITE);
        fade.setAutoReverse(true);

        // Run both animations
        ParallelTransition animation = new ParallelTransition(scale, fade);
        animation.play();
    }


    // confetti animation

    private void launchConfetti(StackPane pane) {
        if (pane.getHeight() > 0 && pane.getWidth() > 0) {
            startConfetti(pane);
        } else {
            pane.heightProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal.doubleValue() > 0) {
                    startConfetti(pane);
                }
            });
        }
    }

    private void startConfetti(StackPane pane) {
        Random random = new Random();

        confettiTimeline = new Timeline(new KeyFrame(Duration.millis(220), event -> {
            double paneWidth = pane.getWidth();
            double paneHeight = pane.getHeight();

            for (int i = 0; i < 8; i++) {
                double hue = 40 + random.nextDouble() * 10;
                double saturation = 0.7 + random.nextDouble() * 0.3;
                double brightness = 0.7 + random.nextDouble() * 0.3;

                Circle confetti = new Circle(2 + random.nextDouble() * 1.5);
                confetti.setFill(Color.hsb(hue, saturation, brightness));

                // Start position
                confetti.setLayoutX(random.nextDouble() * paneWidth);
                confetti.setLayoutY(paneHeight + 10);

                pane.getChildren().add(confetti);

                // Spraying angle
                double angleDeg = 240 + random.nextDouble() * 60;
                double angle = Math.toRadians(angleDeg);
                double velocity = 150 + random.nextDouble() * 200;

                double dx = Math.cos(angle) * velocity;
                double dy = Math.sin(angle) * velocity;

                Duration duration = Duration.seconds(2.5 + random.nextDouble());

                TranslateTransition move = new TranslateTransition(duration, confetti);
                move.setByX(dx);
                move.setByY(dy);
                move.setInterpolator(Interpolator.EASE_OUT);

                RotateTransition rotate = new RotateTransition(duration, confetti);
                rotate.setByAngle(360 + random.nextDouble() * 360);

                FadeTransition fade = new FadeTransition(duration, confetti);
                fade.setFromValue(1.0);
                fade.setToValue(0.0);

                ParallelTransition animation = new ParallelTransition(move, rotate, fade);
                animation.setOnFinished(e -> pane.getChildren().remove(confetti));
                animation.play();
            }
        }));

        confettiTimeline.setCycleCount(Animation.INDEFINITE);
        confettiTimeline.play();
    }


    /**
     * Sets the coordinator for this controller.
     * This is used to manage navigation and other application-level operations.
     *
     * @param coordinator The coordinator to set.
     */
    @Override
    public <T extends CommonApplicationCoordinator> void setCoordinator(T coordinator) {
        this.coordinator = coordinator;
    }

    /**
     * Called when the main menu button is clicked.
     * It resets the game model and switches the view to the login stage.
     */
    @FXML
    void onMainMenu() {
        model.viewStage.set(GameStage.Login);
        model.resetGame();
    }

    @Override
    public String getResourcePath() {
        return "/de/lmu/roborally/view/End.fxml";
    }
}
