package com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.usecase;

import com.balkensharing.renewalschedulerv3.common.annotation.UseCase;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.command.HandleRentalSucceededCommand;

@UseCase
public interface HandleRentalSucceededUseCase {

    /**
     * 대여 중간 상태 실패를 등록을 취소하는 UseCase
     *
     * @param command 대여 중간 상태 실패 등록 취소 명령 객체
     */
    void execute(
            HandleRentalSucceededCommand command
    );
}

