package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.kafka.dto;

import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishRentalRequestInput;
import lombok.Builder;

@Builder
public record PublishRentalRequestMessageDto(
        String bikeId
) {
    public static PublishRentalRequestMessageDto from(PublishRentalRequestInput input) {
        return PublishRentalRequestMessageDto.builder()
                .bikeId(input.getBikeId())
                .build();
    }
}
