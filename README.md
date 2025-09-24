# Parking Lot System (LLD) - SOLID Design

This repository contains a SOLID-compliant design for a multi-floor parking lot system with entry/exit gates, ticketing, billing, and flexible spot assignment strategies.

Key requirements implemented:
- Multi-floor parking with entry and exit gates on each floor.
- Deny entry at gate if target floor (or overall lot) is full.
- Supports multiple vehicle types and spot types (including EV charging spots).
- Pluggable spot assignment strategies (Nearest-to-gate, First-Available, Random).
- Nearest strategy maintains a per-gate sorted index of spots by distance and synchronizes spot status across all gate lists.
- Billing supports multiple payment methods and billing strategies (time-based, vehicle-type multipliers, etc.).

---

## Class Diagram

```mermaid
classDiagram
    direction LR

    class ParkingLotService {
      -InventoryManager inventory
      -SpotAssignmentStrategy strategy
      -BillingService billingService
      -PaymentService paymentService
      +EntryDecision checkAndIssueTicket(Vehicle, Gate): Ticket
      +Bill exitAndBill(Ticket, Gate, PaymentType): Bill
    }

    class InventoryManager {
      -Map<int, Floor> floors
      +boolean hasCapacityFor(VehicleType): boolean
      +Optional~Floor~ findFloorWithCapacity(VehicleType): Optional
      +void occupySpot(ParkingSpot): void
      +void freeSpot(ParkingSpot): void
      +Collection~Floor~ listFloors(): Collection
    }

    class Floor {
      +int number
      +List~Gate~ gates
      +List~ParkingSpot~ spots
      +Map~Gate, List~ParkingSpot~~ gateSortedSpots
      +ReentrantReadWriteLock lock
    }

    class Gate {
      +String id
      +GateType type
      +int floorNumber
    }

    class ParkingSpot {
      +String id
      +SpotType spotType
      +boolean hasCharger
      +boolean occupied
      +int floorNumber
    }

    class Vehicle {
      +String number
      +VehicleType type
    }

    class Ticket {
      +String id
      +String vehicleNumber
      +VehicleType vehicleType
      +ParkingSpot spot
      +long entryTimeMillis
      +int floorNumber
      +String entryGateId
    }

    class Bill {
      +String id
      +String ticketId
      +long exitTimeMillis
      +double amount
      +PaymentType paymentType
      +boolean paid
    }

    class SpotAssignmentStrategy {
      <<interface>>
      +Optional~ParkingSpot~ assign(Vehicle, Gate, InventoryManager): Optional
      +void release(ParkingSpot, InventoryManager): void
    }

    class NearestSpotStrategy {
      -ConcurrentMap~Integer, Map~String, List~ParkingSpot~~~ gateIndexes
      -ReentrantReadWriteLock rwLock
      +Optional~ParkingSpot~ assign(Vehicle, Gate, InventoryManager)
      +void release(ParkingSpot, InventoryManager)
    }

    class FirstAvailableStrategy
    class RandomSpotStrategy

    class BillingService {
      -BillingStrategy billingStrategy
      +double computeAmount(Ticket, long exitTimeMillis): double
    }

    class BillingStrategy {
      <<interface>>
      +double compute(Ticket, long exitTimeMillis)
    }

    class TimeBasedBillingStrategy
    class VehicleTypeBillingStrategy
    class CompositeBillingStrategy {
      -List~BillingStrategy~ strategies
    }

    class PaymentService {
      -Map~PaymentType, PaymentMethod~ processors
      +PaymentResult pay(double, PaymentType): PaymentResult
    }

    class PaymentMethod {
      <<interface>>
      +PaymentResult pay(double amount)
    }

    class PaymentResult {
      +boolean success
      +String reference
    }

    enum VehicleType
    enum SpotType
    enum GateType
    enum PaymentType

    ParkingLotService --> InventoryManager
    ParkingLotService --> SpotAssignmentStrategy
    ParkingLotService --> BillingService
    ParkingLotService --> PaymentService

    InventoryManager --> Floor
    Floor --> Gate
    Floor --> ParkingSpot
    Ticket --> ParkingSpot
    Ticket --> Vehicle

    SpotAssignmentStrategy <|.. NearestSpotStrategy
    SpotAssignmentStrategy <|.. FirstAvailableStrategy
    SpotAssignmentStrategy <|.. RandomSpotStrategy

    BillingStrategy <|.. TimeBasedBillingStrategy
    BillingStrategy <|.. VehicleTypeBillingStrategy
    CompositeBillingStrategy o-- BillingStrategy

    PaymentService o-- PaymentMethod
```

---

## Sequence Overview

```mermaid
sequenceDiagram
    participant Veh as Vehicle
    participant Ent as Entry Gate
    participant PLS as ParkingLotService
    participant IM as InventoryManager
    participant Strat as SpotAssignmentStrategy
    participant Tick as Ticket

    Veh->>Ent: Arrives
    Ent->>PLS: request entry(Vehicle, Gate)
    PLS->>IM: hasCapacityFor(Vehicle.type)?
    alt No capacity
        PLS-->>Ent: Deny Entry
    else Has capacity
        PLS->>Strat: assign(Vehicle, Gate, IM)
        Strat->>IM: mark spot occupied
        Strat-->>PLS: ParkingSpot
        PLS-->>Ent: Issue Ticket
    end
```

```mermaid
sequenceDiagram
    participant Veh as Vehicle
    participant Ex as Exit Gate
    participant PLS as ParkingLotService
    participant BillS as BillingService
    participant PayS as PaymentService

    Veh->>Ex: Presents Ticket
    Ex->>PLS: exitAndBill(ticket, gate, paymentType)
    PLS->>BillS: computeAmount(ticket, exitTime)
    BillS-->>PLS: amount
    PLS->>PayS: pay(amount, paymentType)
    PayS-->>PLS: PaymentResult
    alt success
        PLS-->>Ex: Bill + allow exit
    else failure
        PLS-->>Ex: Payment failed
    end
```

---

## Notes on NearestSpotStrategy and Thread Safety

- Each floor maintains, for every gate on that floor, a sorted list of all spots by distance to that gate. These lists are used by `NearestSpotStrategy`.
- When a spot is occupied or freed, the change is synchronized across all gate lists for that floor.
- Thread safety is ensured using `ReentrantReadWriteLock` per floor and defensive copies when reading. Concurrent maps and immutable reads are used where appropriate.
- The strategy is interchangeable and adheres to the Open/Closed principle, allowing new assignment strategies to be introduced without modifying clients.

---

## Build

- Java: 17
- Build: Maven

```
mvn -q -DskipTests package
```

Run unit tests (if any):

```
mvn test
```
