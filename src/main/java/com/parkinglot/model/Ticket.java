package com.parkinglot.model;

public class Ticket {
    private final String id;
    private final String vehicleNumber;
    private final VehicleType vehicleType;
    private final ParkingSpot spot;
    private final long entryTimeMillis;
    private final int floorNumber;
    private final String entryGateId;

    public Ticket(String id, String vehicleNumber, VehicleType vehicleType, ParkingSpot spot, long entryTimeMillis, int floorNumber, String entryGateId) {
        this.id = id;
        this.vehicleNumber = vehicleNumber;
        this.vehicleType = vehicleType;
        this.spot = spot;
        this.entryTimeMillis = entryTimeMillis;
        this.floorNumber = floorNumber;
        this.entryGateId = entryGateId;
    }

    public String getId() { return id; }
    public String getVehicleNumber() { return vehicleNumber; }
    public VehicleType getVehicleType() { return vehicleType; }
    public ParkingSpot getSpot() { return spot; }
    public long getEntryTimeMillis() { return entryTimeMillis; }
    public int getFloorNumber() { return floorNumber; }
    public String getEntryGateId() { return entryGateId; }
}
