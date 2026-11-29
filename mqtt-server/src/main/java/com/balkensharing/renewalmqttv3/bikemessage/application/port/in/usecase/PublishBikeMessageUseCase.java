package com.balkensharing.renewalmqttv3.bikemessage.application.port.in.usecase;

import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.command.PublishBikeMessageCommand;
import com.balkensharing.renewalmqttv3.common.annotation.UseCase;

@UseCase
public interface PublishBikeMessageUseCase {

    /**
     * 자전거 메세지를 전송하는 UseCase
     *
     * @param command 자전거 메세지 전송에 필요한 정보를 담고 있는 커맨드 객체
     */
    void execute(
            PublishBikeMessageCommand command
    );
}
