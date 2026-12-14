package com.university.rushhour.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a 1-dimensional sliding vehicle on the Rush Hour grid.
 * Orientation and length are immutable; position changes along its fixed axis.
 */
public class Vehicle {
    private final String id;
    private final VehicleType type;
    private final Orientation orientation;
    private final int length;
    private Position headPosition;

    /**
     * Constructs a new Vehicle.
     *
     * @param id           unique identifier (e.g., "A", "B", "1")
     * @param type         role of the vehicle (HERO_HUMAN, HERO_MACHINE, or OBSTACLE)
     * @param orientation  fixed sliding axis
     * @param length       number of grid cells occupied (must be >= 1)
     * @param headPosition top-left anchor coordinate of the vehicle
     */
    public Vehicle(String id, VehicleType type, Orientation orientation, int length, Position headPosition) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Vehicle ID cannot be empty.");
        }
        if (length < 1) {
            throw new IllegalArgumentException("Vehicle length must be at least 1.");
        }
        this.id = id;
        this.type = Objects.requireNonNull(type);
        this.orientation = Objects.requireNonNull(orientation);
        this.length = length;
        this.headPosition = Objects.requireNonNull(headPosition);
    }

    /**
     * Creates a deep copy of this vehicle.
     *
     * @return a cloned Vehicle instance
     */
    public Vehicle copy() {
        return new Vehicle(id, type, orientation, length, headPosition);
    }

    /**
     * Returns all grid coordinates currently occupied by this vehicle.
     *
     * @return ordered list of occupied Positions from head to tail
     */
    public List<Position> getOccupiedPositions() {
        List<Position> cells = new ArrayList<>(length);
        for (int i = 0; i < length; i++) {
            if (orientation == Orientation.HORIZONTAL) {
                cells.add(headPosition.offset(0, i));
            } else {
                cells.add(headPosition.offset(i, 0));
            }
        }
        return cells;
    }

    /**
     * Shifts the vehicle along its fixed axis by the specified number of steps.
     *
     * @param delta positive for right/down, negative for left/up
     */
    public void slide(int delta) {
        if (orientation == Orientation.HORIZONTAL) {
            this.headPosition = headPosition.offset(0, delta);
        } else {
            this.headPosition = headPosition.offset(delta, 0);
        }
    }

    public String getId() { return id; }
    public VehicleType getType() { return type; }
    public Orientation getOrientation() { return orientation; }
    public int getLength() { return length; }
    public Position getHeadPosition() { return headPosition; }
}
