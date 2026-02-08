package de.lmu.roborally.game.cards;

import de.lmu.roborally.game.GameMessageSender;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.factory.ServerMessageFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The {@code AdminPrivilege} card allows the player to immediately reorder
 * their program registers before execution. This lets the player adjust
 * their planned movements and actions to adapt to the current game state.
 * <p>
 * This card can be played at the start of a programming phase, giving
 * the player an advantage by modifying their register sequence before
 * it is locked in.
 */
public class AdminCard extends Card {
    private static final Logger logger = LogManager.getLogger(AdminCard.class);

    /**
     * Energy cost for AdminPrivilege upgrade card
     */
    private static final int ADMIN_PRIVILEGE_COST = 3;

    /**
     * Constructor for AdminPrivilege as a regular programming card
     */
    public AdminCard() {
        super(CardType.ADMIN_PRIVILEGE);
    }

    /**
     * Constructor for AdminPrivilege as an upgrade card
     *
     * @param isPermanent Whether this upgrade is permanent
     */
    public AdminCard(boolean isPermanent) {
        super(CardType.ADMIN_PRIVILEGE, ADMIN_PRIVILEGE_COST, isPermanent);
    }

    @Override
    public void playCard(Player player, GameMessageSender sender) {
        logger.info("Player " + player.getName() + " plays AdminPrivilege card - allowing register reorder");

        // Discard the AdminPrivilege card after use (for upgrade cards)
        if (isUpgrade()) {
            player.discardCard();
            // Spend energy for upgrade card
            player.decreaseEnergy(getEnergyCost());
        }

        // Get current register state
        Map<Integer, Card> currentRegister = player.getDeck().getRegister();

        if (currentRegister == null || currentRegister.isEmpty()) {
            logger.info("AdminPrivilege effect failed: No cards in register to reorder");
            sender.sendWithDelay(
                    ServerMessageFactory.createCardPlayedMessage(
                            player.getClientID(),
                            CardType.ADMIN_PRIVILEGE
                    )
            );
            return;
        }

        // Perform register reordering
        reorderProgramRegisters(player, sender, currentRegister);

        // Send message about AdminPrivilege card being played
        sender.sendWithDelay(
                ServerMessageFactory.createCardPlayedMessage(
                        player.getClientID(),
                        CardType.ADMIN_PRIVILEGE
                )
        );

        logger.info("AdminPrivilege effect completed for player " + player.getName());
    }

    /**
     * Reorders the programming registers according to player's strategic preference
     * In a real implementation, this would involve client interaction for player choice
     */
    private void reorderProgramRegisters(Player player, GameMessageSender sender, Map<Integer, Card> currentRegister) {
        logger.info("AdminPrivilege: Reordering registers for " + player.getName());

        // Get all cards currently in registers (slots 0-4)
        List<Card> registerCards = new ArrayList<>();
        List<Integer> occupiedSlots = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            if (currentRegister.containsKey(i) && currentRegister.get(i) != null) {
                registerCards.add(currentRegister.get(i));
                occupiedSlots.add(i);
                logger.info("  Register " + i + ": " + currentRegister.get(i).getCardType());
            }
        }

        if (registerCards.isEmpty()) {
            logger.info("AdminPrivilege: No cards to reorder");
            return;
        }

        // Strategy: Optimize register order for better execution
        // This is a simplified implementation - in a real game,
        // the player would choose the new order via UI
        List<Card> optimizedOrder = optimizeRegisterOrder(registerCards);

        // Clear current register slots
        for (Integer slot : occupiedSlots) {
            currentRegister.remove(slot);
        }

        // Place cards in new optimized order
        for (int i = 0; i < optimizedOrder.size() && i < occupiedSlots.size(); i++) {
            int slot = occupiedSlots.get(i);
            currentRegister.put(slot, optimizedOrder.get(i));
            logger.info("  Reordered Register " + slot + ": " + optimizedOrder.get(i).getCardType());
        }

        // In a real implementation, you might also send a message to update client UI
        // This could be a special message type for register updates
        logger.info("AdminPrivilege: Register reordering completed");
    }

    /**
     * Simple optimization strategy for register order
     * In practice, this would be player-controlled via UI
     */
    private List<Card> optimizeRegisterOrder(List<Card> cards) {
        List<Card> optimized = new ArrayList<>(cards);

        // Simple strategy: prioritize movement cards, then special actions
        optimized.sort((card1, card2) -> {
            int priority1 = getCardPriority(card1);
            int priority2 = getCardPriority(card2);
            return Integer.compare(priority2, priority1); // Higher priority first
        });

        return optimized;
    }

    /**
     * Assigns priority values to cards for strategic ordering
     */
    private int getCardPriority(Card card) {
        return switch (card.getCardType()) {
            case MOVE_III -> 9; // Highest priority - powerful movement
            case MOVE_II -> 8;
            case POWER_UP -> 7; // High priority - energy gain
            case MOVE_I -> 6;
            case TURN_LEFT, TURN_RIGHT -> 5; // Medium priority - positioning
            case U_TURN -> 4;
            case BACK_UP -> 3; // Lower priority - defensive
            case AGAIN -> 2; // Depends on context
            default -> 1; // Lowest priority for unknown cards
        };
    }

    @Override
    public boolean canPlay(Player player) {
        // AdminPrivilege can be played if player has cards in registers
        if (player.getDeck() == null || player.getDeck().getRegister() == null) {
            return false;
        }

        // For upgrade cards, check energy cost
        if (isUpgrade() && player.getEnergyCubes() < getEnergyCost()) {
            return false;
        }

        // Check if there are any cards in the register to reorder
        Map<Integer, Card> register = player.getDeck().getRegister();
        for (int i = 0; i < 5; i++) {
            if (register.containsKey(i) && register.get(i) != null) {
                return true; // At least one card in register
            }
        }

        return false; // No cards to reorder
    }

    /**
     * Checks if this AdminPrivilege card would be effective
     */
    public boolean wouldBeEffective(Player player) {
        if (player.getDeck() == null || player.getDeck().getRegister() == null) {
            return false;
        }

        // Count cards in register
        Map<Integer, Card> register = player.getDeck().getRegister();
        int cardCount = 0;
        for (int i = 0; i < 5; i++) {
            if (register.containsKey(i) && register.get(i) != null) {
                cardCount++;
            }
        }

        // Effective if there are multiple cards that could benefit from reordering
        return cardCount >= 2;
    }

    /**
     * Gets the strategic value of playing this card
     */
    public int getStrategicValue(Player player) {
        if (!wouldBeEffective(player)) {
            return 1; // Low value if not effective
        }

        // Higher value if player has many cards to optimize
        Map<Integer, Card> register = player.getDeck().getRegister();
        int cardCount = 0;
        boolean hasHighValueCards = false;

        for (int i = 0; i < 5; i++) {
            if (register.containsKey(i) && register.get(i) != null) {
                cardCount++;
                Card card = register.get(i);
                if (card.getCardType() == CardType.MOVE_III ||
                        card.getCardType() == CardType.POWER_UP ||
                        card.getCardType() == CardType.MOVE_II) {
                    hasHighValueCards = true;
                }
            }
        }

        // Strategic value increases with number of cards and presence of high-value cards
        int baseValue = Math.min(cardCount * 2, 8);
        return hasHighValueCards ? baseValue + 2 : baseValue;
    }
}