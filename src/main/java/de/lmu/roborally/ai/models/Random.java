package de.lmu.roborally.ai.models;

import de.lmu.roborally.common.types.Direction;
import de.lmu.roborally.common.types.Position;
import de.lmu.roborally.game.Robot;
import de.lmu.roborally.game.board.Board;
import de.lmu.roborally.network.message.CardType;

import java.util.List;

/**
 * Random heuristic implementation for the AI that selects actions randomly.
 */
public class Random implements IHeuristic {
    private final java.util.Random random = new java.util.Random();

    /**
     * Selects a random available spawn point from the list of available positions.
     *
     * @param board              The current game board.
     * @param availablePositions A list of available positions where the robot can spawn.
     *
     * @return A randomly selected position from the available positions.
     */
    @Override
    public Position selectBestAvailableSpawnPoint(Board board, List<Position> availablePositions) {
        return availablePositions.get(random.nextInt(availablePositions.size()));
    }

    /**
     * Selects a random direction for rebooting the robot.
     *
     * @param board The current game board.
     * @param robot The robot that is being rebooted.
     *
     * @return A randomly selected direction for the robot to reboot.
     */
    @Override
    public Direction selectRebootDirection(Board board, Robot robot) {
        Direction[] directions = Direction.values();
        return directions[random.nextInt(directions.length)];
    }

    /**
     * Selects and ranks cards randomly from the available cards.
     *
     * @param availableCards The list of available cards to choose from.
     * @param board          The current game board.
     * @param robot          The robot for which the cards are being selected.
     * @param numberOfCards  The number of cards to select and rank.
     *
     * @return A list of randomly selected cards, limited to the specified number.
     */
    @Override
    public List<CardType> selectAndRankCards(List<CardType> availableCards, Board board, Robot robot, int numberOfCards) {
        return availableCards.stream()
                .sorted((a, b) -> random.nextInt(3) - 1) // Randomly shuffle the cards
                .limit(numberOfCards) // Limit to the target number of cards
                .toList();
    }
}
