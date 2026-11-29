package com.balkensharing.renewalsocketv3.websocket.adapter.in.integrationevent.dto.request;

public record LinkBikeToSessionRequestDto(
        String bikeId,
        Long accountId
) {
}
