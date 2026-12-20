package com.lohitha.orders.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
* Versioned event published to the order-events topic.
* eventId is the idempotency key: consumers must tolerate redelivery
* of the same eventId (at-least-once delivery).
*/
public record OrderCreatedEvent(
    UUID eventId,
    int version,
    UUID orderId,
    String customerId,
    BigDecimal amount,
    Instant occurredAt) {

  public static OrderCreatedEvent of(UUID orderId, String customerId, BigDecimal amount) {
    return new OrderCreatedEvent(UUID.randomUUID(), 1, orderId, customerId, amount, Instant.now());
  }
}
