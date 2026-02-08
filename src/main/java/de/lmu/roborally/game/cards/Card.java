package de.lmu.roborally.game.cards;

import de.lmu.roborally.game.Game;
import de.lmu.roborally.game.GameMessageSender;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.network.message.CardType;
import lombok.Getter;
import lombok.Setter;

/**
 * Abstract base class for all cards in RoboRally.
 * This class is used for programming cards, damage cards, and upgrade cards.
 */
@Getter
public abstract class Card {

    /**
     * The type of this card
     */
    private final CardType cardType;
    /**
     * Energy cost for upgrade cards (-1 for non-upgrade cards)
     */
    private final int energyCost;
    /**
     * Whether this is an upgrade card
     */
    private final boolean isUpgrade;
    /**
     * Whether this upgrade is permanent (only for upgrade cards)
     */
    private final boolean isPermanent;
    /**
     * Reference to the game instance
     */
    @Setter
    protected Game game;

    /**
     * Constructor for regular cards (programming and damage cards)
     */
    protected Card(CardType cardType) {
        this.cardType = cardType;
        this.energyCost = -1;
        this.isUpgrade = false;
        this.isPermanent = false;
    }

    /**
     * Constructor for upgrade cards
     */
    protected Card(CardType cardType, int energyCost, boolean isPermanent) {
        this.cardType = cardType;
        this.energyCost = energyCost;
        this.isUpgrade = true;
        this.isPermanent = isPermanent;
    }

    /**
     * Abstract method that must be implemented by each card type.
     * This method defines what happens when the card is played.
     *
     * @param player The player who plays the card
     * @param sender The message sender for client communication
     */
    public abstract void playCard(Player player, GameMessageSender sender);

    /**
     * Method to check if this card can be played by the given player.
     * Override this in specific cards if special conditions are needed.
     */
    public boolean canPlay(Player player) {
        // For upgrade cards, check if player has enough energy
        return !isUpgrade || player.getEnergyCubes() >= energyCost;
    }

    @Override
    public String toString() {
        return cardType.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Card card = (Card) obj;
        return cardType == card.cardType;
    }

    @Override
    public int hashCode() {
        return cardType.hashCode();
    }
}