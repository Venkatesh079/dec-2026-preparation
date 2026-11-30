# Practice and interview questions

## Explain the design, not just the definition

1. **What is encapsulation beyond private fields?** Protect invariants through a meaningful API. A private balance with an unrestricted setter still permits invalid account states.
2. **Can abstraction exist without an interface?** Yes. A concrete class can expose useful operations while hiding its internal representation. Interfaces are one mechanism for abstraction.
3. **When should you use inheritance?** When the subtype can honor the parent's behavioral contract and a shared specialization is useful. Use collaborating objects when behavior varies independently.
4. **Does a record guarantee deep immutability?** No. Its references are final; referenced collections or objects may still mutate. Copy or restrict them according to the required isolation.
5. **Does SRP mean one method per class?** No. It means one coherent reason to change.
6. **Does OCP forbid modifying existing code?** No. It encourages stable extension points for expected variation; changing requirements may justify revising the abstraction.
7. **Why can Penguin violate LSP?** Only if its base contract promises flight. A contract promising movement can include both penguins and sparrows.
8. **Are DIP and dependency injection equivalent?** No. DIP describes dependency direction; injection supplies collaborators. Passing a concrete SDK object is injection without necessarily inverting dependencies.
9. **Is a switch always a design smell?** No. It can be the clearest representation of a small, stable set of cases. Repeated branching across unrelated modules suggests a missing abstraction.
10. **Does Singleton mean thread safe?** Initialization can be safe while operations on mutable state are unsafe. It also does not provide uniqueness across application replicas.
11. **Can a lambda be a Strategy or Command?** Yes, when its functional contract serves that intent. Rich command identity, metadata, or undo may justify an explicit class.
12. **Why can Observer cause leaks?** A long-lived publisher can retain subscribers after their useful lifetime. Subscription ownership and cleanup matter.
13. **Why not use every pattern in one service?** Indirection, lifecycle rules, and interfaces all have maintenance costs. Each pattern should solve an identifiable problem.
14. **How do you prove a pattern improved the design?** Demonstrate a concrete change, such as adding a payment provider, and show which existing business code remains unchanged and which tests protect the contract.

## Worked scenario: checkout

**Requirements:** support multiple payment providers, standard and express shipping, reject unpaid shipment, and notify interested consumers after order placement.

| Need | Candidate design | Reason |
| --- | --- | --- |
| Protect valid order amounts | Encapsulated order/value object | Reject invalid state at the boundary |
| Replace provider SDK | PaymentGateway plus Adapter | Translate infrastructure to application semantics |
| Choose shipping algorithm | Strategy | Shipping policy varies independently |
| Expose one checkout operation | Application service or Facade | Coordinate a cohesive use case |
| Enforce pay-before-ship | State or explicit transition rules | Model legal lifecycle transitions |
| Add email and audit consumers | Observer locally | Publisher need not know each consumer |

Possible flow:

```text
Validate checkout request
  -> calculate amount with shipping policy
  -> reserve stock
  -> request payment using a stable idempotency key
  -> persist payment/order transition
  -> record OrderPlaced for delivery
  -> return order confirmation
```

This is a design discussion, not a claim that the small pattern demos implement a transactional checkout. Separate inventory, payment, and database systems do not share an automatic transaction. Define reservation expiry, payment reconciliation, compensation, retry limits, and duplicate handling. A transactional outbox can atomically store an order change and an event record in the same database transaction; delivery still commonly needs deduplication.

**Review questions:** What happens if payment succeeds but the response times out? What if stock expires before payment completes? What if an email consumer is unavailable? Where is the source of truth for payment status? Which operation may safely be retried?

## Exercise 1: shipping policies

Add `PickupShipping`, whose fee is zero, to `PatternsDemo`.

Acceptance criteria:

- No modification to `checkoutTotal`.
- The policy works for both a small and a large nonnegative subtotal.
- Invalid negative subtotals are still rejected.

Suggested approach: implement `ShippingPolicy`. Explain why this demonstrates OCP and Strategy at the same time.

## Exercise 2: notification channels

Start with a service that contains branches for email, SMS, and push. Replace channel branching inside the service with a `Sender` collaborator.

Acceptance criteria:

- A recording sender can verify the exact message without network access.
- Adding a channel does not modify the notification service.
- Decide whether one selected channel means Strategy, while notifying multiple subscribers means Observer.

## Exercise 3: safe prototype

Change report columns from strings to mutable objects with a `visible` flag.

Acceptance criteria:

- Changing a copied column must not affect the original template.
- Explain why copying only the list is now insufficient.
- Choose deep copying, immutable column values, or deliberate shared state and document the contract.

## Exercise 4: order cancellation

Extend the lifecycle with `Cancelled`.

Acceptance criteria:

- Pending orders may cancel.
- Shipped orders cannot cancel.
- State what cancellation after payment means before writing that transition.
- Do not treat setting a state field as proof that a real refund succeeded.

Suggested approach: a transition table first, then implementation. For a small lifecycle, compare an enum-based approach with separate state classes.

## Exercise 5: resilient event delivery

Modify local Observer behavior so one failing listener does not prevent the remaining listeners from being called.

Acceptance criteria:

- Successful listeners still receive an event when another listener fails.
- Failures are collected or reported, not silently discarded.
- Define whether the publisher reports partial failure after finishing all callbacks.
- Explain why this still does not provide durable asynchronous delivery.

## Exercise 6: undo semantics

Run a `SwitchOn` command against a light that is already on, then undo it.

Expected result: the light remains on, because undo restores the previous state. Discuss what should happen if someone else changes the light between execute and undo. History and concurrency need a stronger contract than this demo provides.

## 45-minute design practice

- 5 minutes: clarify requirements and identify invariants.
- 10 minutes: define contracts and ownership boundaries.
- 15 minutes: implement the smallest useful design.
- 10 minutes: verify normal behavior and at least two failure paths.
- 5 minutes: explain one alternative and why you did not select it.

A good explanation ties each abstraction to a real source of change. “It uses many patterns” is not a quality measure.
