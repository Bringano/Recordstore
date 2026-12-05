package se.yrgo.orderservice.domain.outbox;

public enum OutboxStatus {
    PENDING,
    SENT,
    FAILED
}
