package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase;

import com.balkensharing.renewalbalkenv3.common.annotation.bean.UseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.command.ProcessRentalMidConditionFailureCommand;

@UseCase
public interface ProcessRentalMidConditionFailureUseCase {

    /**
     * 대여 중간 조건 실패를 처리하는 UseCase
     */
    void execute(
            ProcessRentalMidConditionFailureCommand command
    );
}
