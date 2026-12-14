package com.university.rushhour.model;

import java.util.*;

/**
 * Represents the NxM Rush Hour game board, holding vehicles, exits, and spatial validation rules.
 */
public class Board {
    private final int rows;
    private final int cols;
    private final Map<String, Vehicle> vehicles;
    private final Map<Player, Exit> exits;

    private Board(int rows, int cols, Map<String, Vehicle> vehicles, Map<Player, Exit> exits) {
        this.rows = rows;
        this.cols = cols;
        this.vehicles = vehicles;
        this.exits = exits;
    }

    /**
     * Creates a deep copy of the board so AI state exploration does not mutate live game state.
     *
     * @return an independent deep copy of this Board
     */
    public Board deepCopy() {
        Map<String, Vehicle> copiedVehicles = new LinkedHashMap<>();
        for (Map.Entry<String, Vehicle> entry : vehicles.entrySet()) {
            copiedVehicles.put(entry.getKey(), entry.getValue().copy());
        }
        return new Board(rows, cols, copiedVehicles, new EnumMap<>(exits));
    }

    /**
     * Checks whether a given coordinate lies strictly inside the NxM grid boundaries.
     *
     * @param pos coordinate to test
     * @return true if 0 <= row < rows and 0 <= col < cols
     */
    public boolean isWithinBounds(Position pos) {
        return pos.row() >= 0 && pos.row() < rows && pos.col() >= 0 && pos.col() < cols;
    }

    /**
     * Builds a 2D occupancy grid mapping each occupied cell to its vehicle ID.
     *
     * @return 2D array of vehicle IDs (null where empty)
     */
    public String[][] getOccupancyGrid() {
        String[][] grid = new String[rows][cols];
        for (Vehicle v : vehicles.values()) {
            for (Position p : v.getOccupiedPositions()) {
                if (isWithinBounds(p)) {
                    grid[p.row()][p.col()] = v.getId();
                }
            }
        }
        return grid;
    }

