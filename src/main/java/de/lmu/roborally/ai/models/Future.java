package de.lmu.roborally.ai.models;

import de.lmu.roborally.game.Robot;
import de.lmu.roborally.game.board.Board;
import de.lmu.roborally.network.message.CardType;

import java.util.List;

public class Future extends GreedyHeuristic {
    /**
     * Selects and ranks cards based on the current position, direction, and target number of cards.
     * This method uses a greedy branching algorithm to find the best card combination up to a given depth.
     *
     * @param availableCards The cards available to choose from.
     * @param board          The game board.
     * @param robot          The robot for which cards are being selected.
     * @param numberOfCards  The number of cards to select.
     * @return A list of selected cards.
     */
    @Override
    public List<CardType> selectAndRankCards(List<CardType> availableCards, Board board, Robot robot, int numberOfCards) {
        return selectAndRankCards(
                availableCards,
                board,
                robot.getPosition(),
                robot.getDirection(),
                availableCards.size(),
                robot.getReachedCheckpoints().values().stream().filter(Boolean::booleanValue).toList().size(),
                availableCards.size()
        ).subList(0, numberOfCards);
    }
}
