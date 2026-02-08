package de.lmu.roborally.network.message;

import com.google.gson.annotations.SerializedName;

public enum MapType {

    @SerializedName("Dizzy Highway")
    DIZZY_HIGHWAY,

    @SerializedName("Lost Bearings")
    LOST_BEARINGS,

    @SerializedName("Death Trap")
    DEATH_TRAP,

    @SerializedName("Extra Crispy")
    EXTRA_CRISPY,

    @SerializedName("Twister")
    TWISTER

}
