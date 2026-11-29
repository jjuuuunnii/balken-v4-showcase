package com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase;

import com.balkensharing.renewalsocketv3.common.annotation.bean.UseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.LinkBikeToSessionCommand;

@UseCase
public interface LinkBikeToSessionUseCase {

    /**
     * 자전거(bikeId)와 WebSocket 세션을 연결하는 UseCase
     *
     * @param command LinkBikeToSessionCommand 객체
     */
    void execute(
            LinkBikeToSessionCommand command
    );
}
