package io.vyndra.shipping.domain.service;

import io.vyndra.shipping.domain.model.Shipment;
import io.vyndra.shipping.domain.model.ShipmentId;
import io.vyndra.shipping.domain.model.ShipmentStatus;
import io.vyndra.shipping.domain.model.TrackingInfo;
import io.vyndra.shipping.domain.port.in.CreateShipmentUseCase;
import io.vyndra.shipping.domain.port.in.GetShipmentUseCase;
import io.vyndra.shipping.domain.port.in.UpdateShipmentStatusUseCase;
import io.vyndra.shipping.domain.port.out.ShipmentEventPublisher;
import io.vyndra.shipping.domain.port.out.ShipmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Application service implementing all shipment use cases.
 *
 * <p>Coordinates between domain logic and driven ports (repository, event publisher).
 */
@Service
@Transactional
public class ShipmentService implements CreateShipmentUseCase, GetShipmentUseCase, UpdateShipmentStatusUseCase {

    private final ShipmentRepository shipmentRepository;
    private final ShipmentEventPublisher eventPublisher;

    public ShipmentService(ShipmentRepository shipmentRepository, ShipmentEventPublisher eventPublisher) {
        this.shipmentRepository = shipmentRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Shipment createShipment(String orderId, String customerId) {
        Shipment shipment = Shipment.create(orderId, customerId);
        Shipment saved = shipmentRepository.save(shipment);
        eventPublisher.publishShipmentCreated(saved);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Shipment> getShipment(ShipmentId id) {
        return shipmentRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Shipment> getShipmentByOrderId(String orderId) {
        return shipmentRepository.findByOrderId(orderId);
    }

    @Override
    public Shipment updateStatus(ShipmentId id, ShipmentStatus target, TrackingInfo trackingInfo) {
        Shipment shipment = findOrThrow(id);
        applyStatusTransition(shipment, target, trackingInfo);
        Shipment saved = shipmentRepository.save(shipment);
        eventPublisher.publishShipmentStatusUpdated(saved);
        return saved;
    }

    private Shipment findOrThrow(ShipmentId id) {
        return shipmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Shipment not found: " + id));
    }

    private void applyStatusTransition(Shipment shipment, ShipmentStatus target, TrackingInfo trackingInfo) {
        switch (target) {
            case DISPATCHED -> shipment.dispatch(trackingInfo);
            case IN_TRANSIT -> shipment.markInTransit();
            case OUT_FOR_DELIVERY -> shipment.markOutForDelivery();
            case DELIVERED -> shipment.markDelivered();
            case FAILED -> shipment.markFailed();
            default -> throw new IllegalArgumentException("Unsupported status transition to: " + target);
        }
    }
}
