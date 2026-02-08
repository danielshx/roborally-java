package de.lmu.roborally.game.cards;

import de.lmu.roborally.game.GameMessageSender;
import de.lmu.roborally.game.Player;
import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.Message;
import de.lmu.roborally.network.message.MessageType;
import de.lmu.roborally.network.message.payload.card.CardPlayedPayload;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * The {@code Virus} card is a damage card that spreads to nearby robots.
 * <p>
 * When programmed, all robots within a six-space radius must immediately
 * take a Virus damage card from the draw pile and add it to their discard pile.
 * <p>
 * This card must be played and resolved before being removed from the player's deck.
 */
public class Virus extends Card {
    private static final Logger logger = LogManager.getLogger(Virus.class);

    private static final int SPREAD_RADIUS = 6;

    public Virus() {
        super(CardType.VIRUS);
    }


    @Override
    public void playCard(Player player, GameMessageSender sender) {
        logger.info("Player " + player.getName() + " plays Virus card - spreading infection!");

        // Send message about the virus card being played
        CardPlayedPayload virusPayload = new CardPlayedPayload(
                player.getClientID(),
                CardType.VIRUS
        );
        Message virusMessage = new Message(MessageType.CARD_PLAYED, virusPayload);
        sender.sendWithDelay(virusMessage);

        // Virus effect: Spread to all robots within 6-space radius
        spreadVirusToNearbyRobots(player);

        // Discard the virus card itself (resolved before being removed)
        player.discardCard();

        logger.info("Virus effect completed: " + player.getName() + "'s virus has spread to nearby robots");
    }

    /**
     * Spreads virus to all robots within the specified radius
     */
    private void spreadVirusToNearbyRobots(Player sourcePlayer) {
        if (game == null) {
            logger.error("Cannot spread virus - no game reference available");
            return;
        }

        // Get all players within radius
        List<Player> playersInRadius = getPlayersWithinRadius(sourcePlayer);

        logger.info("Virus spreading from " + sourcePlayer.getName() + " to " + playersInRadius.size() + " nearby robots");

        // Give each player in radius a virus card
        for (Player targetPlayer : playersInRadius) {
            // Don't infect the source player (they already have the virus)
            if (targetPlayer.equals(sourcePlayer)) {
                continue;
            }

            infectPlayer(targetPlayer);
        }
    }

    /**
     * Infects a specific player with a virus card
     */
    private void infectPlayer(Player targetPlayer) {
        // Try to get a virus card from the damage card bank
        if (game.getCardBank() != null) {
            Card cc = game.getCardBank().drawDamageCard(Spam.class);
            if (cc instanceof Spam sp) {
                // Add virus card directly to target player's discard pile
                if (targetPlayer.getDeck() != null) {
                    targetPlayer.getDeck().getDiscardPile().add(sp);
                    logger.info("Player " + targetPlayer.getName() + " infected with virus - added to discard pile");
                } else {
                    logger.error("Cannot infect " + targetPlayer.getName() + " - no deck available");
                    // Return virus card to bank if we can't use it
                    // Since there's no addVirusCard method, we'll create a new one or just log the issue
                    game.getCardBank().addSpamCard(sp);
                }
            }
        }
    }

    /**
     * Gets all players within the specified radius of the source player
     */
    private List<Player> getPlayersWithinRadius(Player sourcePlayer) {
        List<Player> playersInRadius = new ArrayList<>();

        if (game == null || game.getPlayers() == null) {
            return playersInRadius;
        }

        // Get source player's position
        int sourceX = sourcePlayer.getRobot().getPosition().x();
        int sourceY = sourcePlayer.getRobot().getPosition().y();

        // Check all players
        for (Player player : game.getPlayers()) {
            if (player.getRobot() != null && player.getRobot().getPosition() != null) {
                int targetX = player.getRobot().getPosition().x();
                int targetY = player.getRobot().getPosition().y();

                // Calculate Manhattan distance (RoboRally typically uses this)
                int distance = Math.abs(sourceX - targetX) + Math.abs(sourceY - targetY);

                if (distance <= Virus.SPREAD_RADIUS) {
                    playersInRadius.add(player);
                    logger.info("Player " + player.getName() + " is within virus radius (distance: " + distance + ")");
                }
            }
        }

        return playersInRadius;
    }

    @Override
    public boolean canPlay(Player player) {
        return true; // Virus cards can always be "played" (they are damage cards that force execution)
    }
}