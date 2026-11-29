package com.balkensharing.renewalsocketv3.websocket.application.service;

import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.HandleRentalSucceededCommand;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase.HandleRentalSucceededUseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.WebSocketConnectionPort;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.input.SendSucceededMessageInput;
import com.balkensharing.renewalsocketv3.websocket.domain.type.EWebSocketPushMessageType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HandleRentalSucceededService implements HandleRentalSucceededUseCase {

    private final WebSocketConnectionPort webSocketConnectionPort;

    @Override
    public void execute(HandleRentalSucceededCommand command) {

        webSocketConnectionPort.get(command.getBikeId(), command.getAccountId()).ifPresent(
                webSocketConnection -> webSocketConnection.sendSuccessMessage(
                        SendSucceededMessageInput.of(
                                command.getBikeId(),
                                EWebSocketPushMessageType.RENTAL_SUCCEEDED
                        )
                )
        );
    }
}
