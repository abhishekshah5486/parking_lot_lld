package com.parkinglot.strategy;

import com.parkinglot.model.*;
import com.parkinglot.service.InventoryManager;
import com.parkinglot.service.SpotRules;

import java.util.Optional;

public class FirstAvailableStrategy implements SpotAssignmentStrategy {
    @Override
    public Optional<ParkingSpot> assign(Vehicle vehicle, Gate gate, InventoryManager inventoryManager) {
        return inventoryManager.getFloor(gate.getFloorNumber()).flatMap(floor -> {
            floor.getLock().writeLock().lock();
            try {
                for (ParkingSpot s : floor.getSpots()) {
                    if (!s.isOccupied() && SpotRules.isCompatible(vehicle.getType(), s)) {
                        s.setOccupied(true);
                        return Optional.of(s);
                    }
                }
                return Optional.empty();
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
