package com.university.rushhour;

import com.university.rushhour.engine.GameEngine;
import com.university.rushhour.engine.RandomAiPlayer;
import com.university.rushhour.io.BoardParserFactory;
import com.university.rushhour.model.*;
import com.university.rushhour.persistence.H2BoardRepository;
import com.university.rushhour.ui.ConsoleInterface;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.InputStream;

/**
 * Main entry point matching the 4-stage architecture:
 * 1. Init H2 In-Memory Database (createDbScript.txt)
 * 2. Load Initial Board (.txt/.xml/.json or default 6x12 board)
 * 3. Phase: Edit / Setup
 * 4. Phase: Playing
 */
public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        try {
            // 1. Init H2 In-Memory Database (runs createDbScript.txt)
            H2BoardRepository repository = new H2BoardRepository("jdbc:h2:mem:rushhour;DB_CLOSE_DELAY=-1");

            // 2. Load Initial Board (.txt/.xml/.json OR hardcoded 6x12 default board)
            Board initialBoard = loadInitialBoard(args);

            // Seed default board into H2 as ID 1
            repository.saveBoard("default_6x12", initialBoard);

            // 3 & 4. Enter Edit / Setup -> Playing loop
            GameEngine engine = new GameEngine(initialBoard);
            RandomAiPlayer aiPlayer = new RandomAiPlayer();
            ConsoleInterface cli = new ConsoleInterface(engine, aiPlayer, repository);
            cli.start();
        } catch (Exception e) {
            logger.error("Application terminated due to error", e);
        }
    }

    private static Board loadInitialBoard(String[] args) {
        if (args.length > 0) {
            try (InputStream is = new FileInputStream(args[0])) {
                logger.info("Loading external board file: {}", args[0]);
                return BoardParserFactory.getParser(args[0]).parse(is);
            } catch (Exception e) {
                logger.warn("Could not load '{}', falling back to default 6x12 board: {}", args[0], e.getMessage());
            }
        }
        return createDefaultBoard();
    }

    public static Board createDefaultBoard() {
        return new Board.Builder(6, 12)
                .withExit(new Exit(Player.HUMAN, Position.fromAlgebraic("l3"), "RIGHT"))
                .withExit(new Exit(Player.MACHINE, Position.fromAlgebraic("a4"), "LEFT"))
                .withVehicle(new Vehicle("A", VehicleType.HERO_HUMAN, Orientation.HORIZONTAL, 2, Position.fromAlgebraic("b3")))
                .withVehicle(new Vehicle("B", VehicleType.HERO_MACHINE, Orientation.HORIZONTAL, 2, Position.fromAlgebraic("j4")))
                .withVehicle(new Vehicle("1", VehicleType.OBSTACLE, Orientation.VERTICAL, 3, Position.fromAlgebraic("e2")))
                .withVehicle(new Vehicle("2", VehicleType.OBSTACLE, Orientation.VERTICAL, 3, Position.fromAlgebraic("h2")))
                .withVehicle(new Vehicle("3", VehicleType.OBSTACLE, Orientation.HORIZONTAL, 2, Position.fromAlgebraic("f5")))
                .build();
    }
}
