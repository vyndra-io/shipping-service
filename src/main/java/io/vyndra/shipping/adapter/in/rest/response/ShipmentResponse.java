package io.vyndra.shipping.adapter.in.rest.response;

import io.swagger.v3.oas.annotations.media.Schema;
import io.vyndra.shipping.domain.model.Shipment;
import io.vyndra.shipping.domain.model.ShipmentStatus;

import java.time.Instant;

/**
 * Response representation of a {@link Shipment}.
 */
@Schema(description = "Shipment details")
public record ShipmentResponse(

        @Schema(description = "Unique shipment identifier")
        String id,

        @Schema(description = "Identifier of the associated order")
        String orderId,

        @Schema(description = "Identifier of the recipient customer")
        String customerId,

        @Schema(description = "Current lifecycle status of the shipment")
        ShipmentStatus status,

        @Schema(description = "Carrier name, present after dispatch")
        String carrier,

        @Schema(description = "Carrier tracking number, present after dispatch")
        String trackingNumber,

        @Schema(description = "Timestamp when the shipment was created")
        Instant createdAt,

        @Schema(description = "Timestamp when the shipment was last updated")
        Instant updatedAt
) {

    /**
     * Builds a response from a domain {@link Shipment}.
     *
     * @param shipment the domain shipment
     * @return the response representation
     */
    public static ShipmentResponse from(Shipment shipment) {
        return new ShipmentResponse(
                shipment.getId().toString(),
                shipment.getOrderId(),
                shipment.getCustomerId(),
                shipment.getStatus(),
                shipment.getTrackingInfo().map(t -> t.carrier()).orElse(null),
                shipment.getTrackingInfo().map(t -> t.trackingNumber()).orElse(null),
                shipment.getCreatedAt(),
                shipment.getUpdatedAt()
        );
    }
}
