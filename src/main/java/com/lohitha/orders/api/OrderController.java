package com.lohitha.orders.api;

import com.lohitha.orders.domain.Order;
import com.lohitha.orders.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST API for the sample orders service. No employer code. */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

  private final OrderService service;

  public OrderController(OrderService service) {
    this.service = service;
  }

  public record CreateOrderRequest(
      @NotBlank String customerId,
      @NotNull @DecimalMin("0.01") BigDecimal amount) {
  }

  public record OrderResponse(UUID id, String customerId, BigDecimal amount, String status) {
    static OrderResponse from(Order order) {
      return new OrderResponse(order.getId(), order.getCustomerId(),
          order.getAmount(), order.getStatus().name());
    }
  }

  @PostMapping
  public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
    Order order = service.createOrder(request.customerId(), request.amount());
    return ResponseEntity.created(URI.create("/api/orders/" + order.getId()))
        .body(OrderResponse.from(order));
  }

  @GetMapping("/{id}")
  public OrderResponse get(@PathVariable UUID id) {
    return OrderResponse.from(service.getOrder(id));
  }
}
