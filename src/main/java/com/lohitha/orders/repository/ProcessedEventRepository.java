package com.lohitha.orders.repository;

import com.lohitha.orders.domain.ProcessedEvent;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Backs the idempotent-consumer check: existsById(eventId). */
public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, UUID> {
}
