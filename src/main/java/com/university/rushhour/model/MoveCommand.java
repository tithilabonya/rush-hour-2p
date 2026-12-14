package com.university.rushhour.model;

/**
 * Command Pattern implementation representing an atomic, reversible vehicle slide on a Board.
 */
public class MoveCommand {
    private final String vehicleId;
    private final int delta;

    public MoveCommand(String vehicleId, int delta) {
        this.vehicleId = vehicleId;
        this.delta = delta;
    }

    /**
     * Validates and applies the slide to the given board.
     *
     * @param board target game board
     * @throws IllegalStateException if the move is illegal on the current board state
     */
    public void execute(Board board) {
        if (!board.isValidMove(vehicleId, delta)) {
            throw new IllegalStateException("Illegal move: vehicle " + vehicleId + " by " + delta);
        }
        board.getVehicle(vehicleId).slide(delta);
    }

    /**
     * Reverts a previously executed move.
     *
     * @param board target game board
     */
    public void undo(Board board) {
        board.getVehicle(vehicleId).slide(-delta);
    }

    public String getVehicleId() { return vehicleId; }
    public int getDelta() { return delta; }

    @Override
    public String toString() {
        return vehicleId + (delta > 0 ? "+" + delta : String.valueOf(delta));
    }
}
