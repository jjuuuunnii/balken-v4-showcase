package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.kafka.dto;

import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishRentalSucceededInput;
import lombok.Builder;

@Builder
public record PublishRentalSucceededMessageDto(
        String bikeId,
        Long accountId,
        Boolean rentedByUser
) {
    public static PublishRentalSucceededMessageDto from(PublishRentalSucceededInput input) {
        return PublishRentalSucceededMessageDto.builder()
                .bikeId(input.getBikeId())
                .accountId(input.getAccountId())
                .rentedByUser(input.getRentedByUser())
                .build();
    }
}
