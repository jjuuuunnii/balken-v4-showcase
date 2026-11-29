package com.balkensharing.renewalbikev3.telemetry.application.port.in.usecase;

import com.balkensharing.renewalbikev3.common.annotation.bean.UseCase;
import com.balkensharing.renewalbikev3.telemetry.application.port.in.command.ConfirmRentalMidConditionCommand;

@UseCase
public interface ConfirmRentalMidConditionUseCase {

    /**
     * 대여 중간 상태를 확인하는 UseCase
     *
     * @param command 대여 중간 상태 평가 명령 객체
     */
    void execute(
            ConfirmRentalMidConditionCommand command
    );
}
