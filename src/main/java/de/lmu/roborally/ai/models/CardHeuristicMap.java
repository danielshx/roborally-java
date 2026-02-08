package de.lmu.roborally.ai.models;

import de.lmu.roborally.network.message.CardType;

import java.util.Arrays;

/**
 * Enum representing the card types used in the AI's movement and actions.
 */
enum CardHeuristicMap {
    MOVE_I(CardType.MOVE_I, 1, 0),
    MOVE_II(CardType.MOVE_II, 2, 0),
    MOVE_III(CardType.MOVE_III, 3, 0),
    TURN_LEFT(CardType.TURN_LEFT, 0, -1),
    TURN_RIGHT(CardType.TURN_RIGHT, 0, 1),

    U_TURN(CardType.U_TURN, 0, 2),

    AGAIN(CardType.AGAIN, 0, 0),

    ADMIN_PRIVILEGE(CardType.ADMIN_PRIVILEGE, 0, 0),

    BACK_UP(CardType.BACK_UP, -1, 0),  // Back up moves 1 tile backwards

    POWER_UP(CardType.POWER_UP, 0, 0),  // Power up doesn't move

    REAR_LASER(CardType.REAR_LASER, 0, 0),  // Rear laser doesn't move

    SANDBOX_ROUTINE(CardType.SANDBOX_ROUTINE, 0, 0),  // Sandbox routine doesn't move

    SPAM(CardType.SPAM, 0, 0),  // Spam doesn't move

    SPEED_ROUTINE(CardType.SPEED_ROUTINE, 0, 0),  // Speed routine doesn't move

    TROJAN(CardType.TROJAN, 0, 0),  // Trojan doesn't move

    VIRUS(CardType.VIRUS, 0, 0),  // Virus doesn't move

    WORM(CardType.WORM, 0, 0);  // Worm doesn't move


    final CardType cardType;
    int moveDistance;
    int turnDistance;

    CardHeuristicMap(CardType cardType, int moveDistance, int turnDistance) {
        this.cardType = cardType;
        this.moveDistance = moveDistance;
        this.turnDistance = turnDistance;
    }

    /**
     * Gets a CardHeuristicMap by its CardType.
     *
     * @param cardType the CardType to search for
     *
     * @return the CardHeuristicMap corresponding to the given CardType
     *
     * @throws IllegalArgumentException if the CardType is not found
     */
    public static CardHeuristicMap getByCardType(CardType cardType) {
        return Arrays.stream(values())
                .filter(card -> card.cardType == cardType)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Card type not found: " + cardType));
    }
}
