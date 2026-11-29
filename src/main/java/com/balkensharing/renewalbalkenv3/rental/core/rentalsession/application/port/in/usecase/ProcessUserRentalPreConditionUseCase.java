package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase;

import com.balkensharing.renewalbalkenv3.common.annotation.bean.UseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.command.ProcessUserRentalPreConditionCommand;

@UseCase
public interface ProcessUserRentalPreConditionUseCase {

    /**
     * 대여 전 조건을 검증하는 UseCase
     *
     * @param command 대여 전 조건 검증 명령 객체
     */
    void execute(
            ProcessUserRentalPreConditionCommand command
    );
}
