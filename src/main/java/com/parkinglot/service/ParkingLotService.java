package com.parkinglot.service;

import com.parkinglot.billing.CompositeBillingStrategy;
import com.parkinglot.billing.TimeBasedBillingStrategy;
import com.parkinglot.billing.VehicleTypeBillingStrategy;
import com.parkinglot.model.*;
import com.parkinglot.payment.model.PaymentResult;
import com.parkinglot.strategy.SpotAssignmentStrategy;

import java.util.Optional;
import java.util.UUID;

public class ParkingLotService {
    private final InventoryManager inventory;
    private final SpotAssignmentStrategy spotStrategy;
    private final BillingService billingService;
    private final PaymentService paymentService;

    public ParkingLotService(InventoryManager inventory,
                             SpotAssignmentStrategy spotStrategy,
                             BillingService billingService,
                             PaymentService paymentService) {
        this.inventory = inventory;
        this.spotStrategy = spotStrategy;
        this.billingService = billingService;
        this.paymentService = paymentService;
    }

    public Optional<Ticket> checkAndIssueTicket(Vehicle vehicle, Gate entryGate) {
        // Deny entry if the entire lot is full for this vehicle type
        if (!inventory.hasCapacityFor(vehicle.getType())) {
            return Optional.empty();
        }
        // Deny entry if the gate's floor has no capacity for the vehicle type
        if (!inventory.hasCapacityForOnFloor(vehicle.getType(), entryGate.getFloorNumber())) {
            return Optional.empty();
        }
        // Assign spot using configured strategy
        Optional<ParkingSpot> spotOpt = spotStrategy.assign(vehicle, entryGate, inventory);
        if (spotOpt.isEmpty()) {
            return Optional.empty();
        }
        ParkingSpot spot = spotOpt.get();
        String ticketId = UUID.randomUUID().toString();
        Ticket ticket = new Ticket(ticketId, vehicle.getNumber(), vehicle.getType(), spot,
                System.currentTimeMillis(), entryGate.getFloorNumber(), entryGate.getId());
        return Optional.of(ticket);
    }

    public Bill exitAndBill(Ticket ticket, Gate exitGate, PaymentType paymentType) {
        long exitTime = System.currentTimeMillis();
        double amount = billingService.computeAmount(ticket, exitTime);
        PaymentResult result = paymentService.pay(amount, paymentType);
        if (result.isSuccess()) {
            // Free the spot
            spotStrategy.release(ticket.getSpot(), inventory);
        }
        return new Bill(UUID.randomUUID().toString(), ticket.getId(), exitTime, amount, paymentType, result.isSuccess());
    }

    // Convenience factory for a default billing strategy composition
    public static BillingService defaultBillingService() {
        CompositeBillingStrategy composite = new CompositeBillingStrategy()
                .add(new TimeBasedBillingStrategy())
                .add(new VehicleTypeBillingStrategy());
        return new BillingService(composite);
    }
}
