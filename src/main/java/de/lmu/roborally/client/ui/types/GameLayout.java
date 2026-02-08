package de.lmu.roborally.client.ui.types;

import de.lmu.roborally.client.ClientGameModel;
import de.lmu.roborally.client.lib.UIFramework.CommonApplicationCoordinator;
import de.lmu.roborally.client.lib.UIFramework.CommonLayout;
import de.lmu.roborally.client.lib.UIFramework.CommonUI;

/**
 * GameLayout is an abstract class that extends CommonLayout and implements GameUI.
 * It provides a structure for game-specific layouts, ensuring that UI elements are initialized
 * and that the client game model is set for all UI components.
 */
public abstract class GameLayout extends CommonLayout implements GameUI {
    /**
     * Sets the coordinator for all UI elements in this layout.
     * This method initializes the UI elements if they have not been initialized yet,
     * and then sets the coordinator for each UI element that implements CommonUI.
     * @param coordinator the coordinator to set
     * @param <T>        the type of the coordinator, extending CommonApplicationCoordinator
     */
    @Override
    public <T extends CommonApplicationCoordinator> void setCoordinator(T coordinator) {
        initializeUiElements();
        for (CommonLayoutView commonLayoutView : uiElements) {
            if (commonLayoutView.ui() instanceof CommonUI cgmUi) {
                cgmUi.setCoordinator(coordinator);
            }
        }
    }

    /**
     * Sets the client game model for all UI elements in this layout.
     * This method initializes the UI elements if they have not been initialized yet,
     * and then sets the client game model for each UI element that implements GameUI.
     * @param model the client game model to set
     */
    @Override
    public void setClientGameModel(ClientGameModel model) {
        this.initializeUiElements();
        for (CommonLayoutView ui : this.uiElements) {
            if (ui.ui() instanceof GameUI gameUi) {
                gameUi.setClientGameModel(model);
            }
        }
    }
}
