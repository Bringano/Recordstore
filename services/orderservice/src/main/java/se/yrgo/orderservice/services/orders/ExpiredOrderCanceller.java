package se.yrgo.orderservice.services.orders;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Cancels orders whose reservations have run out. Runs once a minute. */
@Component
public class ExpiredOrderCanceller {
    private static final Logger logger = LoggerFactory.getLogger(ExpiredOrderCanceller.class);

    private final OrderService orderService;

    /**
     * Creates the canceller.
     *
     * @param orderService the order service
     */
    public ExpiredOrderCanceller(OrderService orderService) {
        this.orderService = orderService;
    }

    /** Cancels expired orders and logs how many were cancelled. */
    @Scheduled(fixedDelay = 60000)
    public void cancelExpiredOrders() {
        int cancelled = orderService.cancelExpired();
        if (cancelled > 0) {
            logger.info("Cancelled {} expired order(s)", cancelled);
        }
    }
}
