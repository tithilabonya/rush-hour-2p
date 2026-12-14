package com.university.rushhour.engine;

import com.university.rushhour.model.Board;
import com.university.rushhour.model.MoveCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Random;

/**
 * Machine opponent that generates all 1-ply reachable board states and picks one uniformly at random.
 */
public class RandomAiPlayer {
    private static final Logger logger = LoggerFactory.getLogger(RandomAiPlayer.class);
    private final Random random;

    /**
     * Constructs a RandomAiPlayer with a default random number generator.
     */
    public RandomAiPlayer() {
        this(new Random());
    }

    /**
     * Constructs a RandomAiPlayer with an explicit Random seed (useful for deterministic unit tests).
     *
     * @param random seeded Random instance
     */
    public RandomAiPlayer(Random random) {
        this.random = random;
    }

    /**
     * Evaluates all legal moves from the current board and selects one with uniform probability.
     *
     * @param engine active game engine
     * @param board  current board state
     * @return chosen MoveCommand
     * @throws IllegalStateException if no legal moves exist
     */
    public MoveCommand chooseMove(GameEngine engine, Board board) {
        List<MoveCommand> possibleMoves = engine.generateAllLegalMoves(board);
        if (possibleMoves.isEmpty()) {
            throw new IllegalStateException("No legal moves available for Machine opponent.");
        }
        int index = random.nextInt(possibleMoves.size());
        MoveCommand selected = possibleMoves.get(index);
        logger.debug("AI evaluated {} possible states and uniformly selected: {}", possibleMoves.size(), selected);
        return selected;
    }
}
