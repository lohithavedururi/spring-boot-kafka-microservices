package com.lohitha.orders.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** JPA entity for the sample orders service. No employer code. */
@Entity
@Table(name = "orders")
public class Order {

  public enum Status { CREATED, CONFIRMED, SHIPPED, CANCELLED }

  @Id
  private UUID id;

  @Column(nullable = false)
  private String customerId;

  @Column(nullable = false, precision = 12, scale = 2)
  private BigDecimal amount;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Status status;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  protected Order() {
  }

  public Order(UUID id, String customerId, BigDecimal amount, Status status, Instant createdAt) {
    this.id = id;
    this.customerId = customerId;
    this.amount = amount;
    this.status = status;
    this.createdAt = createdAt;
  }

  public UUID getId() { return id; }
  public String getCustomerId() { return customerId; }
  public BigDecimal getAmount() { return amount; }
  public Status getStatus() { return status; }
  public Instant getCreatedAt() { return createdAt; }
  public void setStatus(Status status) { this.status = status; }
}
