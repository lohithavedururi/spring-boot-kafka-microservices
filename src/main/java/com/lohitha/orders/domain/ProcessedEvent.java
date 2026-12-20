package com.lohitha.orders.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
* Idempotency record: one row per consumed event_id.
* The primary key makes redelivered Kafka messages safe no-ops.
*/
@Entity
@Table(name = "processed_events")
public class ProcessedEvent {

  @Id
  @Column(name = "event_id")
  private UUID eventId;

  @Column(nullable = false)
  private String topic;

  @Column(nullable = false)
  private Instant processedAt;

  protected ProcessedEvent() {
  }

  public ProcessedEvent(UUID eventId, String topic, Instant processedAt) {
    this.eventId = eventId;
    this.topic = topic;
    this.processedAt = processedAt;
  }

  public UUID getEventId() { return eventId; }
  public String getTopic() { return topic; }
  public Instant getProcessedAt() { return processedAt; }
}
