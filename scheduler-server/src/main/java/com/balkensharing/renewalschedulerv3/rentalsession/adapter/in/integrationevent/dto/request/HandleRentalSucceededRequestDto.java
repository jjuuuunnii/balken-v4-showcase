package com.balkensharing.renewalschedulerv3.rentalsession.adapter.in.integrationevent.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record HandleRentalSucceededRequestDto(
        String bikeId,
        Long accountId,
        boolean rentedByUser
) {
}
