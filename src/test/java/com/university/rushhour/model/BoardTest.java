package com.university.rushhour.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Exhaustive unit tests covering sliding validation, collisions, boundaries,
 * long slides, exit conditions, and builder invariants.
 */
class BoardTest {
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board.Builder(6, 12)
                .withExit(new Exit(Player.HUMAN, Position.fromAlgebraic("l3"), "RIGHT"))
                .withExit(new Exit(Player.MACHINE, Position.fromAlgebraic("a4"), "LEFT"))
                .withVehicle(new Vehicle("A", VehicleType.HERO_HUMAN, Orientation.HORIZONTAL, 2, Position.fromAlgebraic("b3")))
                .withVehicle(new Vehicle("B", VehicleType.HERO_MACHINE, Orientation.HORIZONTAL, 2, Position.fromAlgebraic("j4")))
                .withVehicle(new Vehicle("1", VehicleType.OBSTACLE, Orientation.VERTICAL, 3, Position.fromAlgebraic("e2")))
                .build();
    }

    @Test
    void testAlgebraicCoordinateConversion() {
        Position p = Position.fromAlgebraic("c4");
        assertEquals(3, p.row());
        assertEquals(2, p.col());
        assertEquals("c4", p.toAlgebraic());
    }

    @Test
    void testValidShortAndLongSlide() {
        assertTrue(board.isValidMove("A", 1));
        assertFalse(board.isValidMove("A", 2));
        assertFalse(board.isValidMove("A", 5));
    }

    @Test
    void testGridBoundaryPrevention() {
        assertTrue(board.isValidMove("A", -1));
        assertFalse(board.isValidMove("A", -2));
    }

    @Test
    void testWinningExitSlideForHuman() {
        board.removeVehicle("1");
        assertTrue(board.isValidMove("A", 10));
        new MoveCommand("A", 10).execute(board);
        assertEquals(Optional.of(Player.HUMAN), board.getWinner());
    }

    @Test
    void testWinningExitSlideForMachine() {
        board.removeVehicle("1");
        assertTrue(board.isValidMove("B", -10));
        new MoveCommand("B", -10).execute(board);
        assertEquals(Optional.of(Player.MACHINE), board.getWinner());
    }

    @Test
    void testObstacleCannotExitThroughHeroExit() {
        Board custom = new Board.Builder(6, 6)
                .withExit(new Exit(Player.HUMAN, Position.fromAlgebraic("f3"), "RIGHT"))
                .withExit(new Exit(Player.MACHINE, Position.fromAlgebraic("a4"), "LEFT"))
                .withVehicle(new Vehicle("A", VehicleType.HERO_HUMAN, Orientation.HORIZONTAL, 2, Position.fromAlgebraic("a1")))
                .withVehicle(new Vehicle("B", VehicleType.HERO_MACHINE, Orientation.HORIZONTAL, 2, Position.fromAlgebraic("d4")))
                .withVehicle(new Vehicle("X", VehicleType.OBSTACLE, Orientation.HORIZONTAL, 2, Position.fromAlgebraic("d3")))
                .build();

        assertFalse(custom.isValidMove("X", 2));
    }

    @Test
    void testBuilderRejectsOverlappingVehicles() {
        assertThrows(IllegalArgumentException.class, () ->
                new Board.Builder(6, 6)
                        .withExit(new Exit(Player.HUMAN, Position.fromAlgebraic("f3"), "RIGHT"))
                        .withExit(new Exit(Player.MACHINE, Position.fromAlgebraic("a4"), "LEFT"))
                        .withVehicle(new Vehicle("A", VehicleType.HERO_HUMAN, Orientation.HORIZONTAL, 2, Position.fromAlgebraic("b3")))
                        .withVehicle(new Vehicle("B", VehicleType.HERO_MACHINE, Orientation.HORIZONTAL, 2, Position.fromAlgebraic("c3")))
                        .build()
        );
    }
}
