package de.lmu.roborally.ai.models;

import de.lmu.roborally.game.Robot;
import de.lmu.roborally.game.board.Board;
import de.lmu.roborally.network.message.CardType;

import java.util.List;

public class GreedyFuture extends GreedyHeuristic {
    @Override
    public List<CardType> selectAndRankCards(List<CardType> availableCards, Board board, Robot robot, int numberOfCards) {
        return selectAndRankCards(
                availableCards,
                board,
                robot.getPosition(),
                robot.getDirection(),
                availableCards.size(),
                robot.getReachedCheckpoints().values().stream().filter(Boolean::booleanValue).toList().size(),
                numberOfCards
        ).subList(0, numberOfCards);
    }
}
