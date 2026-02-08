package de.lmu.roborally.network.message;

/**
 * Wraps an active card with metadata abouts its recipient's client ID.
 * <p>
 * Used at the start of each register of the activation phase of the game to notice clients of their active card.
 * */
public record ActiveCard(int clientID, CardType card) {
}
