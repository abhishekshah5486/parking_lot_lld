package com.parkinglot.service;

import com.parkinglot.model.PaymentType;
import com.parkinglot.payment.PaymentMethod;
import com.parkinglot.payment.model.PaymentResult;

import java.util.EnumMap;
import java.util.Map;

public class PaymentService {
    private final Map<PaymentType, PaymentMethod> processors = new EnumMap<>(PaymentType.class);

    public PaymentService register(PaymentType type, PaymentMethod method) {
        processors.put(type, method);
        return this;
    }

    public PaymentResult pay(double amount, PaymentType type) {
        PaymentMethod method = processors.get(type);
        if (method == null) {
            return new PaymentResult(false, "UNSUPPORTED_PAYMENT_METHOD");
        }
        return method.pay(amount);
    }
}
