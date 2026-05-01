package io.vyndra.shipping.adapter.in.rest.request;

import io.swagger.v3.oas.annotations.media.Schema;
import io.vyndra.shipping.domain.model.ShipmentStatus;
import jakarta.validation.constraints.NotNull;

/**
 * HTTP request body for updating a shipment's status.
 */
@Schema(description = "Request to update the status of a shipment")
public record UpdateShipmentStatusRequest(

        @Schema(description = "The target status", example = "DISPATCHED")
        @NotNull(message = "status must not be null")
        ShipmentStatus status,

        @Schema(description = "Carrier name; required when transitioning to DISPATCHED", example = "FedEx")
        String carrier,

        @Schema(description = "Carrier tracking number; required when transitioning to DISPATCHED", example = "1Z999AA10123456784")
        String trackingNumber
) {}
