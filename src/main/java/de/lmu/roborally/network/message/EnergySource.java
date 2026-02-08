package de.lmu.roborally.network.message;

import com.google.gson.annotations.SerializedName;

public enum EnergySource {

    @SerializedName("PowerUpCard")
    POWER_UP_CARD,

    @SerializedName("EnergySpace")
    ENERGY_SPACE
}
