package com.balkensharing.renewalmqttv3.bikemessage.application.service;

import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.command.PublishBikeMessageCommand;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.usecase.PublishBikeMessageUseCase;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.out.SendBikeMessagePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PublishBikeMessageService implements PublishBikeMessageUseCase {

    private final SendBikeMessagePort sendBikeMessagePort;

    @Override
    public void execute(PublishBikeMessageCommand command) {
        sendBikeMessagePort.sendBikeMessage(command.getMessage());
    }
}
