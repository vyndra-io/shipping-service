package io.vyndra.shipping.adapter.in.rest.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * HTTP request body for creating a new shipment.
 */
@Schema(description = "Request to create a new shipment for an order")
public record CreateShipmentRequest(

        @Schema(description = "Identifier of the order to be shipped", example = "550e8400-e29b-41d4-a716-446655440000")
        @NotBlank(message = "orderId must not be blank")
        String orderId,

        @Schema(description = "Identifier of the recipient customer", example = "cust-001")
        @NotBlank(message = "customerId must not be blank")
        String customerId
) {}
