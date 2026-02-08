package de.lmu.roborally.game;

import de.lmu.roborally.game.cards.Card;
import lombok.Getter;
import lombok.Setter;

/**
 * Represents a player in the game, which controls a robot.
 */
public class Player {
    @Setter
    @Getter
    private int clientID;
    @Getter
    @Setter
    private String name;
    @Getter
    @Setter
    private Robot robot;
    @Getter
    @Setter
    private Deck deck;
    @Getter
    @Setter
    private int energyCubes;

    /**
     * Constructs a Player.
     */
    public Player(int clientID, Robot robot, String username) {
        this.clientID = clientID;
        this.robot = robot;
        this.deck = new Deck();
        this.name = username;
        this.energyCubes = 5; // Startwert explizit setzen
    }

    /**
     * Increases the player's energy by 1
     */
    public void increaseEnergy() {
        this.energyCubes++;
    }

    /**
     * Increases the player's energy by a specific amount
     */
    public void increaseEnergy(int amount) {
        this.energyCubes += amount;
    }

    /**
     * Decreases the player's energy by a specific amount
     */
    public void decreaseEnergy(int amount) {
        this.energyCubes = Math.max(0, this.energyCubes - amount);
    }

    /**
     * Adds a card to the player's discard pile
     */
    public void addCard(Card card) {
        if (deck != null) {
            deck.discard(card); // ersetzt deck.addCard(...)
        }
    }

    /**
     * Draws and discards the top card from the programming deck
     */
    public void discardCard() {
        if (deck != null) {
            Card topCard = deck.drawProgrammingCard(); // ersetzt deck.discardTop()
            if (topCard != null) {
                deck.discard(topCard);
            }
        }
    }

    /**
     * Discards a specific card to the discard pile
     */
    public void discardCard(Card card) {
        if (deck != null) {
            deck.discard(card); // ersetzt deck.removeCard(...)
        }
    }


    /**
     * Checks if player has enough energy for an action
     */
    public boolean hasEnergy(int required) {
        return this.energyCubes >= required;
    }

}
