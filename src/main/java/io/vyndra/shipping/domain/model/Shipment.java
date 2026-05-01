package io.vyndra.shipping.domain.model;

import java.time.Instant;
import java.util.Optional;

/**
 * The Shipment aggregate root.
 *
 * <p>Represents a physical delivery of the goods associated with an order.
 * All status transitions are enforced through domain methods.
 */
public class Shipment {

    private final ShipmentId id;
    private final String orderId;
    private final String customerId;
    private ShipmentStatus status;
    private TrackingInfo trackingInfo;
    private final Instant createdAt;
    private Instant updatedAt;

    private Shipment(ShipmentId id, String orderId, String customerId,
                     ShipmentStatus status, TrackingInfo trackingInfo,
                     Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.orderId = orderId;
        this.customerId = customerId;
        this.status = status;
        this.trackingInfo = trackingInfo;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Creates a new shipment in {@link ShipmentStatus#CREATED} state for the given order.
     *
     * @param orderId    the identifier of the order being shipped
     * @param customerId the identifier of the recipient customer
     * @return the new shipment
     * @throws IllegalArgumentException if orderId or customerId is blank
     */
    public static Shipment create(String orderId, String customerId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("orderId must not be blank");
        }
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("customerId must not be blank");
        }
        Instant now = Instant.now();
        return new Shipment(ShipmentId.generate(), orderId, customerId,
                ShipmentStatus.CREATED, null, now, now);
    }

    /**
     * Reconstitutes a shipment from persisted state.
     *
     * @param id           the shipment identifier
     * @param orderId      the associated order identifier
     * @param customerId   the recipient customer identifier
     * @param status       the current status
     * @param trackingInfo the carrier tracking information, may be null
     * @param createdAt    the creation timestamp
     * @param updatedAt    the last-updated timestamp
     * @return the reconstituted shipment
     */
    public static Shipment reconstitute(ShipmentId id, String orderId, String customerId,
                                        ShipmentStatus status, TrackingInfo trackingInfo,
                                        Instant createdAt, Instant updatedAt) {
        return new Shipment(id, orderId, customerId, status, trackingInfo, createdAt, updatedAt);
    }

    /**
     * Dispatches the shipment to the carrier.
     *
     * @param trackingInfo carrier and tracking number details
     * @throws IllegalStateException if the shipment is not in {@link ShipmentStatus#CREATED} state
     */
    public void dispatch(TrackingInfo trackingInfo) {
        requireStatus(ShipmentStatus.CREATED);
        if (trackingInfo == null) {
            throw new IllegalArgumentException("trackingInfo must not be null when dispatching");
        }
        this.trackingInfo = trackingInfo;
        this.status = ShipmentStatus.DISPATCHED;
        this.updatedAt = Instant.now();
    }

    /**
     * Advances the shipment to {@link ShipmentStatus#IN_TRANSIT}.
     *
     * @throws IllegalStateException if the shipment is not in {@link ShipmentStatus#DISPATCHED} state
     */
    public void markInTransit() {
        requireStatus(ShipmentStatus.DISPATCHED);
        this.status = ShipmentStatus.IN_TRANSIT;
        this.updatedAt = Instant.now();
    }

    /**
     * Advances the shipment to {@link ShipmentStatus#OUT_FOR_DELIVERY}.
     *
     * @throws IllegalStateException if the shipment is not in {@link ShipmentStatus#IN_TRANSIT} state
     */
    public void markOutForDelivery() {
        requireStatus(ShipmentStatus.IN_TRANSIT);
        this.status = ShipmentStatus.OUT_FOR_DELIVERY;
        this.updatedAt = Instant.now();
    }

    /**
     * Marks the shipment as delivered.
     *
     * @throws IllegalStateException if the shipment is not in {@link ShipmentStatus#OUT_FOR_DELIVERY} state
     */
    public void markDelivered() {
        requireStatus(ShipmentStatus.OUT_FOR_DELIVERY);
        this.status = ShipmentStatus.DELIVERED;
        this.updatedAt = Instant.now();
    }

    /**
     * Marks the shipment as failed.
     *
     * @throws IllegalStateException if the shipment is already delivered
     */
    public void markFailed() {
        if (status == ShipmentStatus.DELIVERED) {
            throw new IllegalStateException("Cannot fail a shipment that is already delivered");
        }
        this.status = ShipmentStatus.FAILED;
        this.updatedAt = Instant.now();
    }

    public ShipmentId getId() { return id; }
    public String getOrderId() { return orderId; }
    public String getCustomerId() { return customerId; }
    public ShipmentStatus getStatus() { return status; }

    /** @return the tracking information, or empty if not yet dispatched */
    public Optional<TrackingInfo> getTrackingInfo() {
        return Optional.ofNullable(trackingInfo);
    }

    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    private void requireStatus(ShipmentStatus expected) {
        if (this.status != expected) {
            throw new IllegalStateException(
                    "Expected status " + expected + " but was " + this.status);
        }
    }
}
