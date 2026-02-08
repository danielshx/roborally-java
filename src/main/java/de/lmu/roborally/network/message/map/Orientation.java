package de.lmu.roborally.network.message.map;

import com.google.gson.annotations.SerializedName;
import de.lmu.roborally.common.types.Direction;

public enum Orientation {

    @SerializedName("top")
    TOP,

    @SerializedName("bottom")
    BOTTOM,

    @SerializedName("right")
    RIGHT,

    @SerializedName("left")
    LEFT,

    @SerializedName("clockwise")
    CLOCKWISE,

    @SerializedName("counterclockwise")
    COUNTERCLOCKWISE;

    public static Orientation fromDirection(Direction direction) {
        return switch (direction) {
            case NORTH -> TOP;
            case SOUTH -> BOTTOM;
            case EAST -> RIGHT;
            case WEST -> LEFT;
        };
    }
}
