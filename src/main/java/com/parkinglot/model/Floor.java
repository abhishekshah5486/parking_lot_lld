package com.parkinglot.model;

import java.util.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class Floor {
    private final int number;
    private final List<Gate> gates;
    private final List<ParkingSpot> spots;
    // For each gateId, a sorted list of all spots by distance to that gate
    private final Map<String, List<ParkingSpot>> gateSortedSpots;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public Floor(int number, List<Gate> gates, List<ParkingSpot> spots, Map<String, List<ParkingSpot>> gateSortedSpots) {
        this.number = number;
        this.gates = new ArrayList<>(Objects.requireNonNullElseGet(gates, ArrayList::new));
        this.spots = new ArrayList<>(Objects.requireNonNullElseGet(spots, ArrayList::new));
        this.gateSortedSpots = new HashMap<>(Objects.requireNonNullElseGet(gateSortedSpots, HashMap::new));
    }

    public int getNumber() { return number; }
    public List<Gate> getGates() { return Collections.unmodifiableList(gates); }
    public List<ParkingSpot> getSpots() { return Collections.unmodifiableList(spots); }

    public Map<String, List<ParkingSpot>> getGateSortedSpots() {
        return gateSortedSpots;
    }

    public ReentrantReadWriteLock getLock() { return lock; }

    public Optional<Gate> getGateById(String id) {
        return gates.stream().filter(g -> g.getId().equals(id)).findFirst();
    }
}
