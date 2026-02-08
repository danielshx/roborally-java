package de.lmu.roborally.client.ui.types;

import de.lmu.roborally.client.ClientGameModel;
import de.lmu.roborally.client.lib.UIFramework.CommonUI;

/**
 * GameUI is an interface that extends CommonUI and provides methods specific to the game UI.
 * It allows setting the client game model, which is essential for updating the UI based on the game's state.
 */
public interface GameUI extends CommonUI {
    /**
     * Sets the client game model for this UI component.
     *
     * @param model the client game model to set
     */
    void setClientGameModel(ClientGameModel model);
}

