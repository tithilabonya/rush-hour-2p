package com.university.rushhour.model;

/**
 * Immutable 0-indexed coordinate on the NxM board.
 *
 * @param row 0-indexed row (0 to N-1)
 * @param col 0-indexed column (0 to M-1)
 */
public record Position(int row, int col) {

    /**
     * Translates the position by the given row and column offsets.
     *
     * @param dRow row delta
     * @param dCol column delta
     * @return a new translated Position
     */
    public Position offset(int dRow, int dCol) {
        return new Position(row + dRow, col + dCol);
    }

    /**
     * Formats the 0-indexed coordinate into human-readable chess-style notation (e.g., "a1").
     *
     * @return formatted coordinate string
     */
    public String toAlgebraic() {
        char colChar = (char) ('a' + col);
        return colChar + String.valueOf(row + 1);
    }

    /**
     * Parses algebraic notation (e.g., "c4") into a 0-indexed Position.
     *
     * @param coord algebraic coordinate string
     * @return parsed Position
     * @throws IllegalArgumentException if the format is invalid
     */
    public static Position fromAlgebraic(String coord) {
        if (coord == null || coord.length() < 2) {
            throw new IllegalArgumentException("Invalid coordinate: " + coord);
        }
        String trimmed = coord.trim().toLowerCase();
        int col = trimmed.charAt(0) - 'a';
        int row = Integer.parseInt(trimmed.substring(1)) - 1;
        if (col < 0 || row < 0) {
            throw new IllegalArgumentException("Coordinate out of positive bounds: " + coord);
        }
        return new Position(row, col);
    }
}
