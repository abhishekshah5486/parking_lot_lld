package com.parkinglot.model;

import java.util.Objects;

public class ParkingSpot {
    private final String id;
    private final SpotType spotType;
    private final boolean hasCharger;
    private final int floorNumber;
    private volatile boolean occupied;

    public ParkingSpot(String id, SpotType spotType, boolean hasCharger, int floorNumber) {
        this.id = id;
        this.spotType = spotType;
        this.hasCharger = hasCharger;
        this.floorNumber = floorNumber;
        this.occupied = false;
    }

    public String getId() { return id; }
    public SpotType getSpotType() { return spotType; }
    public boolean hasCharger() { return hasCharger; }
    public int getFloorNumber() { return floorNumber; }
    public boolean isOccupied() { return occupied; }

    public void setOccupied(boolean occupied) { this.occupied = occupied; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ParkingSpot that = (ParkingSpot) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "ParkingSpot{" +
                "id='" + id + '\'' +
                ", spotType=" + spotType +
                ", hasCharger=" + hasCharger +
                ", floorNumber=" + floorNumber +
                ", occupied=" + occupied +
                '}';
    }
}
