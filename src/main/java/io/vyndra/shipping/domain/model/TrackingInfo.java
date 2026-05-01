package io.vyndra.shipping.domain.model;

/**
 * Carrier tracking information for a shipment.
 */
public record TrackingInfo(
        String carrier,
        String trackingNumber
) {

    /**
     * Validates that carrier and trackingNumber are non-blank.
     */
    public TrackingInfo {
        if (carrier == null || carrier.isBlank()) {
            throw new IllegalArgumentException("carrier must not be blank");
        }
        if (trackingNumber == null || trackingNumber.isBlank()) {
            throw new IllegalArgumentException("trackingNumber must not be blank");
        }
    }
}
