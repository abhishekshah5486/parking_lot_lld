package com.parkinglot.index;

import com.parkinglot.model.Floor;
import com.parkinglot.model.Gate;
import com.parkinglot.model.ParkingSpot;

import java.util.*;

public final class GateIndexBuilder {
    private GateIndexBuilder() {}

    public static void build(Floor floor, DistanceProvider distanceProvider) {
        Objects.requireNonNull(floor, "floor");
        Objects.requireNonNull(distanceProvider, "distanceProvider");

        floor.getLock().writeLock().lock();
        try {
            Map<String, List<ParkingSpot>> map = floor.getGateSortedSpots();
            map.clear();
            List<ParkingSpot> allSpots = new ArrayList<>(floor.getSpots());
            for (Gate gate : floor.getGates()) {
                List<ParkingSpot> sorted = new ArrayList<>(allSpots);
                sorted.sort(Comparator.comparingDouble(s -> distanceProvider.distance(gate, s)));
                map.put(gate.getId(), sorted);
            }
        } finally {
            floor.getLock().writeLock().unlock();
        }
    }
}
