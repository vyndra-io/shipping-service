package io.vyndra.shipping.domain.port.in;

import io.vyndra.shipping.domain.model.Shipment;
import io.vyndra.shipping.domain.model.ShipmentId;

import java.util.Optional;

/**
 * Driving port for reading shipment data.
 */
public interface GetShipmentUseCase {

    /**
     * Retrieves a shipment by its identifier.
     *
     * @param id the shipment identifier
     * @return the shipment, or empty if not found
     */
    Optional<Shipment> getShipment(ShipmentId id);

    /**
     * Retrieves a shipment by its associated order identifier.
     *
     * @param orderId the order identifier
     * @return the shipment, or empty if not found
     */
    Optional<Shipment> getShipmentByOrderId(String orderId);
}
