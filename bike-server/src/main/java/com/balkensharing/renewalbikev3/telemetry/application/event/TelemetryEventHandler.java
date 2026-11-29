package com.balkensharing.renewalbikev3.telemetry.application.event;

import com.balkensharing.renewalbikev3.common.domain.event.CrashDetectedEvent;
import com.balkensharing.renewalbikev3.common.domain.event.PeriodicBatteryEvent;
import com.balkensharing.renewalbikev3.common.domain.event.PeriodicLocationEvent;
import com.balkensharing.renewalbikev3.common.domain.event.RentalEvent;
import com.balkensharing.renewalbikev3.common.domain.event.RequestedLocationEvent;
import com.balkensharing.renewalbikev3.common.domain.event.ReturnEvent;
import com.balkensharing.renewalbikev3.common.domain.event.TempLockEvent;
import com.balkensharing.renewalbikev3.common.domain.event.TempUnlockEvent;
import com.balkensharing.renewalbikev3.telemetry.application.port.in.command.ConfirmCrashDetectedCommand;
import com.balkensharing.renewalbikev3.telemetry.application.port.in.command.ConfirmPeriodicBatteryCommand;
import com.balkensharing.renewalbikev3.telemetry.application.port.in.command.ConfirmPeriodicLocationCommand;
import com.balkensharing.renewalbikev3.telemetry.application.port.in.command.ConfirmRentalMidConditionCommand;
import com.balkensharing.renewalbikev3.telemetry.application.port.in.command.ConfirmRequestedLocationCommand;
import com.balkensharing.renewalbikev3.telemetry.application.port.in.command.ConfirmReturnMidConditionCommand;
import com.balkensharing.renewalbikev3.telemetry.application.port.in.command.ConfirmTempLockMidConditionCommand;
import com.balkensharing.renewalbikev3.telemetry.application.port.in.command.ConfirmTempUnlockMidConditionCommand;
import com.balkensharing.renewalbikev3.telemetry.application.port.in.usecase.ConfirmCrashDetectedUseCase;
import com.balkensharing.renewalbikev3.telemetry.application.port.in.usecase.ConfirmPeriodicBatteryUseCase;
import com.balkensharing.renewalbikev3.telemetry.application.port.in.usecase.ConfirmPeriodicLocationUseCase;
import com.balkensharing.renewalbikev3.telemetry.application.port.in.usecase.ConfirmRentalMidConditionUseCase;
import com.balkensharing.renewalbikev3.telemetry.application.port.in.usecase.ConfirmRequestedLocationUseCase;
import com.balkensharing.renewalbikev3.telemetry.application.port.in.usecase.ConfirmReturnMidConditionUseCase;
import com.balkensharing.renewalbikev3.telemetry.application.port.in.usecase.ConfirmTempLockMidConditionUseCase;
import com.balkensharing.renewalbikev3.telemetry.application.port.in.usecase.ConfirmTempUnlockMidConditionUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TelemetryEventHandler {

    private final ConfirmRentalMidConditionUseCase confirmRentalMidConditionUseCase;
    private final ConfirmRequestedLocationUseCase confirmRequestedLocationUseCase;
    private final ConfirmPeriodicLocationUseCase confirmPeriodicLocationUseCase;
    private final ConfirmTempLockMidConditionUseCase confirmTempLockMidConditionUseCase;
    private final ConfirmTempUnlockMidConditionUseCase confirmTempUnlockMidConditionUseCase;
    private final ConfirmPeriodicBatteryUseCase confirmPeriodicBatteryUseCase;
    private final ConfirmCrashDetectedUseCase confirmCrashDetectedUseCase;
    private final ConfirmReturnMidConditionUseCase confirmReturnMidConditionUseCase;

    @EventListener
    public void handleRentalEvent(RentalEvent event) {
        confirmRentalMidConditionUseCase.execute(
                ConfirmRentalMidConditionCommand.of(
                        event.getBikeId(),
                        event.getStatus(),
                        event.getCoordinate()
                )
        );
    }

    @EventListener
    public void handlePublishRequestedLocationEvent(RequestedLocationEvent event) {
        confirmRequestedLocationUseCase.execute(
                ConfirmRequestedLocationCommand.of(
                        event.getBikeId(),
                        event.getCoordinate()
                )
        );
    }

    @EventListener
    public void handlePublishPeriodicLocationEvent(PeriodicLocationEvent event) {
        confirmPeriodicLocationUseCase.execute(
                ConfirmPeriodicLocationCommand.of(
                        event.getBikeId(),
                        event.getCoordinate()
                )
        );
    }

    @EventListener
    public void handleEvaluateTempLockMidConditionEvent(TempLockEvent event) {
        confirmTempLockMidConditionUseCase.execute(
                ConfirmTempLockMidConditionCommand.of(
                        event.getBikeId(),
                        event.getCoordinate()
                )
        );
    }

    @EventListener
    public void handleEvaluateTempUnlockMidConditionEvent(TempUnlockEvent event) {
        confirmTempUnlockMidConditionUseCase.execute(
                ConfirmTempUnlockMidConditionCommand.of(
                        event.getBikeId(),
                        event.getCoordinate()
                )
        );
    }

    @EventListener
    public void handlePeriodicBatteryEvent(PeriodicBatteryEvent event) {
        confirmPeriodicBatteryUseCase.execute(
                ConfirmPeriodicBatteryCommand.of(
                        event.getBikeId(),
                        event.getBatteryLevel()
                )
        );
    }

    @EventListener
    public void handleCrashDetectedEvent(CrashDetectedEvent event) {
        confirmCrashDetectedUseCase.execute(
                ConfirmCrashDetectedCommand.of(
                        event.getBikeId()
                )
        );
    }

    @EventListener
    public void handleReturnEvent(ReturnEvent event) {
        confirmReturnMidConditionUseCase.execute(
                ConfirmReturnMidConditionCommand.of(
                        event.getBikeId(),
                        event.getCoordinate()
                )
        );
    }
}
