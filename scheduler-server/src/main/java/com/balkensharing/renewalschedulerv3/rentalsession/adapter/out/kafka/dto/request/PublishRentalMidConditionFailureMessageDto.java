package com.balkensharing.renewalschedulerv3.rentalsession.adapter.out.kafka.dto.request;

import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.PublishRentalMidConditionFailureInput;
import lombok.Builder;

@Builder
public record PublishRentalMidConditionFailureMessageDto(
        String bikeId
) {
    public static PublishRentalMidConditionFailureMessageDto from(PublishRentalMidConditionFailureInput input) {
        return PublishRentalMidConditionFailureMessageDto.builder()
                .bikeId(input.getBikeId())
                .build();
    }
}
