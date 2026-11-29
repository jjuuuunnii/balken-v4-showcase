package com.balkensharing.renewalschedulerv3.rentalsession.adapter.in.integrationevent;

import com.balkensharing.renewalschedulerv3.common.annotation.IntegrationEventHandler;
import com.balkensharing.renewalschedulerv3.common.annotation.IntegrationEventInboundAdapter;
import com.balkensharing.renewalschedulerv3.common.integration.integrationevent.EIntegrationEventType;
import com.balkensharing.renewalschedulerv3.common.integration.integrationevent.IntegrationEvent;
import com.balkensharing.renewalschedulerv3.rentalsession.adapter.in.integrationevent.dto.request.HandleRentalSucceededRequestDto;
import com.balkensharing.renewalschedulerv3.rentalsession.adapter.in.integrationevent.dto.request.HandleReturnSucceededRequestDto;
import com.balkensharing.renewalschedulerv3.rentalsession.adapter.in.integrationevent.dto.request.HandleTempLockSucceededRequestDto;
import com.balkensharing.renewalschedulerv3.rentalsession.adapter.in.integrationevent.dto.request.HandleTempUnlockSucceededRequestDto;
import com.balkensharing.renewalschedulerv3.rentalsession.adapter.in.integrationevent.dto.request.RegisterRentalMidConditionFailureRequestDto;
import com.balkensharing.renewalschedulerv3.rentalsession.adapter.in.integrationevent.dto.request.RegisterReturnMidConditionFailureRequestDto;
import com.balkensharing.renewalschedulerv3.rentalsession.adapter.in.integrationevent.dto.request.RegisterTempLockMidConditionFailureRequestDto;
import com.balkensharing.renewalschedulerv3.rentalsession.adapter.in.integrationevent.dto.request.RegisterTempUnlockMidConditionFailureRequestDto;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.command.HandleRentalSucceededCommand;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.command.HandleReturnSucceededCommand;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.command.HandleTempLockSucceededCommand;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.command.HandleTempUnlockSucceededCommand;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.command.RegisterRentalMidConditionFailureCommand;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.command.RegisterReturnMidConditionFailureCommand;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.command.RegisterTempLockMidConditionFailureCommand;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.command.RegisterTempUnlockMidConditionFailureCommand;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.usecase.HandleRentalSucceededUseCase;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.usecase.HandleReturnSucceededUseCase;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.usecase.HandleTempLockSucceededUseCase;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.usecase.HandleTempUnlockSucceededUseCase;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.usecase.RegisterRentalMidConditionFailureUseCase;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.usecase.RegisterReturnMidConditionFailureUseCase;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.usecase.RegisterTempLockMidConditionFailureUseCase;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.in.usecase.RegisterTempUnlockMidConditionFailureUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@IntegrationEventInboundAdapter
public class RentalSessionIntegrationEventInboundAdapter {

    private final RegisterRentalMidConditionFailureUseCase registerRentalMidConditionFailureUseCase;
    private final HandleRentalSucceededUseCase handleRentalSucceededUseCase;
    private final RegisterTempLockMidConditionFailureUseCase registerTempLockMidConditionFailureUseCase;
    private final HandleTempLockSucceededUseCase handleTempLockSucceededUseCase;
    private final RegisterTempUnlockMidConditionFailureUseCase registerTempUnlockMidConditionFailureUseCase;
    private final HandleTempUnlockSucceededUseCase handleTempUnlockSucceededUseCase;
    private final RegisterReturnMidConditionFailureUseCase registerReturnMidConditionFailureUseCase;
    private final HandleReturnSucceededUseCase handleReturnSucceededUseCase;

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.BIKE_RENTAL_STARTED)
    public void onRentalStarted(IntegrationEvent<?> event) {
        RegisterRentalMidConditionFailureRequestDto dto =
                event.convertPayloadTo(RegisterRentalMidConditionFailureRequestDto.class);

        registerRentalMidConditionFailureUseCase.execute(
                RegisterRentalMidConditionFailureCommand.of(dto.bikeId())
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.RENTAL_SUCCEEDED)
    public void onRentalSucceeded(IntegrationEvent<?> event) {
        HandleRentalSucceededRequestDto dto =
                event.convertPayloadTo(HandleRentalSucceededRequestDto.class);

        handleRentalSucceededUseCase.execute(
                HandleRentalSucceededCommand.of(
                        dto.bikeId(),
                        dto.accountId(),
                        dto.rentedByUser()
                )
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.BIKE_TEMP_LOCK_STARTED)
    public void onTempLockStarted(IntegrationEvent<?> event) {
        RegisterTempLockMidConditionFailureRequestDto dto =
                event.convertPayloadTo(RegisterTempLockMidConditionFailureRequestDto.class);

        registerTempLockMidConditionFailureUseCase.execute(
                RegisterTempLockMidConditionFailureCommand.of(
                        dto.bikeId(),
                        dto.accountId()
                )
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.TEMP_LOCK_SUCCEEDED)
    public void onTempLockSucceeded(IntegrationEvent<?> event) {
        HandleTempLockSucceededRequestDto dto =
                event.convertPayloadTo(HandleTempLockSucceededRequestDto.class);

        handleTempLockSucceededUseCase.execute(
                HandleTempLockSucceededCommand.of(dto.bikeId())
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.BIKE_TEMP_UNLOCK_STARTED)
    public void onTempUnlockStarted(IntegrationEvent<?> event) {
        RegisterTempUnlockMidConditionFailureRequestDto dto =
                event.convertPayloadTo(RegisterTempUnlockMidConditionFailureRequestDto.class);

        registerTempUnlockMidConditionFailureUseCase.execute(
                RegisterTempUnlockMidConditionFailureCommand.of(
                        dto.bikeId(),
                        dto.accountId()
                )
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.TEMP_UNLOCK_SUCCEEDED)
    public void onTempUnlockSucceeded(IntegrationEvent<?> event) {
        HandleTempUnlockSucceededRequestDto dto =
                event.convertPayloadTo(HandleTempUnlockSucceededRequestDto.class);

        handleTempUnlockSucceededUseCase.execute(
                HandleTempUnlockSucceededCommand.of(dto.bikeId())
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.BIKE_RETURN_STARTED)
    public void onReturnStarted(IntegrationEvent<?> event) {
        RegisterReturnMidConditionFailureRequestDto dto =
                event.convertPayloadTo(RegisterReturnMidConditionFailureRequestDto.class);

        registerReturnMidConditionFailureUseCase.execute(
                RegisterReturnMidConditionFailureCommand.of(
                        dto.bikeId(),
                        dto.accountId()
                )
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.RETURN_SUCCEEDED)
    public void onReturnSucceeded(IntegrationEvent<?> event) {
        HandleReturnSucceededRequestDto dto =
                event.convertPayloadTo(HandleReturnSucceededRequestDto.class);

        handleReturnSucceededUseCase.execute(
                HandleReturnSucceededCommand.of(
                        dto.bikeId(),
                        dto.rentedByUser()
                )
        );
    }
}
