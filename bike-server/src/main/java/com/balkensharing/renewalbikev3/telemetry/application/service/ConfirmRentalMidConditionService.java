package com.balkensharing.renewalbikev3.telemetry.application.service;

import com.balkensharing.renewalbikev3.telemetry.application.port.in.command.ConfirmRentalMidConditionCommand;
import com.balkensharing.renewalbikev3.telemetry.application.port.in.usecase.ConfirmRentalMidConditionUseCase;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.TelemetryKafkaPort;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishRebalancingRentalMidConditionSucceededMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishRentalMidConditionSucceededMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishTaskRentalMidConditionSucceededMessageInput;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConfirmRentalMidConditionService implements ConfirmRentalMidConditionUseCase {

    private final TelemetryKafkaPort telemetryKafkaPort;

    /**
     * 대여 중간 상태 평가
     * <p>
     * 2. status 확인
     * 2-1. 만약 status false => return
     * 3. 대여 중간 확인 메세지 전송
     */
    @Override
    @Transactional(readOnly = true)
    public void execute(ConfirmRentalMidConditionCommand command) {

        if (!command.getStatus()) return;

        telemetryKafkaPort.publishRentalMidConditionSucceededMessage(
                PublishRentalMidConditionSucceededMessageInput.of(
                        command.getBikeId(),
                        command.getCoordinate()
                )
        );

        telemetryKafkaPort.publishTaskRentalMidConditionSucceededMessage(
                PublishTaskRentalMidConditionSucceededMessageInput.of(
                        command.getBikeId(),
                        command.getCoordinate()
                )
        );

        telemetryKafkaPort.publishRebalancingRentalMidConditionSucceededMessage(
                PublishRebalancingRentalMidConditionSucceededMessageInput.of(
                        command.getBikeId(),
                        command.getCoordinate()
                )
        );
    }
}
