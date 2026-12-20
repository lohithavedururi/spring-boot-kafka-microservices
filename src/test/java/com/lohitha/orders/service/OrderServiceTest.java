package com.lohitha.orders.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.lohitha.orders.domain.Order;
import com.lohitha.orders.event.OrderCreatedEvent;
import com.lohitha.orders.kafka.OrderEventProducer;
import com.lohitha.orders.repository.OrderRepository;
import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

  @Mock OrderRepository orders;
  @Mock OrderEventProducer producer;
  @InjectMocks OrderService service;

  @Test
  void createOrderSavesAndPublishesEvent() {
    Order order = service.createOrder("customer-1", new BigDecimal("19.99"));
    assertThat(order.getCustomerId()).isEqualTo("customer-1");
    assertThat(order.getStatus()).isEqualTo(Order.Status.CREATED);
    verify(orders).save(any(Order.class));
    verify(producer).publish(any(OrderCreatedEvent.class));
  }

  @Test
  void getMissingOrderThrows() {
    UUID id = UUID.randomUUID();
    when(orders.findById(id)).thenReturn(Optional.empty());
    assertThatThrownBy(() -> service.getOrder(id))
        .isInstanceOf(NoSuchElementException.class);
  }
}
