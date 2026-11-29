package com.balkensharing.renewalsocketv3.websocket.application.port.in.usecase;

import com.balkensharing.renewalsocketv3.common.annotation.bean.UseCase;
import com.balkensharing.renewalsocketv3.websocket.application.port.in.command.HandleRentalSucceededCommand;

@UseCase
public interface HandleRentalSucceededUseCase {

    /**
     * 자전거 대여 성공을 처리하는 UseCase
     *
     * @param command 대여 성공을 처리할 명령 객체
     */
    void execute(
            HandleRentalSucceededCommand command
    );
}
