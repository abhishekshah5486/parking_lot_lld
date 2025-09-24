package com.parkinglot.strategy;

import com.parkinglot.model.*;
import com.parkinglot.service.InventoryManager;
import com.parkinglot.service.SpotRules;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

public class NearestSpotStrategy implements SpotAssignmentStrategy {

    @Override
    public Optional<ParkingSpot> assign(Vehicle vehicle, Gate gate, InventoryManager inventoryManager) {
        int floorNo = gate.getFloorNumber();
        Optional<Floor> floorOpt = inventoryManager.getFloor(floorNo);
        if (floorOpt.isEmpty()) return Optional.empty();
        Floor floor = floorOpt.get();

        // 1) Find candidate under READ lock from gate-specific sorted list
        AtomicReference<ParkingSpot> candidateRef = new AtomicReference<>();
        floor.getLock().readLock().lock();
        try {
            List<ParkingSpot> sortedForGate = floor.getGateSortedSpots().getOrDefault(gate.getId(), Collections.emptyList());
            for (ParkingSpot s : sortedForGate) {
                if (!s.isOccupied() && SpotRules.isCompatible(vehicle.getType(), s)) {
                    candidateRef.set(s);
                    break;
                }
            }
        } finally {
            floor.getLock().readLock().unlock();
        }

        ParkingSpot candidate = candidateRef.get();
        if (candidate == null) return Optional.empty();

        // 2) Acquire WRITE lock, re-validate and occupy
        floor.getLock().writeLock().lock();
        try {
            if (!candidate.isOccupied() && SpotRules.isCompatible(vehicle.getType(), candidate)) {
                candidate.setOccupied(true);
                return Optional.of(candidate);
            }
        } finally {
            floor.getLock().writeLock().unlock();
        }
        return Optional.empty();
    }

    @Override
    public void release(ParkingSpot spot, InventoryManager inventoryManager) {
        Optional<Floor> floorOpt = inventoryManager.getFloor(spot.getFloorNumber());
        if (floorOpt.isEmpty()) return;
        Floor floor = floorOpt.get();
        floor.getLock().writeLock().lock();
        try {
            spot.setOccupied(false);
        } finally {
            floor.getLock().writeLock().unlock();
        }
    }
}
