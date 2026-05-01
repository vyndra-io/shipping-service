package io.vyndra.shipping.domain.port.in;

import io.vyndra.shipping.domain.model.Shipment;

/**
 * Driving port for creating a new shipment from an order.
 */
public interface CreateShipmentUseCase {

    /**
     * Creates a shipment for the given order.
     *
     * @param orderId    the identifier of the order to ship
     * @param customerId the identifier of the recipient customer
     * @return the newly created shipment
     * @throws IllegalArgumentException if orderId or customerId is blank
     */
    Shipment createShipment(String orderId, String customerId);
}
