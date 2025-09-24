package com.parkinglot.model;

public class Bill {
    private final String id;
    private final String ticketId;
    private final long exitTimeMillis;
    private final double amount;
    private final PaymentType paymentType;
    private final boolean paid;

    public Bill(String id, String ticketId, long exitTimeMillis, double amount, PaymentType paymentType, boolean paid) {
        this.id = id;
        this.ticketId = ticketId;
        this.exitTimeMillis = exitTimeMillis;
        this.amount = amount;
        this.paymentType = paymentType;
        this.paid = paid;
    }

    public String getId() { return id; }
    public String getTicketId() { return ticketId; }
    public long getExitTimeMillis() { return exitTimeMillis; }
    public double getAmount() { return amount; }
    public PaymentType getPaymentType() { return paymentType; }
    public boolean isPaid() { return paid; }
}
