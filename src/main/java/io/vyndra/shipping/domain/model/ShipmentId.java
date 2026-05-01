package io.vyndra.shipping.domain.model;

import java.util.UUID;

/**
 * Strongly-typed identifier for a {@link Shipment}.
 */
public record ShipmentId(UUID value) {

    /**
     * Creates a new random {@code ShipmentId}.
     *
     * @return a new {@code ShipmentId} backed by a random UUID
     */
    public static ShipmentId generate() {
        return new ShipmentId(UUID.randomUUID());
    }

    /**
     * Parses a {@code ShipmentId} from its string representation.
     *
     * @param value the UUID string
     * @return the parsed {@code ShipmentId}
     * @throws IllegalArgumentException if the string is not a valid UUID
     */
    public static ShipmentId of(String value) {
        return new ShipmentId(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
