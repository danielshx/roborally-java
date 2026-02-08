package de.lmu.roborally.game;

import de.lmu.roborally.game.cards.*;
import de.lmu.roborally.network.message.CardType;
import lombok.Getter;
import lombok.Setter;

import java.util.*;

public class Deck {

    /**
     * Contains the player's main deck of programming cards.
     * Players draw from this deck when selecting cards for their program.
     */
    @Getter
    @Setter
    private List<Card> programmingDeck;

    /**
     * Represents the current hand of 9 cards available for programming.
     * Players select cards from this hand to build their program register.
     */
    @Getter
    @Setter
    private List<Card> handCards;

    /**
     * Stores discarded cards that weren't selected from the hand.
     * Also serves as a reshuffle pile when the programming deck is empty.
     */
    @Getter
    @Setter
    private List<Card> discardPile;

    /**
     * Contains damage cards which were activated in the register.
     * These cards are removed from the cycle.
     */
    @Getter
    @Setter
    private List<Card> damageCards;

    /**
     * The player's program register where selected cards are placed.
     * Maps register slots (1-5) to the assigned programming cards.
     */
    @Getter
    @Setter
    private Map<Integer, Card> register;

    // cards entfernt – wird nicht mehr verwendet

    /**
     * Fills the programming deck with the right amount of cards
     */
    public Deck() {
        programmingDeck = new ArrayList<>();

        // Add 20 cards according to the quantity
        for (int i = 0; i < 4; i++) programmingDeck.add(new MoveOneField());
        for (int i = 0; i < 3; i++) programmingDeck.add(new MoveTwoFields());
        programmingDeck.add(new MoveThreeFields());
        for (int i = 0; i < 4; i++) programmingDeck.add(new TurnLeft());
        for (int i = 0; i < 4; i++) programmingDeck.add(new TurnRight());
        programmingDeck.add(new UTurn());
        programmingDeck.add(new BackUp());
        programmingDeck.add(new PowerUp());
        programmingDeck.add(new RepeatCard());

        //Mischen der Karten
        Collections.shuffle(programmingDeck);

        handCards = new ArrayList<>();
        discardPile = new ArrayList<>();
        register = new HashMap<>();
        damageCards = new ArrayList<>();
    }

    /**
     * Converts from the card class to the card enum (CardType)
     *
     * @param card    The card which should be convertet
     *
     * 
     */
    public static CardType toCardType(Card card) {
        // Starting Cards
        if (card instanceof MoveOneField) return CardType.MOVE_I;
        if (card instanceof MoveTwoFields) return CardType.MOVE_II;
        if (card instanceof MoveThreeFields) return CardType.MOVE_III;
        if (card instanceof TurnLeft) return CardType.TURN_LEFT;
        if (card instanceof TurnRight) return CardType.TURN_RIGHT;
        if (card instanceof UTurn) return CardType.U_TURN;
        if (card instanceof BackUp) return CardType.BACK_UP;
        if (card instanceof PowerUp) return CardType.POWER_UP;
        if (card instanceof RepeatCard) return CardType.AGAIN;

        // Damage cards or special cards
        if (card instanceof Spam) return CardType.SPAM;
        if (card instanceof Trojan) return CardType.TROJAN;
        if (card instanceof Energy) return CardType.ENERGY_ROUTINE;
        if (card instanceof SandboxRoutine) return CardType.SANDBOX_ROUTINE;
        if (card instanceof Speed) return CardType.SPEED_ROUTINE;
        if (card instanceof SpamFolder) return CardType.SPAM_FOLDER;
        if (card instanceof AdminCard) return CardType.ADMIN_PRIVILEGE;
        if (card instanceof RearLaser) return CardType.REAR_LASER;
        if (card instanceof Worm) return CardType.WORM;
        if (card instanceof Virus) return CardType.VIRUS;

        if (card == null) {
            return null; // Handle null case
        }

        throw new IllegalArgumentException("Unbekannte Karte: " + card.getClass().getSimpleName());
    }

    /**
     * Converts from the card enum (CardType) to the card class
     *
     * @param type    The type which should be convertet
     *
     * 
     */
    public static Card fromCardType(CardType type) {
        return switch (type) {
            case MOVE_I -> new MoveOneField();
            case MOVE_II -> new MoveTwoFields();
            case MOVE_III -> new MoveThreeFields();
            case TURN_LEFT -> new TurnLeft();
            case TURN_RIGHT -> new TurnRight();
            case U_TURN -> new UTurn();
            case BACK_UP -> new BackUp();
            case POWER_UP -> new PowerUp();
            case AGAIN -> new RepeatCard();

            // Damage cards or special cards
            case SPAM -> new Spam();
            case WORM -> new Worm();
            case VIRUS -> new Virus();
            case TROJAN -> new Trojan();
            case ENERGY_ROUTINE -> new Energy();
            case SANDBOX_ROUTINE -> new SandboxRoutine();
            /*            case WEASEL_ROUTINE -> new WeaselRoutine();*/
            case SPEED_ROUTINE -> new Speed();
            case SPAM_FOLDER -> new SpamFolder();
            case ADMIN_PRIVILEGE -> new AdminCard();
            case REAR_LASER -> new RearLaser();
            default -> throw new IllegalArgumentException("Unbekannter CardType: " + type);
        };
    }

    /**
     * Returns the register cards in ascending order (0–4) as CardType
     */
    public List<CardType> getRegisterCards() {
        List<CardType> cards = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            Card card = register.get(i);
            CardType cardType = card.getCardType();
            if (cardType != null) cards.add(cardType);
        }
        return cards;
    }

    /**
     * Removes the next card from the register.
     */
    public Card removeCurrentRegisterCard(int currentRegister) {

        return register.remove(currentRegister);
    }

    /**
     * Draw the top card from the programming deck,
     * reshuffle discard pile into it if empty
     */
    public Card drawProgrammingCard() {
        if (programmingDeck.isEmpty()) {
            reshuffleFromDiscard();
        }
        if (!programmingDeck.isEmpty()) {
            return programmingDeck.remove(programmingDeck.size() - 1);
        }
        return null;
    }

    /**
     * Peek at the top card without removing it
     */
    public Card peekTopProgrammingCard() {
        if (!programmingDeck.isEmpty()) {
            return programmingDeck.get(programmingDeck.size() - 1);
        }
        return null;
    }

    /**
     * Discard a card
     */
    public void discard(Card card) {
        discardPile.add(card);
    }

    /**
     * Reshuffle discard pile back into programming deck
     */
    private void reshuffleFromDiscard() {
        programmingDeck.addAll(discardPile);
        discardPile.clear();
        Collections.shuffle(programmingDeck);
    }

    /**
     * Get the size of the programming deck
     */
    public int size() {
        return programmingDeck.size();
    }

    /**
     * Clear the entire deck
     */
    public void clear() {
        programmingDeck.clear();
        discardPile.clear();
        handCards.clear();
        register.clear();
        damageCards.clear();
    }
}
