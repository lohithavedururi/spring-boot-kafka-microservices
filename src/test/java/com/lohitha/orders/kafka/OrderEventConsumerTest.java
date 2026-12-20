package com.lohitha.orders.kafka;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.lohitha.orders.domain.Order;
import com.lohitha.orders.domain.ProcessedEvent;
import com.lohitha.orders.event.OrderCreatedEvent;
import com.lohitha.orders.repository.OrderRepository;
import com.lohitha.orders.repository.ProcessedEventRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.support.Acknowledgment;

/** Unit tests for idempotent consumption (sample/demo). */
@ExtendWith(MockitoExtension.class)
class OrderEventConsumerTest {

  @Mock OrderRepository orders;
  @Mock ProcessedEventRepository processedEvents;
  @Mock Acknowledgment acknowledgment;

  OrderEventConsumer consumer;
  OrderCreatedEvent event;

  @BeforeEach
  void setUp() {
    consumer = new OrderEventConsumer(orders, processedEvents);
    event = new OrderCreatedEvent(UUID.randomUUID(), 1, UUID.randomUUID(),
        "customer-1", new BigDecimal("49.99"), Instant.now());
  }

  @Test
  void firstDeliverySavesOrderAndProcessedEventThenAcks() {
    when(processedEvents.existsById(event.eventId())).thenReturn(false);
    consumer.onOrderCreated(event, "order-events", 0, 42L, acknowledgment);
    verify(orders).save(any(Order.class));
    verify(processedEvents).save(any(ProcessedEvent.class));
    verify(acknowledgment).acknowledge();
  }

  @Test
  void duplicateDeliveryIsSafeNoOpButStillAcks() {
    when(processedEvents.existsById(event.eventId())).thenReturn(true);
    consumer.onOrderCreated(event, "order-events", 0, 43L, acknowledgment);
    verify(orders, never()).save(any());
    verify(processedEvents, never()).save(any());
    verify(acknowledgment).acknowledge();
  }
}
