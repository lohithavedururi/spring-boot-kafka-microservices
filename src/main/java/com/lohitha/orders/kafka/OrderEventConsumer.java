package com.lohitha.orders.kafka;

import com.lohitha.orders.domain.Order;
import com.lohitha.orders.domain.ProcessedEvent;
import com.lohitha.orders.event.OrderCreatedEvent;
import com.lohitha.orders.repository.OrderRepository;
import com.lohitha.orders.repository.ProcessedEventRepository;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
* Idempotent consumer (sample/demo).
*
* Kafka gives at-least-once delivery, so the same event can arrive twice.
* We record each event_id in processed_events in the SAME database
* transaction as the business change. A redelivery hits the exists check
* and becomes a safe no-op. The offset is acknowledged manually, only
* after processing succeeds; failures propagate to the error handler in
* KafkaConfig, which retries with backoff and then publishes to the DLQ.
*/
@Component
public class OrderEventConsumer {

  private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

  private final OrderRepository orders;
  private final ProcessedEventRepository processedEvents;

  public OrderEventConsumer(OrderRepository orders, ProcessedEventRepository processedEvents) {
    this.orders = orders;
    this.processedEvents = processedEvents;
  }

  @KafkaListener(topics = "${app.kafka.order-events-topic}", groupId = "orders-service")
  @Transactional
  public void onOrderCreated(@Payload OrderCreatedEvent event,
      @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
      @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
      @Header(KafkaHeaders.OFFSET) long offset,
      Acknowledgment acknowledgment) {
    if (processedEvents.existsById(event.eventId())) {
      log.info("Duplicate eventId={} orderId={} - skipping", event.eventId(), event.orderId());
      acknowledgment.acknowledge();
      return;
    }
    orders.save(new Order(event.orderId(), event.customerId(), event.amount(),
        Order.Status.CREATED, event.occurredAt()));
    processedEvents.save(new ProcessedEvent(event.eventId(), topic, Instant.now()));
    acknowledgment.acknowledge();
    log.info("Processed eventId={} orderId={} topic={} partition={} offset={}",
        event.eventId(), event.orderId(), topic, partition, offset);
  }
}
