package com.parkinglot.service;

import com.parkinglot.model.ParkingSpot;
import com.parkinglot.model.SpotType;
import com.parkinglot.model.VehicleType;

public final class SpotRules {
    private SpotRules() {}

    public static boolean isCompatible(VehicleType vehicleType, ParkingSpot spot) {
        SpotType st = spot.getSpotType();
        return switch (vehicleType) {
            case TWO_WHEELER -> st == SpotType.TWO_WHEELER || st == SpotType.COMPACT || st == SpotType.EV;
            case EV_TWO_WHEELER -> (st == SpotType.TWO_WHEELER || st == SpotType.EV) && spot.hasCharger();
            case CAR -> st == SpotType.COMPACT || st == SpotType.LARGE || st == SpotType.EV;
            case EV_CAR -> (st == SpotType.COMPACT || st == SpotType.LARGE || st == SpotType.EV) && spot.hasCharger();
            case SUV, TRUCK, BUS -> st == SpotType.LARGE;
        };
    }
}
