package de.lmu.roborally.network.message;

import com.google.gson.annotations.SerializedName;

public enum MessageType {

    // 2 Connection Setup

    @SerializedName("HelloClient")
    HELLO_CLIENT,

    @SerializedName("Alive")
    ALIVE,

    @SerializedName("HelloServer")
    HELLO_SERVER,

    @SerializedName("Welcome")
    WELCOME,

    // 3 Lobby

    @SerializedName("PlayerValues")
    PLAYER_VALUES,

    @SerializedName("PlayerAdded")
    PLAYER_ADDED,

    @SerializedName("SetStatus")
    SET_STATUS,

    @SerializedName("PlayerStatus")
    PLAYER_STATUS,

    @SerializedName("SelectMap")
    SELECT_MAP,

    @SerializedName("MapSelected")
    MAP_SELECTED,

    @SerializedName("GameStarted")
    GAME_STARTED,

    // 4 Chat Messages

    @SerializedName("SendChat")
    SEND_CHAT,

    @SerializedName("ReceivedChat")
    RECEIVED_CHAT,

    // 5 Special Messages

    @SerializedName("Error")
    ERROR,

    @SerializedName("ConnectionUpdate")
    CONNECTION_UPDATE,

    // 6 Playing Cards

    @SerializedName("PlayCard")
    PLAY_CARD,

    @SerializedName("CardPlayed")
    CARD_PLAYED,

    // 7 Handle Move

    @SerializedName("CurrentPlayer")
    CURRENT_PLAYER,

    @SerializedName("ActivePhase")
    ACTIVE_PHASE,

    // 7.1 Setup Phase

    @SerializedName("SetStartingPoint")
    SET_STARTING_POINT,

    @SerializedName("StartingPointTaken")
    STARTING_POINT_TAKEN,

    // 7.2 Upgrade Phase

    // 7.3 Programming Phase

    @SerializedName("YourCards")
    YOUR_CARDS,

    @SerializedName("NotYourCards")
    NOT_YOUR_CARDS,

    @SerializedName("ShuffleCoding")
    SHUFFLE_CODING,

    @SerializedName("SelectedCard")
    SELECTED_CARD,

    @SerializedName("CardSelected")
    CARD_SELECTED,

    @SerializedName("SelectionFinished")
    SELECTION_FINISHED,

    @SerializedName("TimerStarted")
    TIMER_STARTED,

    @SerializedName("TimerEnded")
    TIMER_ENDED,

    @SerializedName("CardsYouGotNow")
    CARDS_YOU_GOT_NOW,

    // 7.4 Activation Phase

    @SerializedName("CurrentCards")
    CURRENT_CARDS,

    @SerializedName("ReplaceCard")
    REPLACE_CARD,

    // 8 Actions, Events und Effects

    @SerializedName("Movement")
    MOVEMENT,

    @SerializedName("PlayerTurning")
    PLAYER_TURNING,

    @SerializedName("DrawDamage")
    DRAW_DAMAGE,

    @SerializedName("PickDamage")
    PICK_DAMAGE,

    @SerializedName("SelectedDamage")
    SELECTED_DAMAGE,

    @SerializedName("Animation")
    ANIMATION,

    @SerializedName("Reboot")
    REBOOT,

    @SerializedName("RebootDirection")
    REBOOT_DIRECTION,

    @SerializedName("Energy")
    ENERGY,

    @SerializedName("CheckPointReached")
    CHECK_POINT_REACHED,

    @SerializedName("GameFinished")
    GAME_FINISHED

}
