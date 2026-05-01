package io.vyndra.shipping.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link ShipmentEntity}.
 */
public interface ShipmentJpaRepository extends JpaRepository<ShipmentEntity, UUID> {

    /**
     * Finds the shipment associated with the given order.
     *
     * @param orderId the order identifier
     * @return the matching shipment entity, or empty if not found
     */
    Optional<ShipmentEntity> findByOrderId(String orderId);
}
