package io.vyndra.shipping.adapter.out.kafka;

import io.vyndra.shipping.domain.model.Shipment;
import io.vyndra.shipping.domain.port.out.ShipmentEventPublisher;
import org.apache.avro.Schema;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Kafka adapter implementing {@link ShipmentEventPublisher} using Avro-serialized messages.
 */
@Component
public class ShipmentEventPublisherAdapter implements ShipmentEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(ShipmentEventPublisherAdapter.class);

    private final KafkaTemplate<String, GenericRecord> kafkaTemplate;

    @Value("${app.kafka.topics.shipment-created}")
    private String shipmentCreatedTopic;

    @Value("${app.kafka.topics.shipment-status-updated}")
    private String shipmentStatusUpdatedTopic;

    private final Schema shipmentCreatedSchema;
    private final Schema shipmentStatusUpdatedSchema;

    public ShipmentEventPublisherAdapter(KafkaTemplate<String, GenericRecord> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
        this.shipmentCreatedSchema = loadSchema("/avro/shipment-created.avsc");
        this.shipmentStatusUpdatedSchema = loadSchema("/avro/shipment-status-updated.avsc");
    }

    @Override
    public void publishShipmentCreated(Shipment shipment) {
        GenericRecord record = new GenericData.Record(shipmentCreatedSchema);
        record.put("shipmentId", shipment.getId().toString());
        record.put("orderId", shipment.getOrderId());
        record.put("customerId", shipment.getCustomerId());
        record.put("status", shipment.getStatus().name());
        record.put("createdAt", shipment.getCreatedAt().toEpochMilli());

        kafkaTemplate.send(shipmentCreatedTopic, shipment.getId().toString(), record);
        log.info("Published shipment-created event for shipmentId={}", shipment.getId());
    }

    @Override
    public void publishShipmentStatusUpdated(Shipment shipment) {
        GenericRecord record = new GenericData.Record(shipmentStatusUpdatedSchema);
        record.put("shipmentId", shipment.getId().toString());
        record.put("orderId", shipment.getOrderId());
        record.put("status", shipment.getStatus().name());
        record.put("updatedAt", shipment.getUpdatedAt().toEpochMilli());

        kafkaTemplate.send(shipmentStatusUpdatedTopic, shipment.getId().toString(), record);
        log.info("Published shipment-status-updated event for shipmentId={} status={}",
                shipment.getId(), shipment.getStatus());
    }

    private Schema loadSchema(String path) {
        try (var stream = getClass().getResourceAsStream(path)) {
            if (stream == null) {
                throw new IllegalStateException("Avro schema not found on classpath: " + path);
            }
            return new Schema.Parser().parse(stream);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load Avro schema: " + path, e);
        }
    }
}
