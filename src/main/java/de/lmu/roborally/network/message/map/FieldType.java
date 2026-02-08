package de.lmu.roborally.network.message.map;

import com.google.gson.annotations.SerializedName;

public enum FieldType {

    @SerializedName("Empty")
    EMPTY,

    @SerializedName("StartPoint")
    START_POINT,

    @SerializedName("ConveyorBelt")
    CONVEYOR_BELT,

    @SerializedName("PushPanel")
    PUSH_PANEL,

    @SerializedName("Gear")
    GEAR,

    @SerializedName("Pit")
    PIT,

    @SerializedName("EnergySpace")
    ENERGY_SPACE,

    @SerializedName("Wall")
    WALL,

    @SerializedName("Laser")
    LASER,

    @SerializedName("Antenna")
    ANTENNA,

    @SerializedName("CheckPoint")
    CHECK_POINT,

    @SerializedName("RestartPoint")
    RESTART_POINT
}
