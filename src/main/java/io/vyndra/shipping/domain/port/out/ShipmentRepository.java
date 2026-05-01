package io.vyndra.shipping.domain.port.out;

import io.vyndra.shipping.domain.model.Shipment;
import io.vyndra.shipping.domain.model.ShipmentId;

import java.util.Optional;

/**
 * Driven port for persisting and retrieving {@link Shipment} aggregates.
 */
public interface ShipmentRepository {

    /**
     * Persists a new or updated shipment.
     *
     * @param shipment the shipment to save
     * @return the saved shipment
     */
    Shipment save(Shipment shipment);

    /**
     * Finds a shipment by its identifier.
     *
     * @param id the shipment identifier
     * @return the shipment, or empty if not found
     */
    Optional<Shipment> findById(ShipmentId id);

    /**
     * Finds a shipment by its associated order identifier.
     *
     * @param orderId the order identifier
     * @return the shipment, or empty if not found
     */
    Optional<Shipment> findByOrderId(String orderId);
}
