package com.balkensharing.renewalmqttv3.bikemessage.application.service;

import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.command.PublishUnlockCommand;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.usecase.PublishUnlockUseCase;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.out.PublishCommandPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PublishUnlockService implements PublishUnlockUseCase {

    private final PublishCommandPort publishCommandPort;

    @Override
    public void execute(PublishUnlockCommand command) {
        publishCommandPort.publishUnlockCommand(
                command.getBikeId()
        );
    }
}
