package se.yrgo.recordservice.messaging;

import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class ProductEventPublisher {

    private final JmsTemplate jmsTemplate;

    public ProductEventPublisher(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    public void publish(String message) {
        jmsTemplate.convertAndSend("product.events", message);
    }
}