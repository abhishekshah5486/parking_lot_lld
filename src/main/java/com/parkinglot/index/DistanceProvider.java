package com.parkinglot.index;

import com.parkinglot.model.Gate;
import com.parkinglot.model.ParkingSpot;

@FunctionalInterface
public interface DistanceProvider {
    double distance(Gate gate, ParkingSpot spot);
}
