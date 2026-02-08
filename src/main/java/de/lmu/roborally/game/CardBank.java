package de.lmu.roborally.game;

import de.lmu.roborally.game.cards.*;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manages all card decks in the game (Programming, Damage, Upgrade cards)
 */
public class CardBank {
    private final Game game;
    private List<Card> programmingDeck;
    private List<Card> spamCards;
    private List<Card> wormCards;
    private List<Card> virusCards;
    private List<Card> trojanCards;
    @Getter
    private int energyCubes;

    public CardBank(Game game) {
        this.game = game;
        this.energyCubes = 100; // Start with 100 energy cubes
        initializeDecks();
    }

    /**
     * Initialize all card decks
     */
    private void initializeDecks() {
        initProgrammingDeck();
        initDamageCards();
    }

    /**
     * Create the standard programming deck
     */
    private void initProgrammingDeck() {
        programmingDeck = new ArrayList<>();

        // Movement Cards
        // 5x Move I
        for (int i = 0; i < 5; i++) {
            programmingDeck.add(new MoveOneField());
        }

        // 3x Move II
        for (int i = 0; i < 3; i++) {
            programmingDeck.add(new MoveTwoFields());
        }

        // 1x Move III
        programmingDeck.add(new MoveThreeFields());

        // Turn Cards
        // 3x Turn Right
        for (int i = 0; i < 3; i++) {
            programmingDeck.add(new TurnRight());
        }

        // 3x Turn Left
        for (int i = 0; i < 3; i++) {
            programmingDeck.add(new TurnLeft());
        }

        // 1x U-Turn
        programmingDeck.add(new UTurn());

        // 1x Back Up
        programmingDeck.add(new BackUp());

        // Special Cards
        // 1x Power Up
        programmingDeck.add(new PowerUp());

        // 2x Again (RepeatCard)
        for (int i = 0; i < 2; i++) {
            programmingDeck.add(new RepeatCard());
        }

        // Shuffle the deck
        Collections.shuffle(programmingDeck);

        // Set game reference for all cards
        for (Card card : programmingDeck) {
            card.setGame(game);
        }
    }

    /**
     * Initialize damage card decks
     */
    private void initDamageCards() {
        // Initialize Spam cards (36x)
        spamCards = new ArrayList<>();
        for (int i = 0; i < 36; i++) {
            Spam spam = new Spam();
            spam.setGame(game);
            spamCards.add(spam);
        }

        // Initialize Worm cards (6x)
        wormCards = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            Worm worm = new Worm();
            worm.setGame(game);
            wormCards.add(worm);
        }

        // Initialize Virus cards (18x)
        virusCards = new ArrayList<>();
        for (int i = 0; i < 18; i++) {
            Virus virus = new Virus();
            virus.setGame(game);
            virusCards.add(virus);
        }

        // Initialize Trojan cards (12x) - unchanged
        trojanCards = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            Trojan trojan = new Trojan();
            trojan.setGame(game);
            trojanCards.add(trojan);
        }
    }

    /**
     * Draw a damage card of specified type
     */
    /**
     * Draw a damage card of specified type
     */
    public Card drawDamageCard(Class<? extends Card> cardType) {
        if (cardType == Spam.class && !spamCards.isEmpty()) {
            return spamCards.remove(spamCards.size() - 1);
        } else if (cardType == Worm.class && !wormCards.isEmpty()) {
            return wormCards.remove(wormCards.size() - 1);
        } else if (cardType == Virus.class && !virusCards.isEmpty()) {
            return virusCards.remove(virusCards.size() - 1);
        } else if (cardType == Trojan.class && !trojanCards.isEmpty()) {
            return trojanCards.remove(trojanCards.size() - 1);
        }
        return null;
    }


    /**
     * Remove an energy cube from the bank
     */
    public boolean removeEnergyCube() {
        if (energyCubes > 0) {
            energyCubes--;
            return true;
        }
        return false;
    }

    /**
     * Add a virus card back to the bank (for unused cards)
     */
    public void addSpamCard(Spam sp) {
        if (sp != null) {
            sp.setGame(game);
            spamCards.add(sp);
        }
    }


    /**
     * Get remaining damage card counts
     */
    public int getSpamCardsLeft() {
        return spamCards.size();
    }

    public int getWormCardsLeft() {
        return wormCards.size();
    }

    public int getVirusCardsLeft() {
        return virusCards.size();
    }

    public int getTrojanCardsLeft() {
        return trojanCards.size();
    }
}