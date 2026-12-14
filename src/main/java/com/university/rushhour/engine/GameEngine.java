package com.university.rushhour.engine;

import com.university.rushhour.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Core rules engine managing turn progression, move generation, and win detection.
 */
public class GameEngine {
    private static final Logger logger = LoggerFactory.getLogger(GameEngine.class);

    private Board board;
    private Player currentTurn;

    /**
     * Initializes a new game session with the Human player moving first.
     *
     * @param board initial board configuration
     */
    public GameEngine(Board board) {
        this.board = board;
        this.currentTurn = Player.HUMAN;
        logger.info("Initialized new 2-Player Rush Hour game ({}x{}). Human moves first.", board.getRows(), board.getCols());
    }

    /**
     * Generates the complete state-space of all legal single-turn moves reachable from the given board.
     *
     * @param state board state to evaluate
     * @return list of all valid MoveCommands
     */
    public List<MoveCommand> generateAllLegalMoves(Board state) {
        List<MoveCommand> legalMoves = new ArrayList<>();
        int maxSpan = Math.max(state.getRows(), state.getCols());

        for (Vehicle v : state.getVehicles()) {
            // Explore negative direction (left / up)
            for (int d = -1; d >= -maxSpan; d--) {
                if (state.isValidMove(v.getId(), d)) {
                    legalMoves.add(new MoveCommand(v.getId(), d));
                } else {
                    break;
                }
            }
            // Explore positive direction (right / down)
            for (int d = 1; d <= maxSpan; d++) {
                if (state.isValidMove(v.getId(), d)) {
                    legalMoves.add(new MoveCommand(v.getId(), d));
                } else {
                    break;
                }
            }
        }
        return legalMoves;
    }

    /**
     * Executes a move for the active player and switches turns if the game has not ended.
     *
     * @param command move to execute
     * @return Optional containing the winner if this move reached a terminal state
     */
    public Optional<Player> applyMove(MoveCommand command) {
        logger.info("Player {} executes move: {}", currentTurn, command);
        command.execute(board);

        Optional<Player> winner = board.getWinner();
        if (winner.isPresent()) {
            logger.info("Game over! Winner: {}", winner.get());
            return winner;
        }

        currentTurn = (currentTurn == Player.HUMAN) ? Player.MACHINE : Player.HUMAN;
        return Optional.empty();
    }

    public Board getBoard() { return board; }
    public void setBoard(Board board) { this.board = board; this.currentTurn = Player.HUMAN; }
    public Player getCurrentTurn() { return currentTurn; }
}
