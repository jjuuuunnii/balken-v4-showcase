package com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase;

import com.balkensharing.renewalsocketv3.common.annotation.bean.UseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.HandleRentalSessionFlowFailedCommand;

@UseCase
public interface HandleRentalSessionFlowFailedUseCase {

    /**
     * 대여 중 에러를 처리하는 UseCase
     *
     * @param command 대여 중 에러 처리 명령 객체
     */
    void execute(
            HandleRentalSessionFlowFailedCommand command
    );
}
