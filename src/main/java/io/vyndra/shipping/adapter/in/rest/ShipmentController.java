package io.vyndra.shipping.adapter.in.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.vyndra.shipping.adapter.in.rest.request.CreateShipmentRequest;
import io.vyndra.shipping.adapter.in.rest.request.UpdateShipmentStatusRequest;
import io.vyndra.shipping.adapter.in.rest.response.ShipmentResponse;
import io.vyndra.shipping.domain.model.Shipment;
import io.vyndra.shipping.domain.model.ShipmentId;
import io.vyndra.shipping.domain.model.TrackingInfo;
import io.vyndra.shipping.domain.port.in.CreateShipmentUseCase;
import io.vyndra.shipping.domain.port.in.GetShipmentUseCase;
import io.vyndra.shipping.domain.port.in.UpdateShipmentStatusUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST adapter exposing the shipment management API.
 */
@RestController
@RequestMapping("/shipments")
@Tag(name = "Shipments", description = "Shipment management API")
public class ShipmentController {

    private final CreateShipmentUseCase createShipment;
    private final GetShipmentUseCase getShipment;
    private final UpdateShipmentStatusUseCase updateShipmentStatus;

    public ShipmentController(CreateShipmentUseCase createShipment,
                              GetShipmentUseCase getShipment,
                              UpdateShipmentStatusUseCase updateShipmentStatus) {
        this.createShipment = createShipment;
        this.getShipment = getShipment;
        this.updateShipmentStatus = updateShipmentStatus;
    }

    /**
     * Creates a new shipment for an order.
     *
     * @param request the shipment creation details
     * @return the created shipment with HTTP 201
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new shipment")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Shipment created"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    public ShipmentResponse createShipment(@Valid @RequestBody CreateShipmentRequest request) {
        Shipment shipment = createShipment.createShipment(request.orderId(), request.customerId());
        return ShipmentResponse.from(shipment);
    }

    /**
     * Retrieves a shipment by its identifier.
     *
     * @param id the shipment UUID
     * @return the shipment, or 404 if not found
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get a shipment by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Shipment found"),
            @ApiResponse(responseCode = "404", description = "Shipment not found")
    })
    public ResponseEntity<ShipmentResponse> getShipment(
            @Parameter(description = "Shipment UUID") @PathVariable String id) {
        return getShipment.getShipment(ShipmentId.of(id))
                .map(ShipmentResponse::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Retrieves a shipment by its associated order identifier.
     *
     * @param orderId the order UUID
     * @return the shipment, or 404 if not found
     */
    @GetMapping("/by-order/{orderId}")
    @Operation(summary = "Get a shipment by order ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Shipment found"),
            @ApiResponse(responseCode = "404", description = "Shipment not found")
    })
    public ResponseEntity<ShipmentResponse> getShipmentByOrder(
            @Parameter(description = "Order UUID") @PathVariable String orderId) {
        return getShipment.getShipmentByOrderId(orderId)
                .map(ShipmentResponse::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Updates the status of a shipment.
     *
     * @param id      the shipment UUID
     * @param request the desired next status and optional tracking info
     * @return the updated shipment
     */
    @PatchMapping("/{id}/status")
    @Operation(summary = "Update the status of a shipment")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status updated"),
            @ApiResponse(responseCode = "400", description = "Invalid status transition"),
            @ApiResponse(responseCode = "404", description = "Shipment not found")
    })
    public ShipmentResponse updateStatus(
            @Parameter(description = "Shipment UUID") @PathVariable String id,
            @Valid @RequestBody UpdateShipmentStatusRequest request) {
        TrackingInfo trackingInfo = (request.carrier() != null && request.trackingNumber() != null)
                ? new TrackingInfo(request.carrier(), request.trackingNumber())
                : null;
        Shipment shipment = updateShipmentStatus.updateStatus(
                ShipmentId.of(id), request.status(), trackingInfo);
        return ShipmentResponse.from(shipment);
    }
}
