package se.yrgo.orderservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import se.yrgo.orderservice.domain.outbox.Outbox;
import se.yrgo.orderservice.domain.outbox.OutboxStatus;

import java.util.List;

public interface OutboxRepository extends JpaRepository<Outbox, Long> {
    List<Outbox> findByStatusOrderByCreatedAtAsc(OutboxStatus status);
}
