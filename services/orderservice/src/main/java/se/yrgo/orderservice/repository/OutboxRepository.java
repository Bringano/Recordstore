package se.yrgo.orderservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import se.yrgo.orderservice.domain.outbox.Outbox;
import se.yrgo.orderservice.domain.outbox.OutboxStatus;

/** Database access for {@link Outbox}. */
public interface OutboxRepository extends JpaRepository<Outbox, Long> {
    /**
     * Finds all messages with a status, oldest first.
     *
     * @param status the status
     * @return the messages
     */
    List<Outbox> findByStatusOrderByCreatedAtAsc(OutboxStatus status);
}