    /**
     * Validates whether a vehicle can legally slide by {@code delta} cells without colliding
     * or leaving grid boundaries (except when sliding through its own designated exit).
     *
     * @param vehicleId ID of the vehicle to move
     * @param delta     number of steps (negative = left/up, positive = right/down)
     * @return true if the entire path of the slide is clear and valid
     */
    public boolean isValidMove(String vehicleId, int delta) {
        if (delta == 0 || !vehicles.containsKey(vehicleId)) {
            return false;
        }
        Vehicle vehicle = vehicles.get(vehicleId);
        String[][] grid = getOccupancyGrid();
        int step = Integer.signum(delta);
        int distance = Math.abs(delta);

        Vehicle probe = vehicle.copy();
        for (int i = 0; i < distance; i++) {
            probe.slide(step);
            for (Position p : probe.getOccupiedPositions()) {
                if (!isWithinBounds(p)) {
                    return isLegalExitStep(vehicle, p, i == distance - 1);
                }
                String occupant = grid[p.row()][p.col()];
                if (occupant != null && !occupant.equals(vehicleId)) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isLegalExitStep(Vehicle vehicle, Position outPos, boolean isFinalStep) {
        if (!isFinalStep) {
            return false;
        }
        Player owner = switch (vehicle.getType()) {
            case HERO_HUMAN -> Player.HUMAN;
            case HERO_MACHINE -> Player.MACHINE;
            default -> null;
        };
        if (owner == null || !exits.containsKey(owner)) {
            return false;
        }
        Exit exit = exits.get(owner);
        Position ep = exit.position();

        return switch (exit.side().toUpperCase()) {
            case "RIGHT" -> outPos.row() == ep.row() && outPos.col() == cols && ep.col() == cols - 1;
            case "LEFT" -> outPos.row() == ep.row() && outPos.col() == -1 && ep.col() == 0;
            case "BOTTOM" -> outPos.col() == ep.col() && outPos.row() == rows && ep.row() == rows - 1;
            case "TOP" -> outPos.col() == ep.col() && outPos.row() == -1 && ep.row() == 0;
            default -> false;
        };
    }

    /**
     * Checks if either player has reached a terminal winning state.
     *
     * @return Optional containing the winning Player, or empty if the game is ongoing
     */
    public Optional<Player> getWinner() {
        for (Vehicle v : vehicles.values()) {
            if (v.getType() == VehicleType.HERO_HUMAN || v.getType() == VehicleType.HERO_MACHINE) {
                for (Position p : v.getOccupiedPositions()) {
                    if (!isWithinBounds(p)) {
                        return Optional.of(v.getType() == VehicleType.HERO_HUMAN ? Player.HUMAN : Player.MACHINE);
                    }
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Adds or replaces a vehicle in the board editor after validating bounds and overlaps.
     *
     * @param vehicle vehicle to add
     * @throws IllegalArgumentException if the vehicle overlaps an existing vehicle or goes out of bounds
     */
    public void addVehicle(Vehicle vehicle) {
        String[][] grid = getOccupancyGrid();
        for (Position p : vehicle.getOccupiedPositions()) {
            if (!isWithinBounds(p)) {
                throw new IllegalArgumentException("Vehicle " + vehicle.getId() + " exceeds board bounds at " + p.toAlgebraic());
            }
            if (grid[p.row()][p.col()] != null && !grid[p.row()][p.col()].equals(vehicle.getId())) {
                throw new IllegalArgumentException("Vehicle " + vehicle.getId() + " overlaps with " + grid[p.row()][p.col()]);
            }
        }
        vehicles.put(vehicle.getId(), vehicle);
    }

    /**
     * Removes a vehicle by ID (used in the board editor).
     *
     * @param vehicleId ID of the vehicle to remove
     * @return true if removed, false if not found
     */
    public boolean removeVehicle(String vehicleId) {
        return vehicles.remove(vehicleId) != null;
    }

    /**
     * Updates an exit location in the board editor.
     *
     * @param exit the new Exit definition
     */
    public void setExit(Exit exit) {
        exits.put(exit.owner(), exit);
    }

    public int getRows() { return rows; }
    public int getCols() { return cols; }
    public Collection<Vehicle> getVehicles() { return Collections.unmodifiableCollection(vehicles.values()); }
    public Vehicle getVehicle(String id) { return vehicles.get(id); }
    public Map<Player, Exit> getExits() { return Collections.unmodifiableMap(exits); }

    /**
     * Builder Pattern for constructing valid, non-overlapping Rush Hour boards.
     */
    public static class Builder {
        private final int rows;
        private final int cols;
        private final Map<String, Vehicle> vehicles = new LinkedHashMap<>();
        private final Map<Player, Exit> exits = new EnumMap<>(Player.class);

        public Builder(int rows, int cols) {
            if (rows < 2 || cols < 2) {
                throw new IllegalArgumentException("Board dimensions must be at least 2x2.");
            }
            this.rows = rows;
            this.cols = cols;
        }

        public Builder withVehicle(Vehicle vehicle) {
            Board temp = new Board(rows, cols, vehicles, exits);
            temp.addVehicle(vehicle);
            return this;
        }

        public Builder withExit(Exit exit) {
            exits.put(exit.owner(), exit);
            return this;
        }

        public Board build() {
            boolean hasHumanHero = vehicles.values().stream().anyMatch(v -> v.getType() == VehicleType.HERO_HUMAN);
            boolean hasMachineHero = vehicles.values().stream().anyMatch(v -> v.getType() == VehicleType.HERO_MACHINE);
            if (!hasHumanHero || !hasMachineHero) {
                throw new IllegalStateException("Board must contain both HERO_HUMAN and HERO_MACHINE vehicles.");
            }
            if (!exits.containsKey(Player.HUMAN) || !exits.containsKey(Player.MACHINE)) {
                throw new IllegalStateException("Board must define exits for both HUMAN and MACHINE.");
            }
            return new Board(rows, cols, vehicles, exits);
        }
    }
}
