package de.lmu.roborally.game.cards;

import de.lmu.roborally.game.GameMessageSender;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.Message;
import de.lmu.roborally.network.message.factory.ServerMessageFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Map;

/**
 * The {@code RepeatRoutine} card repeats the programming
 * from the player's previous register.
 * <p>
 * If the previous register contained a damage card, the player
 * draws a random card from their deck and plays it instead.
 * If the previous register executed multiple programming cards
 * due to an upgrade, the second card is re-executed.
 */
public class RepeatCard extends Card {
    private static final Logger logger = LogManager.getLogger(RepeatCard.class);

    public RepeatCard() {
        super(CardType.AGAIN);
    }

    @Override
    public void playCard(Player player, GameMessageSender sender) {
        logger.info("Player " + player.getName() + " plays RepeatRoutine card");

        // Discard the RepeatRoutine card itself
        player.discardCard();

        // Send CardPlayed message for the RepeatRoutine card
        Message cardPlayedMessage = ServerMessageFactory.createCardPlayedMessage(
                player.getClientID(), CardType.AGAIN);
        sender.send(cardPlayedMessage, player.getClientID());

        // Get the previous register index
        int previousRegister = getCurrentRegister() - 1;

        if (previousRegister < 0) {
            logger.info("RepeatRoutine: No previous register available - card has no effect");
            return;
        }

        // Get the card(s) from the previous register
        List<Card> previousRegisterCards = getPreviousRegisterCards(player, previousRegister);

        if (previousRegisterCards.isEmpty()) {
            logger.info("RepeatRoutine: Previous register was empty - card has no effect");
            return;
        }

        // Handle the repeat logic based on what was in the previous register
        executeRepeatLogic(player, sender, previousRegisterCards);
    }

    /**
     * Executes the repeat logic based on the previous register contents
     */
    private void executeRepeatLogic(Player player, GameMessageSender sender, List<Card> previousCards) {
        Card primaryCard = previousCards.get(0);

        // Check if the primary card was a damage card
        if (isDamageCard(primaryCard)) {
            handleDamageCardRepeat(player, sender);
            return;
        }

        // Handle upgrade scenario: if there were multiple cards, repeat the second one
        if (previousCards.size() > 1) {
            Card secondCard = previousCards.get(1);
            logger.info("RepeatRoutine: Repeating second card from upgrade: " + secondCard.getCardType());
            executeCard(player, sender, secondCard);
            return;
        }

        // Normal case: repeat the primary programming card
        logger.info("RepeatRoutine: Repeating primary card: " + primaryCard.getCardType());
        executeCard(player, sender, primaryCard);
    }

    /**
     * Handles the case where the previous register contained a damage card
     */
    private void handleDamageCardRepeat(Player player, GameMessageSender sender) {
        logger.info("RepeatRoutine: Previous register contained damage card - drawing random programming card");

        Card randomCard = drawRandomProgrammingCard(player);

        if (randomCard != null) {
            logger.info("RepeatRoutine: Drew random card: " + randomCard.getCardType());
            executeCard(player, sender, randomCard);
        } else {
            logger.info("RepeatRoutine: No programming cards available - card completely wasted");
        }
    }

    /**
     * Executes a card without discarding it (since it's a repeat)
     */
    private void executeCard(Player player, GameMessageSender sender, Card cardToExecute) {
        try {
            // Create a new instance of the card to execute
            Card cardInstance = createCardInstance(cardToExecute.getCardType());

            if (cardInstance != null) {
                cardInstance.setGame(this.game);
                cardInstance.playCard(player, sender);
            } else {
                logger.error("RepeatRoutine: Could not create instance for card type: " + cardToExecute.getCardType());
            }
        } catch (Exception e) {
            logger.error("RepeatRoutine: Error executing repeated card: " + e.getMessage());
        }
    }

    /**
     * Draws a random programming card from the player's deck
     */
    private Card drawRandomProgrammingCard(Player player) {
        if (player.getDeck() == null) return null;

        // Try programming deck first
        if (!player.getDeck().getProgrammingDeck().isEmpty()) {
            int deckSize = player.getDeck().getProgrammingDeck().size();
            int randomIndex = (int) (Math.random() * deckSize);
            return player.getDeck().getProgrammingDeck().remove(randomIndex);
        }

        // If programming deck is empty, reshuffle discard pile
        if (!player.getDeck().getDiscardPile().isEmpty()) {
            // Move all non-damage cards from discard to programming deck
            player.getDeck().getDiscardPile().removeIf(card -> {
                if (!isDamageCard(card)) {
                    player.getDeck().getProgrammingDeck().add(card);
                    return true;
                }
                return false;
            });

            // Try drawing again after reshuffle
            if (!player.getDeck().getProgrammingDeck().isEmpty()) {
                int deckSize = player.getDeck().getProgrammingDeck().size();
                int randomIndex = (int) (Math.random() * deckSize);
                return player.getDeck().getProgrammingDeck().remove(randomIndex);
            }
        }

        return null;
    }

    /**
     * Creates a new instance of a card based on its type
     */
    private Card createCardInstance(CardType cardType) {
        return switch (cardType) {
            case MOVE_I -> new MoveOneField();
            case MOVE_II -> new MoveTwoFields();
            case MOVE_III -> new MoveThreeFields();
            case TURN_LEFT -> new TurnLeft();
            case TURN_RIGHT -> new TurnRight();
            case U_TURN -> new UTurn();
            case BACK_UP -> new BackUp();
            case POWER_UP -> new PowerUp();
            case AGAIN -> new RepeatCard(); // Should not happen, but for completeness
            // Add other programming card types as needed
            default -> {
                logger.error("RepeatRoutine: Unknown card type for repeat: " + cardType);
                yield null;
            }
        };
    }

    /**
     * Checks if a card is a damage card
     */
    private boolean isDamageCard(Card card) {
        CardType cardType = card.getCardType();
        return cardType == CardType.SPAM ||
                cardType == CardType.WORM ||
                cardType == CardType.VIRUS ||
                cardType == CardType.TROJAN;
    }

    /**
     * Gets the current register index from the game state
     */
    private int getCurrentRegister() {
        if (game != null) {
            return game.getCurrentRegister();
        }

        logger.error("RepeatRoutine: Game instance not available, cannot determine current register");
        return -1; // Error state
    }

    /**
     * Gets the cards that were executed in the previous register
     */
    private List<Card> getPreviousRegisterCards(Player player, int registerIndex) {
        try {
            // NEU: Erst in executed history schauen
            if (game != null) {
                Card executedCard = game.getExecutedCard(player.getClientID(), registerIndex);
                if (executedCard != null) {
                    logger.info("RepeatCard: Found executed card in history: " + executedCard.getCardType());
                    return List.of(executedCard);
                }
            }

            // FALLBACK: Original-Logik (falls noch im Register)
            Map<Integer, Card> register = player.getDeck().getRegister();
            if (register.containsKey(registerIndex)) {
                Card primaryCard = register.get(registerIndex);
                return List.of(primaryCard);
            }
        } catch (Exception e) {
            logger.error("Error accessing previous register: " + e.getMessage());
        }

        return List.of();
    }

    @Override
    public boolean canPlay(Player player) {
        // RepeatRoutine can always be played, though it might have no effect
        return true;
    }

}