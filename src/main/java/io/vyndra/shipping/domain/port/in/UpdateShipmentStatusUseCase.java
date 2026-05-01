package io.vyndra.shipping.domain.port.in;

import io.vyndra.shipping.domain.model.Shipment;
import io.vyndra.shipping.domain.model.ShipmentId;
import io.vyndra.shipping.domain.model.ShipmentStatus;
import io.vyndra.shipping.domain.model.TrackingInfo;

/**
 * Driving port for advancing a shipment through its lifecycle.
 */
public interface UpdateShipmentStatusUseCase {

    /**
     * Updates the shipment status and optionally assigns tracking information.
     *
     * @param id           the shipment identifier
     * @param target       the desired next status
     * @param trackingInfo carrier tracking info; required when transitioning to DISPATCHED
     * @return the updated shipment
     * @throws IllegalArgumentException if the shipment is not found
     * @throws IllegalStateException    if the transition is not allowed
     */
    Shipment updateStatus(ShipmentId id, ShipmentStatus target, TrackingInfo trackingInfo);
}
