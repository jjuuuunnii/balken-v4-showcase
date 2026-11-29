package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.in.integrationevent.dto;

import com.balkensharing.renewalbalkenv3.common.domain.vo.Coordinate;

public record ProcessRentalMidConditionSucceededRequestDto(
        String bikeId,
        Coordinate coordinate
) {
}
