package com.balkensharing.renewalbikev3.telemetry.adapter.out.kafka.dto;

import com.balkensharing.renewalbikev3.common.domain.vo.Coordinate;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishRentalMidConditionSucceededMessageInput;
import lombok.Builder;

@Builder
public record PublishRentalMidConditionSucceededMessageRequestDto(
        String bikeId,
        Coordinate coordinate
) {

    public static PublishRentalMidConditionSucceededMessageRequestDto from(
            PublishRentalMidConditionSucceededMessageInput input
    ) {
        return PublishRentalMidConditionSucceededMessageRequestDto.builder()
                .bikeId(input.getBikeId())
                .coordinate(input.getCoordinate())
                .build();
    }
}
