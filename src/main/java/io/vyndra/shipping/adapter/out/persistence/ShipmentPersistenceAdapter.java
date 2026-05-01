package io.vyndra.shipping.adapter.out.persistence;

import io.vyndra.shipping.domain.model.Shipment;
import io.vyndra.shipping.domain.model.ShipmentId;
import io.vyndra.shipping.domain.model.TrackingInfo;
import io.vyndra.shipping.domain.port.out.ShipmentRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Persistence adapter implementing {@link ShipmentRepository} using Spring Data JPA.
 */
@Component
public class ShipmentPersistenceAdapter implements ShipmentRepository {

    private final ShipmentJpaRepository jpaRepository;

    public ShipmentPersistenceAdapter(ShipmentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Shipment save(Shipment shipment) {
        ShipmentEntity entity = toEntity(shipment);
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<Shipment> findById(ShipmentId id) {
        return jpaRepository.findById(id.value()).map(this::toDomain);
    }

    @Override
    public Optional<Shipment> findByOrderId(String orderId) {
        return jpaRepository.findByOrderId(orderId).map(this::toDomain);
    }

    private ShipmentEntity toEntity(Shipment shipment) {
        return new ShipmentEntity(
                shipment.getId().value(),
                shipment.getOrderId(),
                shipment.getCustomerId(),
                shipment.getStatus(),
                shipment.getTrackingInfo().map(TrackingInfo::carrier).orElse(null),
                shipment.getTrackingInfo().map(TrackingInfo::trackingNumber).orElse(null),
                shipment.getCreatedAt(),
                shipment.getUpdatedAt()
        );
    }

    private Shipment toDomain(ShipmentEntity entity) {
        TrackingInfo trackingInfo = (entity.getCarrier() != null && entity.getTrackingNumber() != null)
                ? new TrackingInfo(entity.getCarrier(), entity.getTrackingNumber())
                : null;
        return Shipment.reconstitute(
                new ShipmentId(entity.getId()),
                entity.getOrderId(),
                entity.getCustomerId(),
                entity.getStatus(),
                trackingInfo,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
