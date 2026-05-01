package io.vyndra.shipping.domain.port.out;

import io.vyndra.shipping.domain.model.Shipment;

/**
 * Driven port for publishing shipment domain events to the message broker.
 */
public interface ShipmentEventPublisher {

    /**
     * Publishes an event signalling that a new shipment has been created.
     *
     * @param shipment the newly created shipment
     */
    void publishShipmentCreated(Shipment shipment);

    /**
     * Publishes an event signalling that a shipment's status has changed.
     *
     * @param shipment the shipment with the updated status
     */
    void publishShipmentStatusUpdated(Shipment shipment);
}
