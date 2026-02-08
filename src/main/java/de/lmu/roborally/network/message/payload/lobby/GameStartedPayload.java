package de.lmu.roborally.network.message.payload.lobby;

import de.lmu.roborally.network.message.map.Field;
import de.lmu.roborally.network.message.payload.Payload;
import lombok.Getter;

public class GameStartedPayload implements Payload {

    @Getter
    private final int energy;
    private final Field[][][] gameMap;

    public GameStartedPayload(int energy, Field[][][] gameMap) {
        this.energy = energy;
        this.gameMap = gameMap;
    }

    public Field[][][] getGameMap() {
        return gameMap;
    }
}
