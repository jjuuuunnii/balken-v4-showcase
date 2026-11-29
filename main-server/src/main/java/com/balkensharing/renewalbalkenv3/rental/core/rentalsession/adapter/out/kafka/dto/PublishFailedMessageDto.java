package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.kafka.dto;

import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishFailedMessageInput;
import lombok.Builder;

@Builder
public record PublishFailedMessageDto(
        String redirectUrl,
        String title,
        String content,
        Boolean shouldDeleteSession,
        String bikeId,
        Long accountId
) {
    public static PublishFailedMessageDto from(
            PublishFailedMessageInput input
    ) {
        return PublishFailedMessageDto.builder()
                .redirectUrl(input.getRedirectUrl())
                .title(input.getTitle())
                .content(input.getContent())
                .shouldDeleteSession(input.getShouldDeleteSession())
                .bikeId(input.getBikeId())
                .accountId(input.getAccountId())
                .build();
    }
}

