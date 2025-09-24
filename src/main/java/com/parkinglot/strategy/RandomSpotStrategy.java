package com.parkinglot.strategy;

import com.parkinglot.model.*;
import com.parkinglot.service.InventoryManager;
import com.parkinglot.service.SpotRules;

import java.util.*;

public class RandomSpotStrategy implements SpotAssignmentStrategy {
    private final Random random = new Random();

    @Override
    public Optional<ParkingSpot> assign(Vehicle vehicle, Gate gate, InventoryManager inventoryManager) {
        return inventoryManager.getFloor(gate.getFloorNumber()).flatMap(floor -> {
            floor.getLock().writeLock().lock();
            try {
                List<ParkingSpot> candidates = new ArrayList<>();
                for (ParkingSpot s : floor.getSpots()) {
                    if (!s.isOccupied() && SpotRules.isCompatible(vehicle.getType(), s)) {
                        candidates.add(s);
                    }
                }
                if (candidates.isEmpty()) return Optional.empty();
                ParkingSpot chosen = candidates.get(random.nextInt(candidates.size()));
                chosen.setOccupied(true);
                return Optional.of(chosen);
            } finally {
                floor.getLock().writeLock().unlock();
            }
        });
    }

    @Override
    public void release(ParkingSpot spot, InventoryManager inventoryManager) {
        inventoryManager.freeSpot(spot);
    }
}
