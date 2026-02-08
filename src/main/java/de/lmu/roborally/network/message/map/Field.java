package de.lmu.roborally.network.message.map;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * Represents the field of a game board.
 * */
@Getter
@Setter
public class Field {

    private final FieldType type;
    private final BoardType isOnBoard;
    private List<Orientation> orientations;
    private int count;
    private int speed;
    private List<Integer> registers;


    public Field(FieldType type, BoardType isOnBoard) {
        this.type = type;
        this.isOnBoard = isOnBoard;

    }

    public FieldType getType() {
        return type;
    }

    public BoardType getIsOnBoard() {
        return isOnBoard;
    }
}
