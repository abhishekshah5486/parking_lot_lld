package com.parkinglot;

import com.parkinglot.billing.CompositeBillingStrategy;
import com.parkinglot.billing.TimeBasedBillingStrategy;
import com.parkinglot.billing.VehicleTypeBillingStrategy;
import com.parkinglot.index.DistanceProvider;
import com.parkinglot.index.GateIndexBuilder;
import com.parkinglot.model.*;
import com.parkinglot.payment.impl.CashPayment;
import com.parkinglot.payment.impl.CreditCardPayment;
import com.parkinglot.payment.impl.DebitCardPayment;
import com.parkinglot.payment.impl.UpiPayment;
import com.parkinglot.service.*;
import com.parkinglot.strategy.NearestSpotStrategy;
import com.parkinglot.strategy.SpotAssignmentStrategy;

import java.util.*;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        // 1) Build inventory: 1 floor, 3 gates (entry/exit mixed), 10 spots
        InventoryManager inventory = new InventoryManager();

        int floorNo = 1;
        List<Gate> gates = List.of(
                new Gate("G1", GateType.ENTRY, floorNo),
                new Gate("G2", GateType.ENTRY, floorNo),
                new Gate("G3", GateType.EXIT, floorNo)
        );

        List<ParkingSpot> spots = new ArrayList<>();
        // 4 EV spots with chargers, 6 compact
        for (int i = 1; i <= 4; i++) {
            spots.add(new ParkingSpot("S" + i, SpotType.EV, true, floorNo));
        }
        for (int i = 5; i <= 10; i++) {
            spots.add(new ParkingSpot("S" + i, SpotType.COMPACT, false, floorNo));
        }

        Map<String, List<ParkingSpot>> gateSorted = new HashMap<>();
        Floor floor = new Floor(floorNo, gates, spots, gateSorted);
        inventory.addFloor(floor);

        // 2) Build per-gate indexes with a simple distance provider: |spotIndex - gateIndex|
        DistanceProvider dp = (gate, spot) -> {
            int gi = parseIntTail(gate.getId());
            int si = parseIntTail(spot.getId());
            return Math.abs(si - gi);
        };
        GateIndexBuilder.build(floor, dp);

        // 3) Services: Strategy, Billing, Payment
        SpotAssignmentStrategy strategy = new NearestSpotStrategy();
        BillingService billingService = new BillingService(
                new CompositeBillingStrategy()
                        .add(new TimeBasedBillingStrategy())
                        .add(new VehicleTypeBillingStrategy())
        );
        PaymentService paymentService = new PaymentService()
                .register(PaymentType.UPI, new UpiPayment())
                .register(PaymentType.CREDIT_CARD, new CreditCardPayment())
                .register(PaymentType.DEBIT_CARD, new DebitCardPayment())
                .register(PaymentType.CASH, new CashPayment());

        ParkingLotService parkingLotService = new ParkingLotService(inventory, strategy, billingService, paymentService);

        // 4) Simulate an entry at gate G2 with an EV car
        Vehicle vehicle = new Vehicle("MH12AB1234", VehicleType.EV_CAR);
        Gate entryGate = gates.get(1); // G2
        Optional<Ticket> ticketOpt = parkingLotService.checkAndIssueTicket(vehicle, entryGate);

        if (ticketOpt.isEmpty()) {
            System.out.println("Entry denied: No capacity or no suitable spot.");
            return;
        }

        Ticket ticket = ticketOpt.get();
        System.out.println("Ticket Issued: " + ticket.getId() + ", Spot: " + ticket.getSpot().getId() + ", Gate: " + ticket.getEntryGateId());

        // 5) Simulate parking duration
        Thread.sleep(1000); // 1 second; billing is per-hour rounded up, so expect 1 hour charge

        // 6) Exit and billing at gate G3 using UPI
        Gate exitGate = gates.get(2); // G3
        Bill bill = parkingLotService.exitAndBill(ticket, exitGate, PaymentType.UPI);
        System.out.println("Exit Bill: id=" + bill.getId() + ", amount=" + bill.getAmount() + ", paid=" + bill.isPaid());

        // 7) Verify spot freed
        System.out.println("Spot " + ticket.getSpot().getId() + " occupied? " + ticket.getSpot().isOccupied());
    }

    private static int parseIntTail(String id) {
        int i = id.length() - 1;
        while (i >= 0 && Character.isDigit(id.charAt(i))) i--;
        if (i == id.length() - 1) return 0;
        return Integer.parseInt(id.substring(i + 1));
    }
}
