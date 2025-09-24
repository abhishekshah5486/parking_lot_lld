package com.parkinglot.strategy;

import com.parkinglot.model.Gate;
import com.parkinglot.model.ParkingSpot;
import com.parkinglot.model.Vehicle;
import com.parkinglot.service.InventoryManager;

import java.util.Optional;

public interface SpotAssignmentStrategy {
    Optional<ParkingSpot> assign(Vehicle vehicle, Gate gate, InventoryManager inventoryManager);
    void release(ParkingSpot spot, InventoryManager inventoryManager);
}
