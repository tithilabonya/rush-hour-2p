package com.university.rushhour.model;

/**
 * Defines a designated exit coordinate on the outer margin of the grid for a player's Hero Car.
 *
 * @param owner    the player whose Hero Car must reach this exit
 * @param position the boundary cell on the grid adjacent to the exit
 * @param side     the edge direction ("LEFT", "RIGHT", "TOP", "BOTTOM")
 */
public record Exit(Player owner, Position position, String side) {
}
