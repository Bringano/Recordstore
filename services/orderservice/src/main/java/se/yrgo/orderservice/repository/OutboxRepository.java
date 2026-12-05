package se.yrgo.orderservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import se.yrgo.orderservice.domain.outbox.Outbox;
import se.yrgo.orderservice.domain.outbox.OutboxStatus;

public interface OutboxRepository extends JpaRepository<Outbox, Long> {
    List<Outbox> findByStatusOrderByCreatedAtAsc(OutboxStatus status);
}
