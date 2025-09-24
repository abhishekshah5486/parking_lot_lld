package com.parkinglot.service;

import com.parkinglot.billing.BillingStrategy;
import com.parkinglot.model.Ticket;

public class BillingService {
    private final BillingStrategy billingStrategy;

    public BillingService(BillingStrategy billingStrategy) {
        this.billingStrategy = billingStrategy;
    }

    public double computeAmount(Ticket ticket, long exitTimeMillis) {
        return billingStrategy.compute(ticket, exitTimeMillis);
    }
}
