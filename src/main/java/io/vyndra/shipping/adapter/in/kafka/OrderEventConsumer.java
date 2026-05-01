package io.vyndra.shipping.adapter.in.kafka;

import io.vyndra.shipping.domain.port.in.CreateShipmentUseCase;
import org.apache.avro.generic.GenericRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka consumer adapter for order-related events published by the order service.
 *
 * <p>Automatically creates a shipment whenever a new order is placed.
 */
@Component
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    private final CreateShipmentUseCase createShipment;

    public OrderEventConsumer(CreateShipmentUseCase createShipment) {
        this.createShipment = createShipment;
    }

    /**
     * Handles {@code order-created} events and creates a corresponding shipment.
     *
     * @param record the Avro event record from the order service
     */
    @KafkaListener(topics = "${app.kafka.topics.order-created}",
            groupId = "${spring.kafka.consumer.group-id}")
    public void onOrderCreated(GenericRecord record) {
        String orderId = record.get("orderId").toString();
        String customerId = record.get("customerId").toString();
        log.info("Received order-created event for orderId={} customerId={}", orderId, customerId);

        try {
            createShipment.createShipment(orderId, customerId);
            log.info("Shipment created for orderId={}", orderId);
        } catch (Exception e) {
            log.error("Failed to create shipment for orderId={}: {}", orderId, e.getMessage(), e);
        }
    }
}
