package de.lmu.roborally.client.ui.layout;

import de.lmu.roborally.ai.AIController;
import de.lmu.roborally.client.ClientGameModel;
import de.lmu.roborally.client.lib.UIFramework.CommonApplicationCoordinator;
import de.lmu.roborally.client.lib.UIFramework.CommonUI;
import de.lmu.roborally.client.ui.ChatController;
import de.lmu.roborally.client.ui.game.BoardController;
import de.lmu.roborally.client.ui.types.GameLayout;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public class AILayoutController extends GameLayout {

    private static final Logger log = LogManager.getLogger(AILayoutController.class);
    public AnchorPane aiContainer;
    public AnchorPane chatContainer;
    public AnchorPane boardContainer;
    public BorderPane layoutRoot;

    public AnchorPane dummyBoardContainer;

    /**
     * Sets the application coordinator reference
     *
     * @param coordinator the application coordinator
     */
    @Override
    public <T extends CommonApplicationCoordinator> void setCoordinator(T coordinator) {
        super.setCoordinator(coordinator);
        log.debug("Setting coordinator in AILayoutController: {}", coordinator.getClass().getSimpleName());

        // Initialize the AI controller with the coordinator

        for (CommonLayoutView commonLayoutView : uiElements) {
            var view = commonLayoutView.view();

            assert view != null; // Ensure the view is not null

            // Embed the view in the appropriate container based on the UI type
            if (commonLayoutView.ui() instanceof AIController) {
                aiContainer.getChildren().clear();
                AnchorPane.setTopAnchor(view, 0.0);
                AnchorPane.setBottomAnchor(view, 0.0);
                AnchorPane.setLeftAnchor(view, 0.0);
                AnchorPane.setRightAnchor(view, 0.0);
                aiContainer.getChildren().add(view);

                log.debug("AIController view added to AI container");
            } else if (commonLayoutView.ui() instanceof ChatController) {
                chatContainer.getChildren().clear();
                AnchorPane.setTopAnchor(view, 0.0);
                AnchorPane.setBottomAnchor(view, 0.0);
                AnchorPane.setLeftAnchor(view, 0.0);
                AnchorPane.setRightAnchor(view, 0.0);
                chatContainer.getChildren().add(view);

                log.debug("ChatController view added to chat container");
            } else if (commonLayoutView.ui() instanceof BoardController bc) {
                boardContainer.getChildren().clear();
                AnchorPane.setTopAnchor(view, 0.0);
                AnchorPane.setBottomAnchor(view, 0.0);
                AnchorPane.setLeftAnchor(view, 0.0);
                AnchorPane.setRightAnchor(view, 0.0);
                boardContainer.getChildren().add(view);



                log.debug("BoardController view added to board container");
            }
        }
    }

    @Override
    public void setClientGameModel(ClientGameModel model) {
        super.setClientGameModel(model);
    }

    @Override
    public List<Class<? extends CommonUI>> getUiElements() {
        return List.of(
                BoardController.class,
                ChatController.class,
                AIController.class
        );
    }

    @Override
    public String getResourcePath() {
        return "/de/lmu/roborally/view/AILayout.fxml";
    }
}
