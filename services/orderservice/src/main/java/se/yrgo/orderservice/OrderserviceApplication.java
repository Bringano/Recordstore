package se.yrgo.orderservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point for orderservice.
 * <p>
 * Handles customer orders, receipts and purchase orders from suppliers.
 * Scheduling is enabled for the outbox relay and the cancelling of expired orders.
 */
@SpringBootApplication
@EnableScheduling
public class OrderserviceApplication {
    /**
     * Starts the application.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(OrderserviceApplication.class, args);
    }
}
