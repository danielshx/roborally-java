package de.lmu.roborally.ai.models;

import de.lmu.roborally.common.types.Direction;
import de.lmu.roborally.common.types.Position;
import de.lmu.roborally.game.Robot;
import de.lmu.roborally.game.board.Board;
import de.lmu.roborally.network.message.CardType;
import lombok.extern.log4j.Log4j2;

import java.util.ArrayList;
import java.util.List;

/**
 * GreedyHeuristic is a strategy for selecting and ranking cards based on the current game state.
 * By default, it uses a greedy branching algorithm to find the best card combination up to a given depth. (3)
 */
@Log4j2
public class GreedyHeuristic extends NonGreedyHeuristic implements IHeuristic {


    /**
     * Selects and ranks cards based on the current position, direction, and target number of cards.
     * This method uses a greedy branching algorithm to find the best card combination up to a given depth.
     *
     * @param availableCards     The cards available to choose from.
     * @param board              The game board.
     * @param position           The current position of the robot.
     * @param direction          The current direction of the robot.
     * @param targetNumber       The number of cards to select.
     * @param reachedCheckpoints The number of checkpoints already reached.
     * @param depth              The search depth for the best card combination.
     *
     * @return A list of selected cards.
     */
    public List<CardType> selectAndRankCards(List<CardType> availableCards, Board board, Position position, Direction direction, int targetNumber, int reachedCheckpoints, int depth) {
        // This method finds the best combination of cards to play up to a given depth.
        // After the depth is reached, it will use the branch to find another set of best cards till the depth is reached again or the target number is reached.

        if (availableCards.isEmpty()) {
            return new ArrayList<>();
        }

        var cards = new ArrayList<>(availableCards);
        var selected = new ArrayList<CardType>();

        var virtualPosition = position;
        var virtualDirection = direction;
        var virtualCheckpoints = reachedCheckpoints;

        while (!cards.isEmpty() && selected.size() < targetNumber) {
            CardType previousSelectedCard = null;
            if (!selected.isEmpty()) {
                previousSelectedCard = selected.getLast();
            }

            var permutationResult = selectAndRankCards(cards, board, virtualPosition, virtualDirection, Math.min(targetNumber - selected.size(), depth), virtualCheckpoints, previousSelectedCard);

            var internalSelection = permutationResult.cards();
            virtualPosition = permutationResult.virtualPosition();
            virtualDirection = permutationResult.virtualDirection();

            if (virtualCheckpoints != permutationResult.virtualReachedCheckpoint()) {
                log.debug("Virtual checkpoints changed from {} to {}", virtualCheckpoints, permutationResult.virtualReachedCheckpoint());
            }

            virtualCheckpoints = permutationResult.virtualReachedCheckpoint();

            // remove the selected cards from the available cards
            cards.removeAll(internalSelection);
            selected.addAll(internalSelection);
        }

        return selected;
    }

    @Override
    public List<CardType> selectAndRankCards(List<CardType> availableCards, Board board, Robot robot, int numberOfCards) {
        return selectAndRankCards(
                availableCards,
                board,
                robot.getPosition(),
                robot.getDirection(),
                numberOfCards,
                robot.getReachedCheckpoints().values().stream().filter(Boolean::booleanValue).toList().size(),
                4
        );
    }
}
