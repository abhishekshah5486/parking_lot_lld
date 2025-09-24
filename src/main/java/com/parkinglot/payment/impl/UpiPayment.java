package com.parkinglot.payment.impl;

import com.parkinglot.payment.PaymentMethod;
import com.parkinglot.payment.model.PaymentResult;

import java.util.UUID;

public class UpiPayment implements PaymentMethod {
    @Override
    public PaymentResult pay(double amount) {
        // stub: always succeeds
        return new PaymentResult(true, "UPI-" + UUID.randomUUID());
    }
}
