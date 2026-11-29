package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase;

import com.balkensharing.renewalbalkenv3.common.annotation.bean.UseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.command.ProcessRentalMidConditionSucceededCommand;

@UseCase
public interface ProcessRentalMidConditionSucceededUseCase {

    /**
     * 대여 중 조건이 충족되었음을 처리하는 UseCase
     *
     * @param command 대여 중 조건 충족 처리 명령 객체
     */
    void execute(
            ProcessRentalMidConditionSucceededCommand command
    );
}
