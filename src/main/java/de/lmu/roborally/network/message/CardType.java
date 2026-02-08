package de.lmu.roborally.network.message;

import com.google.gson.annotations.SerializedName;

public enum CardType {

    // Programming Cards

    @SerializedName("MoveI")
    MOVE_I,

    @SerializedName("MoveII")
    MOVE_II,

    @SerializedName("MoveIII")
    MOVE_III,

    @SerializedName("TurnLeft")
    TURN_LEFT,

    @SerializedName("TurnRight")
    TURN_RIGHT,

    @SerializedName("UTurn")
    U_TURN,

    @SerializedName("BackUp")
    BACK_UP,

    @SerializedName("PowerUp")
    POWER_UP,

    @SerializedName("Again")
    AGAIN,

    // Damage Cards

    @SerializedName("Spam")
    SPAM,

    @SerializedName("Worm")
    WORM,

    @SerializedName("Virus")
    VIRUS,

    @SerializedName("Trojan")
    TROJAN,

    // Special Programming Cards

    @SerializedName("EnergyRoutine")
    ENERGY_ROUTINE,

    @SerializedName("SandboxRoutine")
    SANDBOX_ROUTINE,

    @SerializedName("WeaselRoutine")
    WEASEL_ROUTINE,

    @SerializedName("SpeedRoutine")
    SPEED_ROUTINE,

    @SerializedName("SpamFolder")
    SPAM_FOLDER,

    @SerializedName("RepeatRoutine")
    REPEAT_ROUTINE,

    @SerializedName("AdminPrivilege")
    ADMIN_PRIVILEGE,

    @SerializedName("RearLaser")
    REAR_LASER,

}
