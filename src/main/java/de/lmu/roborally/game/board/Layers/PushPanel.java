package de.lmu.roborally.game.board.Layers;

import de.lmu.roborally.common.types.Direction;
import de.lmu.roborally.game.Game;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.game.board.Tile;
import de.lmu.roborally.game.board.types.Layer;
import lombok.Getter;

import java.util.List;
import java.util.stream.Collectors;

public class PushPanel extends Layer {
    @Getter
    private final Direction pushDirection;
    private final List<Integer> registers;

    @Getter
    private final int pushStrength;

    public PushPanel(Direction direction, List<Integer> registers, int pushStrength) {
        this.pushDirection = direction;
        this.registers = registers;
        this.pushStrength = pushStrength;
    }

    @Override
    public String ressourcePath(Tile tile) {
        String registerNumbers = registers.stream().map(String::valueOf).collect(Collectors.joining());
        return "/de/lmu/roborally/assets/tiles/Elements/Pushers/Pusher" + pushDirection + registerNumbers + ".png";
    }

    @Override
    public void applyEffect(Game game, Player player) {
        game.moveRobot(player, pushStrength, pushDirection);
    }
}
