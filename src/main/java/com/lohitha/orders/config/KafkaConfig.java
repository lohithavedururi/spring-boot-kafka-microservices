package com.lohitha.orders.config;

import com.lohitha.orders.event.OrderCreatedEvent;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.ExponentialBackOff;

/**
* Retry + dead-letter configuration (sample/demo).
*
* A failing record is retried with exponential backoff. After retries are
* exhausted, DeadLetterPublishingRecoverer publishes it (with error
* headers) to order-events-dlq instead of blocking the partition forever
* or silently dropping it. DLQ depth should be alerted on and replayed
* after the root cause is fixed.
*/
@Configuration
public class KafkaConfig {

  @Bean
  public NewTopic orderEventsTopic(@Value("${app.kafka.order-events-topic}") String topic) {
    return TopicBuilder.name(topic).partitions(3).replicas(1).build();
  }

  @Bean
  public NewTopic orderEventsDlqTopic(@Value("${app.kafka.order-events-dlq-topic}") String topic) {
    return TopicBuilder.name(topic).partitions(1).replicas(1).build();
  }

  @Bean
  public DefaultErrorHandler errorHandler(
      KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate,
      @Value("${app.kafka.order-events-dlq-topic}") String dlqTopic) {
    DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate,
        (record, ex) -> new org.apache.kafka.common.TopicPartition(dlqTopic, 0));
    ExponentialBackOff backOff = new ExponentialBackOff(1000L, 2.0);
    backOff.setMaxElapsedTime(15000L);
    DefaultErrorHandler handler = new DefaultErrorHandler(recoverer, backOff);
    handler.addNotRetryableExceptions(IllegalArgumentException.class);
    return handler;
  }
}
