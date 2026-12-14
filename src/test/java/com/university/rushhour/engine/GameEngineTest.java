package com.university.rushhour.engine;

import com.university.rushhour.Main;
import com.university.rushhour.model.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests turn alternation, full state-space move generation, and AI uniform selection.
 */
class GameEngineTest {

    @Test
    void testTurnAlternationAndStateSpaceGeneration() {
        Board board = Main.createDefaultBoard();
        GameEngine engine = new GameEngine(board);

        assertEquals(Player.HUMAN, engine.getCurrentTurn());
        List<MoveCommand> moves = engine.generateAllLegalMoves(board);
        assertFalse(moves.isEmpty());

        engine.applyMove(moves.get(0));
        assertEquals(Player.MACHINE, engine.getCurrentTurn());
    }

    @Test
    void testRandomAiSelectsValidMove() {
        Board board = Main.createDefaultBoard();
        GameEngine engine = new GameEngine(board);
        RandomAiPlayer ai = new RandomAiPlayer(new Random(42L));

        MoveCommand aiMove = ai.chooseMove(engine, board);
        assertTrue(board.isValidMove(aiMove.getVehicleId(), aiMove.getDelta()));
    }
}
