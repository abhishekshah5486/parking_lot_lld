package com.parkinglot.service;

import com.parkinglot.model.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InventoryManager {
    private final Map<Integer, Floor> floors = new ConcurrentHashMap<>();

    public void addFloor(Floor floor) {
        floors.put(floor.getNumber(), floor);
    }

    public Collection<Floor> listFloors() {
        return Collections.unmodifiableCollection(floors.values());
    }

    public Optional<Floor> getFloor(int number) {
        return Optional.ofNullable(floors.get(number));
    }

    public boolean hasCapacityFor(VehicleType type) {
        return floors.values().stream().anyMatch(f -> floorHasCapacityFor(f, type));
    }

    public boolean hasCapacityForOnFloor(VehicleType type, int floorNumber) {
        Floor f = floors.get(floorNumber);
        if (f == null) return false;
        return floorHasCapacityFor(f, type);
    }

    public Optional<Floor> findFloorWithCapacity(VehicleType type) {
        return floors.values().stream().filter(f -> floorHasCapacityFor(f, type)).findFirst();
    }

    private boolean floorHasCapacityFor(Floor floor, VehicleType type) {
        floor.getLock().readLock().lock();
        try {
            return floor.getSpots().stream()
                    .anyMatch(s -> !s.isOccupied() && SpotRules.isCompatible(type, s));
        } finally {
            floor.getLock().readLock().unlock();
        }
    }

    public void occupySpot(ParkingSpot spot) {
        getFloor(spot.getFloorNumber()).ifPresent(f -> {
            f.getLock().writeLock().lock();
            try {
                spot.setOccupied(true);
            } finally {
                f.getLock().writeLock().unlock();
            }
        });
    }

    public void freeSpot(ParkingSpot spot) {
        getFloor(spot.getFloorNumber()).ifPresent(f -> {
            f.getLock().writeLock().lock();
            try {
                spot.setOccupied(false);
            } finally {
                f.getLock().writeLock().unlock();
            }
        });
    }

    public Map<String, List<ParkingSpot>> getGateIndexForFloor(int floorNumber) {
        return getFloor(floorNumber)
                .map(Floor::getGateSortedSpots)
                .orElseGet(Collections::emptyMap);
    }
}