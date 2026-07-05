# Cloudpay Backend Developer Challenge — Taxi Ride Service

This repository contains a small, framework-free Kotlin implementation of a taxi ride lifecycle service using event sourcing.

The goal is not API wiring or persistence infrastructure. The goal is clear business logic, meaningful tests, and a visible TDD-style commit history.

## What was built

The service supports:

- Creating a new ride in `PENDING` status
- Moving a ride through the valid lifecycle:
  - `PENDING -> ACCEPTED`
  - `ACCEPTED -> WAITING`
  - `WAITING -> DRIVING`
  - `DRIVING -> FINISHED`
- Canceling a ride from:
  - `PENDING`
  - `ACCEPTED`
  - `WAITING`
- Rejecting invalid transitions with explicit domain errors
- Getting the current status of a ride
- Getting the status of a ride at a specific timestamp
- Getting all events for a ride

## Design summary

The implementation uses event sourcing as the source of truth:

- Commands do not directly mutate a stored ride row.
- Each write operation decides whether a transition is valid based on replayed events.
- If valid, the operation appends a new domain event to the event store.
- Current state is derived by replaying events into a `RideAggregate`.
- Historical state is derived by replaying only events that happened at or before the requested timestamp.

The in-memory event store includes a simple optimistic version check using `expectedVersion`. This is not needed for a toy map, but it demonstrates the same consistency boundary normally used with real event stores.

## Main classes

- `RideService` — application service / command and query entry point
- `RideAggregate` — domain rules and state replay
- `RideEvent` — event model for all ride lifecycle events
- `EventStore` — event store abstraction
- `InMemoryRideEventStore` — thread-safe in-memory event stream storage
- `RideDomainException` types — explicit domain errors for invalid transitions, missing rides, duplicates, and version conflicts

## How to run tests

### Option 1: Kotlin compiler script

This repository includes a dependency-light runner so the assignment can be executed without setting up a database, server, or framework.

```bash
./scripts/run-tests.sh
```

Expected output:

```text
PASS - creating a ride stores RideCreated event and starts as pending
PASS - ride can move through the happy path lifecycle using events as source of truth
PASS - invalid lifecycle transition fails with meaningful error and does not append event
PASS - ride can be canceled before driving but not once passenger is in the car
PASS - status can be reconstructed at a point in time by replaying events up to that timestamp
PASS - unknown ride and timestamp before creation return explicit not found errors
6/6 tests passed
```

### Option 2: Gradle

If Gradle is installed locally:

```bash
gradle check
```

The Gradle build wires the same domain test runner into the `check` lifecycle.

## TDD workflow

The git history is intentionally split into small red-green-refactor commits. Reviewers can inspect it with:

```bash
git log --oneline --reverse
```

The important commits are named with prefixes such as:

- `test(red): ...`
- `feat(green): ...`
- `refactor: ...`

This is meant to make the workflow explicit rather than hiding all work in one final commit.

## Decisions worth explaining

### No REST API

The assignment says the REST layer is optional and will not be the evaluation focus. I intentionally kept the solution as plain Kotlin so the domain model, event sourcing behavior, and tests are easy to review.

### In-memory event store

The event store is intentionally in-memory. It still exposes an interface and uses optimistic version checks so the application service is not tightly coupled to the storage implementation.

### Timestamp behavior

When `getStatus(rideId, timestamp)` is called, only events with `occurredAt <= timestamp` are replayed. If no event existed yet for the ride at that timestamp, the service throws `RideNotFoundException` with a timestamp-specific message.

### Cancellation auditability

`RideCanceled` stores both the cancellation reason and the status the ride was canceled from. This improves auditability and makes the event more useful than a generic status update.
