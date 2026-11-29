package com.balkensharing.renewalbalkenv3.rental.api.dto;

import com.balkensharing.renewalbalkenv3.common.type.ESecurityRole;

public record ReadRentalSessionDetailDto(
        String bikeId,
        Long renterAccountId,
        ESecurityRole renterAccountRole,
        Long serviceAreaId,
        String rentalSessionStatus
) {
    public static ReadRentalSessionDetailDto of(
            String bikeId,
            Long renterAccountId,
            ESecurityRole renterAccountRole,
            Long serviceAreaId,
            String rentalSessionStatus
    ) {
        return new ReadRentalSessionDetailDto(
                bikeId,
                renterAccountId,
                renterAccountRole,
                serviceAreaId,
                rentalSessionStatus
        );
    }
}
