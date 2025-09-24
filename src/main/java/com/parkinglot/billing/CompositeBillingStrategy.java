package com.parkinglot.billing;

import com.parkinglot.model.Ticket;

import java.util.ArrayList;
import java.util.List;

public class CompositeBillingStrategy implements BillingStrategy {
    private final List<BillingStrategy> strategies = new ArrayList<>();

    public CompositeBillingStrategy add(BillingStrategy strategy) {
        strategies.add(strategy);
        return this;
    }

    @Override
    public double compute(Ticket ticket, long exitTimeMillis) {
        double amount = 0.0;
        if (!strategies.isEmpty()) {
            // Assume first strategy computes base, rest may multiply or add
            amount = strategies.get(0).compute(ticket, exitTimeMillis);
            for (int i = 1; i < strategies.size(); i++) {
                double addOrMult = strategies.get(i).compute(ticket, exitTimeMillis);
                // Heuristic: treat values <= 5 as additive surcharge, otherwise as multiplier if between 0.5..3
                if (addOrMult >= 0.5 && addOrMult <= 3.0) {
                    amount *= addOrMult;
                } else {
                    amount += addOrMult;
                }
            }
        }
        return Math.max(0.0, amount);
    }
}
