package com.parkinglot.model;

public class Gate {
    private final String id;
    private final GateType type;
    private final int floorNumber;

    public Gate(String id, GateType type, int floorNumber) {
        this.id = id;
        this.type = type;
        this.floorNumber = floorNumber;
    }

    public String getId() {
        return id;
    }

    public GateType getType() {
        return type;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    @Override
    public String toString() {
        return "Gate{" +
                "id='" + id + '\'' +
                ", type=" + type +
                ", floorNumber=" + floorNumber +
                '}';
    }
}
