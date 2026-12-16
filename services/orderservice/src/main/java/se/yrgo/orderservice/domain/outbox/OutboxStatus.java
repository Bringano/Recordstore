package se.yrgo.orderservice.domain.outbox;

/**
 * Status of an {@link Outbox} message.
 * <p>
 * Flow: {@link #PENDING} → {@link #SENT}, or {@link #PENDING} → {@link #FAILED}
 * when the maximum number of attempts is reached.
 */
public enum OutboxStatus {
    /** Waiting to be sent. Picked up by the relay on its next run. */
    PENDING,
    /** Successfully sent to the broker. */
    SENT,
    /** Gave up after too many failed attempts. Not retried automatically. */
    FAILED
}
