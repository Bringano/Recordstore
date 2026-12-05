package se.yrgo.orderservice.domain.outbox;

import java.time.Instant;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "outbox")
public class Outbox {

    private static final int MAX_ATTEMPTS = 10;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String eventType;

    @Column(nullable = false)
    private String aggregateId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OutboxStatus status = OutboxStatus.PENDING;

    @Column(nullable = true)
    private Instant sentAt;

    @Column(nullable = false)
    private int attempts = 0;

    protected Outbox() {
    }

    public Outbox(String eventType, String aggregateId, String payload) {
        this.eventType = Objects.requireNonNull(eventType);
        this.aggregateId = Objects.requireNonNull(aggregateId);
        this.payload = Objects.requireNonNull(payload);
    }

    public void markSent() {
        if (status != OutboxStatus.PENDING) {
            throw new IllegalStateException("Only a PENDING outbox message can be marked as sent");
        }
        this.status = OutboxStatus.SENT;
        this.sentAt = Instant.now();
    }

    public void recordFailure() {
        this.attempts++;

        if (attempts >= MAX_ATTEMPTS) {
            this.status = OutboxStatus.FAILED;
        }
    }

    public static int getMaxAttempts() {
        return MAX_ATTEMPTS;
    }

    public Long getId() {
        return id;
    }

    public String getEventType() {
        return eventType;
    }

    public String getAggregateId() {
        return aggregateId;
    }

    public String getPayload() {
        return payload;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public OutboxStatus getStatus() {
        return status;
    }

    public Instant getSentAt() {
        return sentAt;
    }

    public int getAttempts() {
        return attempts;
    }
}
