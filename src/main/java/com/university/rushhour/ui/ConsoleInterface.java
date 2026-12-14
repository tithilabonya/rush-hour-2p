package com.university.rushhour.ui;

import com.university.rushhour.engine.GameEngine;
import com.university.rushhour.engine.RandomAiPlayer;
import com.university.rushhour.model.*;
import com.university.rushhour.persistence.BoardRepository;

import java.util.Optional;
import java.util.Scanner;

/**
 * Command-line interface implementing Phase 3 (EDIT/SETUP) and Phase 4 (PLAYING).
 */
public class ConsoleInterface {
    private final GameEngine engine;
    private final RandomAiPlayer aiPlayer;
    private final BoardRepository repository;
    private final Scanner scanner;

    public ConsoleInterface(GameEngine engine, RandomAiPlayer aiPlayer, BoardRepository repository) {
        this.engine = engine;
        this.aiPlayer = aiPlayer;
        this.repository = repository;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Phase 3: EDIT / SETUP loop.
     * Supports PRINT, ADD, REMOVE, SAVE <name>, LOAD <id>, PLAY, and QUIT.
     */
    public void start() {
        System.out.println("=== PHASE 3: EDIT / SETUP ===");
        renderBoard(engine.getBoard());

        while (true) {
            System.out.println("\nCommands: PRINT | ADD <id> <HERO_HUMAN|HERO_MACHINE|OBSTACLE> <H|V> <len> <coord> | REMOVE <id> | SAVE <name> | LOAD <id> | PLAY | QUIT");
            System.out.print("setup> ");
            String[] tokens = scanner.nextLine().trim().split("\\s+");
            if (tokens.length == 0 || tokens[0].isEmpty()) continue;

            try {
                switch (tokens[0].toUpperCase()) {
                    case "PRINT" -> renderBoard(engine.getBoard());
                    case "ADD" -> {
                        String id = tokens[1];
                        VehicleType type = VehicleType.valueOf(tokens[2].toUpperCase());
                        Orientation ori = tokens[3].equalsIgnoreCase("H") ? Orientation.HORIZONTAL : Orientation.VERTICAL;
                        int len = Integer.parseInt(tokens[4]);
                        Position head = Position.fromAlgebraic(tokens[5]);
                        engine.getBoard().addVehicle(new Vehicle(id, type, ori, len, head));
                        System.out.println("Added vehicle " + id);
                        renderBoard(engine.getBoard());
                    }
                    case "REMOVE" -> {
                        boolean removed = engine.getBoard().removeVehicle(tokens[1]);
                        System.out.println(removed ? "Removed vehicle " + tokens[1] : "Vehicle not found.");
                        renderBoard(engine.getBoard());
                    }
                    case "SAVE" -> {
                        if (tokens.length < 2) {
                            System.out.println("Usage: SAVE <name>");
                        } else {
                            int savedId = repository.saveBoard(tokens[1], engine.getBoard());
                            System.out.println("Saved board '" + tokens[1] + "' to H2 Database with ID: " + savedId);
                        }
                    }
                    case "LOAD" -> {
                        if (tokens.length < 2) {
                            System.out.println("Usage: LOAD <id> (Available: " + repository.listBoards() + ")");
                        } else {
                            int id = Integer.parseInt(tokens[1]);
                            Optional<Board> loaded = repository.loadBoardById(id);
                            if (loaded.isPresent()) {
                                engine.setBoard(loaded.get());
                                System.out.println("Loaded board ID " + id + " from H2 Database.");
                                renderBoard(engine.getBoard());
                            } else {
                                System.out.println("No board found with ID " + id);
                            }
                        }
                    }
                    case "PLAY" -> runGameLoop();
                    case "QUIT", "EXIT" -> { return; }
                    default -> System.out.println("Unknown command.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    /**
     * Phase 4: PLAYING (Game Loop).
     * Human moves first -> check Exit A -> Machine AI moves -> check Exit B -> repeat.
     */
    private void runGameLoop() {
        GameEngine matchEngine = new GameEngine(engine.getBoard().deepCopy());
        System.out.println("\n=== PHASE 4: PLAYING (Game Loop) ===");
        System.out.println("Enter move: <vehicleId> <delta> (e.g., 'A 3' or '1 -2'), or 'ABORT' to return to Setup.");

        while (true) {
            renderBoard(matchEngine.getBoard());
            boolean humanMoved = false;
            while (!humanMoved) {
                System.out.print("HUMAN move> ");
                String line = scanner.nextLine().trim();
                if (line.equalsIgnoreCase("ABORT")) return;

                String[] parts = line.split("\\s+");
                if (parts.length != 2) {
                    System.out.println("Format: <vehicleId> <delta>");
                    continue;
                }
                try {
                    MoveCommand humanCmd = new MoveCommand(parts[0], Integer.parseInt(parts[1]));
                    Optional<Player> winner = matchEngine.applyMove(humanCmd);
                    humanMoved = true;

                    if (winner.isPresent()) {
                        renderBoard(matchEngine.getBoard());
                        System.out.println("[ HUMAN WINS! ] Hero Car A reached Exit A!");
                        return;
                    }
                } catch (Exception e) {
                    System.out.println("Invalid move: " + e.getMessage());
                }
            }

            MoveCommand aiCmd = aiPlayer.chooseMove(matchEngine, matchEngine.getBoard());
            System.out.println("MACHINE AI plays: " + aiCmd);
            Optional<Player> aiWinner = matchEngine.applyMove(aiCmd);
            if (aiWinner.isPresent()) {
                renderBoard(matchEngine.getBoard());
                System.out.println("[ MACHINE WINS! ] Hero Car B reached Exit B!");
                return;
            }
        }
    }

    /**
     * Prints the NxM grid with algebraic columns (a..l) and numbered rows (1..6).
     *
     * @param board board to display
     */
    public void renderBoard(Board board) {
        String[][] grid = board.getOccupancyGrid();
        System.out.print("    ");
        for (int c = 0; c < board.getCols(); c++) {
            System.out.print((char) ('a' + c) + " ");
        }
        System.out.println();

        for (int r = 0; r < board.getRows(); r++) {
            System.out.printf("%2d |", r + 1);
            for (int c = 0; c < board.getCols(); c++) {
                String cell = grid[r][c];
                System.out.print((cell == null ? "." : cell) + " ");
            }
            System.out.println("|");
        }
        board.getExits().forEach((player, exit) ->
                System.out.println("  Exit [" + player + "]: " + exit.position().toAlgebraic() + " (" + exit.side() + ")"));
    }
}
