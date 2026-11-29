package com.balkensharing.renewalsocketv3.websocket.application.service;

import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.HandleRentalSessionFlowFailedCommand;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase.HandleRentalSessionFlowFailedUseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.WebSocketConnectionPort;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.input.SendFailedMessageInput;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class HandleRentalSessionFlowFailedService implements HandleRentalSessionFlowFailedUseCase {

    private final WebSocketConnectionPort webSocketConnectionPort;

    @Override
    public void execute(HandleRentalSessionFlowFailedCommand command) {
        final String bikeId = command.getBikeId();
        final Long accountId = command.getAccountId();

        webSocketConnectionPort
                .get(bikeId, accountId).ifPresent(
                        connection -> {
                            connection.sendFailedMessage(
                                    SendFailedMessageInput.of(
                                            command.getRedirectUrl(),
                                            bikeId,
                                            command.getTitle(),
                                            command.getContent()
                                    )
                            );

                            if (command.getShouldDeleteSession()) {
                                webSocketConnectionPort.unregister(
                                        bikeId,
                                        accountId
                                );
                            }
                        });
    }
}
