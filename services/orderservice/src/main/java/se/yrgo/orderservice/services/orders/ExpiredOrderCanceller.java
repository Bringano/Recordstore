package se.yrgo.orderservice.services.orders;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ExpiredOrderCanceller {
    private static final Logger logger = LoggerFactory.getLogger(ExpiredOrderCanceller.class);

    private final OrderService orderService;

    public ExpiredOrderCanceller(OrderService orderService) {
        this.orderService = orderService;
    }

    @Scheduled(fixedDelay = 60000)
    public void cancelExpiredOrders() {
        int cancelled = orderService.cancelExpired();
        if (cancelled > 0) {
            logger.info("Cancelled {} expired order(s)", cancelled);
        }
    }
}
