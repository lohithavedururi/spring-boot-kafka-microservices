package com.lohitha.orders.repository;

import com.lohitha.orders.domain.Order;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, UUID> {

  List<Order> findByCustomerIdOrderByCreatedAtDesc(String customerId);

  List<Order> findByStatus(Order.Status status);
}
