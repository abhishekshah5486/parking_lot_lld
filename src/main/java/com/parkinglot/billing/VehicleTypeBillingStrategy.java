package com.parkinglot.billing;

import com.parkinglot.model.Ticket;
import com.parkinglot.model.VehicleType;

import java.util.EnumMap;
import java.util.Map;

public class VehicleTypeBillingStrategy implements BillingStrategy {
    private final Map<VehicleType, Double> multipliers = new EnumMap<>(VehicleType.class);

    public VehicleTypeBillingStrategy() {
        // default multipliers
        multipliers.put(VehicleType.TWO_WHEELER, 0.8);
        multipliers.put(VehicleType.EV_TWO_WHEELER, 0.9);
        multipliers.put(VehicleType.CAR, 1.0);
        multipliers.put(VehicleType.EV_CAR, 1.1);
        multipliers.put(VehicleType.SUV, 1.2);
        multipliers.put(VehicleType.TRUCK, 1.5);
        multipliers.put(VehicleType.BUS, 1.7);
    }

    public VehicleTypeBillingStrategy withMultiplier(VehicleType type, double multiplier) {
        multipliers.put(type, multiplier);
        return this;
    }

    @Override
    public double compute(Ticket ticket, long exitTimeMillis) {
        // This strategy expects to be composed after a base amount is computed elsewhere.
        // For standalone usage, treat 1 hour of base '1' and only multiply.
        double base = 1.0; // if used standalone
        double mult = multipliers.getOrDefault(ticket.getVehicleType(), 1.0);
        return base * mult;
    }
}
