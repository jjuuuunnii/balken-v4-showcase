package com.balkensharing.renewalbalkenv3.rental.api.dto;

public record RentalSessionRentableBikeDto(
        String bikeId,
        Long serviceAreaId,
        boolean rentable
) {
    public static RentalSessionRentableBikeDto of(
            String bikeId,
            Long serviceAreaId,
            boolean rentable
    ) {
        return new RentalSessionRentableBikeDto(
                bikeId,
                serviceAreaId,
                rentable
        );
    }
}
