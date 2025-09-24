package com.parkinglot.payment;

import com.parkinglot.payment.model.PaymentResult;

public interface PaymentMethod {
    PaymentResult pay(double amount);
}
