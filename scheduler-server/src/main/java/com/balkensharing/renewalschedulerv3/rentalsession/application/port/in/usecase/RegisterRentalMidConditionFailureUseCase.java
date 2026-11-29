package com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.usecase;

import com.balkensharing.renewalschedulerv3.common.annotation.UseCase;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.command.RegisterRentalMidConditionFailureCommand;

@UseCase
public interface RegisterRentalMidConditionFailureUseCase {

    /**
     * 대여 중간 상태 실패를 등록하는 UseCase
     *
     * @param command 대여 중간 상태 실패 등록 명령 객체
     */
    void execute(
            RegisterRentalMidConditionFailureCommand command
    );
}
