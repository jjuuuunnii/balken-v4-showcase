package com.balkensharing.renewalsocketv3.websocket.application.service;

import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.LinkBikeToSessionCommand;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase.LinkBikeToSessionUseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.WebSocketConnectionPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LinkBikeToSessionService implements LinkBikeToSessionUseCase {

    private final WebSocketConnectionPort webSocketConnectionPort;

    @Override
    public void execute(LinkBikeToSessionCommand command) {

        final String bikeId = command.getBikeId();
        final Long accountId = command.getAccountId();

        webSocketConnectionPort.getByAccountId(accountId).ifPresent(
                webSocketConnection -> webSocketConnectionPort.linkBikeToSession(
                        bikeId,
                        accountId,
                        webSocketConnection
                )
        );
    }
}
