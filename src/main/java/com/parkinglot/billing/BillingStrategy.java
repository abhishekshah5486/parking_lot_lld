package com.parkinglot.billing;

import com.parkinglot.model.Ticket;

public interface BillingStrategy {
    double compute(Ticket ticket, long exitTimeMillis);
}
