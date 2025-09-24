package com.parkinglot.billing;

import com.parkinglot.model.Ticket;
import com.parkinglot.model.SpotType;

import java.util.EnumMap;
import java.util.Map;

public class TimeBasedBillingStrategy implements BillingStrategy {
    private final Map<SpotType, Double> hourlyRates = new EnumMap<>(SpotType.class);

    public TimeBasedBillingStrategy() {
        // default base rates per hour
        hourlyRates.put(SpotType.TWO_WHEELER, 10.0);
        hourlyRates.put(SpotType.COMPACT, 20.0);
        hourlyRates.put(SpotType.LARGE, 30.0);
        hourlyRates.put(SpotType.HANDICAPPED, 15.0);
        hourlyRates.put(SpotType.EV, 25.0);
    }

    public TimeBasedBillingStrategy withRate(SpotType type, double perHour) {
        hourlyRates.put(type, perHour);
        return this;
    }

    @Override
    public double compute(Ticket ticket, long exitTimeMillis) {
        long durationMs = Math.max(0, exitTimeMillis - ticket.getEntryTimeMillis());
        double hours = Math.ceil(durationMs / 3_600_000.0); // round up to next hour
        double rate = hourlyRates.getOrDefault(ticket.getSpot().getSpotType(), 20.0);
        return hours * rate;
    }
}
