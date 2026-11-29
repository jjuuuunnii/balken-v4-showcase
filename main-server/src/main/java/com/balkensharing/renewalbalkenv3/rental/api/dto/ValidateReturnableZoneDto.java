package com.balkensharing.renewalbalkenv3.rental.api.dto;

public record ValidateReturnableZoneDto(
        String hubId
) {
    public static ValidateReturnableZoneDto of(
            String hubId
    ) {
        return new ValidateReturnableZoneDto(hubId);
    }
}
