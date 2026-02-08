package de.lmu.roborally.ai.models;

import de.lmu.roborally.common.types.Direction;
import de.lmu.roborally.common.types.Position;
import de.lmu.roborally.game.Robot;
import de.lmu.roborally.game.board.Board;
import de.lmu.roborally.network.message.CardType;

import java.util.List;

/**
 * Interface for heuristic strategies used in the AI to make decisions about the game.
 * It provides methods to select spawn points, reboot directions, and rank cards based on the current game state.
 */
public interface IHeuristic {
    /**
     * Selects the best available spawn point for a robot based on the current board state.
     *
     * @param board              The current game board.
     * @param availablePositions A list of available positions where the robot can spawn.
     *
     * @return The best available spawn position.
     */
    Position selectBestAvailableSpawnPoint(Board board, List<Position> availablePositions);

    /**
     * Selects the best direction for rebooting a robot based on the current board state.
     *
     * @param board The current game board.
     * @param robot The robot that is being rebooted.
     *
     * @return The direction in which the robot should reboot.
     */
    Direction selectRebootDirection(Board board, Robot robot);

    /**
     * Selects and ranks cards based on the current game state.
     *
     * @param availableCards The list of available cards to choose from.
     * @param board          The current game board.
     * @param robot          The robot for which the cards are being selected.
     * @param numberOfCards  The number of cards to select and rank.
     *
     * @return A list of selected and ranked cards.
     */
    List<CardType> selectAndRankCards(List<CardType> availableCards, Board board, Robot robot, int numberOfCards);
}
