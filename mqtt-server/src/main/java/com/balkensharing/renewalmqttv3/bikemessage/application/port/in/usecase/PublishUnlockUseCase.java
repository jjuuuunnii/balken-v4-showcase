package com.balkensharing.renewalmqttv3.bikemessage.application.port.in.usecase;

import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.command.PublishUnlockCommand;
import com.balkensharing.renewalmqttv3.common.annotation.UseCase;

@UseCase
public interface PublishUnlockUseCase {

    /**
     * 자전거 잠금 해제를 전송하는 UseCase
     *
     * @param command 자전거 잠금 해제 전송에 필요한 정보를 담고 있는 커맨드 객체
     */
    void execute(
            PublishUnlockCommand command
    );
}
