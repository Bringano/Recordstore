package se.yrgo.orderservice.messaging;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import se.yrgo.orderservice.domain.outbox.Outbox;
import se.yrgo.orderservice.domain.outbox.OutboxStatus;
import se.yrgo.orderservice.repository.OutboxRepository;

/**
 * Sends pending {@link Outbox} messages to ActiveMQ.
 * <p>
 * Runs every 5 seconds and sends the oldest messages first. If a send fails,
 * the attempt is recorded and the run stops, so the order of the messages is kept.
 */
@Component
public class OutboxRelay {
    /** The queue the messages are sent to. */
    private static final String DESTINATION = "stock.received";
    private static final Logger logger = LoggerFactory.getLogger(OutboxRelay.class);

    private final OutboxRepository outboxRepository;
    private final JmsTemplate jmsTemplate;

    /**
     * Creates the relay.
     *
     * @param outboxRepository where the messages are stored
     * @param jmsTemplate      used to send to ActiveMQ
     */
    public OutboxRelay(
            OutboxRepository outboxRepository,
            JmsTemplate jmsTemplate) {
        this.outboxRepository = outboxRepository;
        this.jmsTemplate = jmsTemplate;
    }

    /** Sends all {@link OutboxStatus#PENDING} messages, oldest first. */
    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void publishPending() {
        List<Outbox> pending = outboxRepository
                .findByStatusOrderByCreatedAtAsc(OutboxStatus.PENDING);

        for (Outbox row : pending) {
            try {
                jmsTemplate.send(DESTINATION,
                        session -> session.createTextMessage(row.getPayload()));
                row.markSent();
            } catch (Exception ex) {
                row.recordFailure();
                logger.warn("Could not send outbox message {} (attempt {})",
                        row.getId(), row.getAttempts(), ex);
                break;
            }
        }
    }
}
