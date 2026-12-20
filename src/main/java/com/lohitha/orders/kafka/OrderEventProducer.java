package com.lohitha.orders.kafka;

import com.lohitha.orders.event.OrderCreatedEvent;
import java.util.concurrent.CompletableFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

/**
* Publishes order events. The orderId is the message key so all events
* for one order land on the same partition and stay ordered.
* Producer idempotence + acks=all are set in application.properties.
*/
@Component
public class OrderEventProducer {

  private static final Logger log = LoggerFactory.getLogger(OrderEventProducer.class);

  private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;
  private final String topic;

  public OrderEventProducer(KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate,
      @Value("${app.kafka.order-events-topic}") String topic) {
    this.kafkaTemplate = kafkaTemplate;
    this.topic = topic;
  }

  public CompletableFuture<SendResult<String, OrderCreatedEvent>> publish(OrderCreatedEvent event) {
    return kafkaTemplate.send(topic, event.orderId().toString(), event)
        .whenComplete((result, ex) -> {
          if (ex != null) {
            log.error("Failed to publish eventId={} orderId={}", event.eventId(), event.orderId(), ex);
          } else {
            log.info("Published eventId={} orderId={} partition={} offset={}",
                event.eventId(), event.orderId(),
                result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
          }
        });
  }
}
