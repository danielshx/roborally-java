package de.lmu.roborally.client.lib;

import de.lmu.roborally.network.message.CardType;

/**
 * CardTypeRessource is an enum that maps CardType to their corresponding resource paths.
 * It provides a method to retrieve the resource path based on the CardType.
 */
public enum CardTypeRessource {

    // Programming Cards
    MOVE_I(CardType.MOVE_I, "MoveOne.png"),
    MOVE_II(CardType.MOVE_II, "MoveTwo.png"),
    MOVE_III(CardType.MOVE_III, "MoveThree.png"),
    TURN_LEFT(CardType.TURN_LEFT, "TurnLeft.png"),
    TURN_RIGHT(CardType.TURN_RIGHT, "TurnRight.png"),
    U_TURN(CardType.U_TURN, "UTurn.png"),
    BACK_UP(CardType.BACK_UP, "BackUp.png"),
    POWER_UP(CardType.POWER_UP, "PowerUp.png"),
    AGAIN(CardType.AGAIN, "Again.png"),

    // Damage Cards
    SPAM(CardType.SPAM, "Spam.png"),
    WORM(CardType.WORM, "Worm.png"),
    VIRUS(CardType.VIRUS, "Virus.png"),
    TROJAN(CardType.TROJAN, "TrojanHorse.png"),

    // Special Programming Cards
    ENERGY_ROUTINE(CardType.ENERGY_ROUTINE, "EnergyRoutine.png"),
    SANDBOX_ROUTINE(CardType.SANDBOX_ROUTINE, "SandboxRoutine.png"),
    WEASEL_ROUTINE(CardType.WEASEL_ROUTINE, "WeaselRoutine.png"),
    SPEED_ROUTINE(CardType.SPEED_ROUTINE, "SpeedRoutine.png"),
    SPAM_FOLDER(CardType.SPAM_FOLDER, "SpamFolder.png"),
    REPEAT_ROUTINE(CardType.REPEAT_ROUTINE, "RepeatRoutine.png");

    /**
     * The resource path for the card type.
     */
    public final String ressourcePath;

    /**
     * The CardType associated with this resource.
     */
    public final CardType cardType;

    /**
     * Constructor for CardTypeRessource.
     *
     * @param cardType     the CardType associated with this resource
     * @param ressourcePath the resource path for the card type
     */
    CardTypeRessource(CardType cardType, String ressourcePath) {
        this.cardType = cardType;
        this.ressourcePath = ressourcePath;
    }

    /**
     * Returns the resource path for the given CardType.
     *
     * @param cardType the CardType to get the resource path for
     * @return CardTypeRessource corresponding to the CardType
     */
    public static CardTypeRessource fromCardType(CardType cardType) {
        for (CardTypeRessource cardTypeRessource : CardTypeRessource.values()) {
            if (cardTypeRessource.cardType == cardType) {
                return cardTypeRessource;
            }
        }
        throw new IllegalArgumentException("No CTL found for CardType: " + cardType);
    }
}
