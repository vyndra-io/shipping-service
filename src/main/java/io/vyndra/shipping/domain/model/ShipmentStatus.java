package io.vyndra.shipping.domain.model;

/**
 * Lifecycle states of a {@link Shipment}.
 */
public enum ShipmentStatus {

    /** Shipment record has been created but not yet dispatched. */
    CREATED,

    /** Package has been handed to the carrier. */
    DISPATCHED,

    /** Package is in transit to the destination. */
    IN_TRANSIT,

    /** Package is out for final delivery. */
    OUT_FOR_DELIVERY,

    /** Package has been delivered to the recipient. */
    DELIVERED,

    /** Shipment has failed (lost, damaged, or returned). */
    FAILED
}
