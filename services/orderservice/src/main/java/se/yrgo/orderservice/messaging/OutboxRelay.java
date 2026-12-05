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

@Component
public class OutboxRelay {
    private static final String DESTINATION = "stock.received";
    private static final Logger logger = LoggerFactory.getLogger(OutboxRelay.class);

    private final OutboxRepository outboxRepository;
    private final JmsTemplate jmsTemplate;

    public OutboxRelay(
            OutboxRepository outboxRepository,
            JmsTemplate jmsTemplate) {
        this.outboxRepository = outboxRepository;
        this.jmsTemplate = jmsTemplate;
    }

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
