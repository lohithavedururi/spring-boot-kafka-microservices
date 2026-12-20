package com.lohitha.orders.service;

import com.lohitha.orders.domain.Order;
import com.lohitha.orders.event.OrderCreatedEvent;
import com.lohitha.orders.kafka.OrderEventProducer;
import com.lohitha.orders.repository.OrderRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
* Application service (sample/demo).
* Creates the order, publishes OrderCreatedEvent to Kafka, and serves
* reads through a Redis cache-aside (see RedisCacheConfig).
* Note: a production system would use a transactional outbox so the DB
* write and event publish cannot diverge; that is on the roadmap.
*/
@Service
public class OrderService {

  private final OrderRepository orders;
  private final OrderEventProducer producer;

  public OrderService(OrderRepository orders, OrderEventProducer producer) {
    this.orders = orders;
    this.producer = producer;
  }

  @Transactional
  public Order createOrder(String customerId, BigDecimal amount) {
    Order order = new Order(UUID.randomUUID(), customerId, amount,
        Order.Status.CREATED, Instant.now());
    orders.save(order);
    producer.publish(OrderCreatedEvent.of(order.getId(), customerId, amount));
    return order;
  }

  @Cacheable(value = "orders", key = "#orderId")
  public Order getOrder(UUID orderId) {
    return orders.findById(orderId)
        .orElseThrow(() -> new NoSuchElementException("Order not found: " + orderId));
  }
}
