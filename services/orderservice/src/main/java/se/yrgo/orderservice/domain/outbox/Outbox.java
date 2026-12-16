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

/**
 * A message waiting to be sent to productservice via ActiveMQ (transactional
 * outbox).
 * <p>
 * The message is saved in the same database transaction as the change it is
 * about (e.g. a purchase order that has arrived), so no event is lost if the
 * broker is down. The {@link se.yrgo.orderservice.messaging.OutboxRelay} later sends
 * {@link OutboxStatus#PENDING} messages and marks them as
 * {@link OutboxStatus#SENT}. After {@value #MAX_ATTEMPTS} failed attempts
 * the message is marked {@link OutboxStatus#FAILED} and no longer retried.
 */
@Entity
@Table(name = "outbox")
public class Outbox {
    /**
     * The max attempts before the outbox sets the message as
     * {@link OutboxStatus#FAILED}.
     */
    private static final int MAX_ATTEMPTS = 10;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The type of the event that is sent to productservice, e.g. "StockReceived".
     */
    @Column(nullable = false)
    private String eventType;

    /**
     * Business id of what the event is about, e.g. the purchase order number.
     */
    @Column(nullable = false)
    private String aggregateId;

    /**
     * The message body as JSON, sent as-is to the broker.
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    /** When the message was created. The relay sends the oldest first. */
    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    /** Current status, see {@link OutboxStatus}. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OutboxStatus status = OutboxStatus.PENDING;

    /**
     * When the message was sent, {@code null} until then.
     */
    @Column(nullable = true)
    private Instant sentAt;

    /**
     * Number of failed send attempts so far.
     */
    @Column(nullable = false)
    private int attempts = 0;

    /** Used by JPA only. */
    protected Outbox() {
    }

    /**
     * Creates a new {@link OutboxStatus#PENDING} message.
     *
     * @param eventType   the type of the event, e.g. "StockReceived"
     * @param aggregateId business id of what the event is about
     * @param payload     the message body as JSON
     * @throws NullPointerException if any argument is {@code null}
     */
    public Outbox(String eventType, String aggregateId, String payload) {
        this.eventType = Objects.requireNonNull(eventType);
        this.aggregateId = Objects.requireNonNull(aggregateId);
        this.payload = Objects.requireNonNull(payload);
    }

    /**
     * Marks the message as sent and records the time.
     *
     * @throws IllegalStateException if the message is not
     *                               {@link OutboxStatus#PENDING}
     */
    public void markSent() {
        if (status != OutboxStatus.PENDING) {
            throw new IllegalStateException("Only a PENDING outbox message can be marked as sent");
        }
        this.status = OutboxStatus.SENT;
        this.sentAt = Instant.now();
    }

    /**
     * Records a failed send attempt. After {@value #MAX_ATTEMPTS} attempts
     * the message is marked {@link OutboxStatus#FAILED}.
     *
     * @throws IllegalStateException if the message is not
     *                               {@link OutboxStatus#PENDING}
     */
    public void recordFailure() {
        if (status != OutboxStatus.PENDING) {
            throw new IllegalStateException("Only a PENDING outbox message can fail");
        }
        this.attempts++;

        if (attempts >= MAX_ATTEMPTS) {
            this.status = OutboxStatus.FAILED;
        }
    }

    /**
     * Returns how many failed attempts are allowed before a message is marked {@link OutboxStatus#FAILED}.
     *
     * @return the maximum number of send attempts
     */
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
