package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.in.integrationevent;

import com.balkensharing.renewalbalkenv3.common.annotation.bean.IntegrationEventHandler;
import com.balkensharing.renewalbalkenv3.common.annotation.bean.IntegrationEventInboundAdapter;
import com.balkensharing.renewalbalkenv3.common.integration.integrationevent.EIntegrationEventType;
import com.balkensharing.renewalbalkenv3.common.integration.integrationevent.IntegrationEvent;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.in.integrationevent.dto.CalculateExpectedAmountRequestDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.in.integrationevent.dto.ProcessRentalMidConditionFailureRequestDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.in.integrationevent.dto.ProcessRentalMidConditionSucceededRequestDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.in.integrationevent.dto.ProcessReturnMidConditionFailureRequestDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.in.integrationevent.dto.ProcessReturnMidConditionSucceededRequestDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.in.integrationevent.dto.ProcessTempLockMidConditionFailureRequestDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.in.integrationevent.dto.ProcessTempLockMidConditionSucceededRequestDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.in.integrationevent.dto.ProcessTempUnlockMidConditionFailureRequestDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.in.integrationevent.dto.ProcessTempUnlockMidConditionSucceededRequestDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.command.ProcessRentalMidConditionFailureCommand;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.command.ProcessRentalMidConditionSucceededCommand;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.command.ProcessReturnMidConditionFailureCommand;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.command.ProcessReturnMidConditionSucceededCommand;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.command.ProcessUserTempLockMidConditionFailureCommand;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.command.ProcessUserTempLockMidConditionSucceededCommand;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.command.ProcessUserTempUnlockMidConditionFailureCommand;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.command.ProcessUserTempUnlockMidConditionSucceededCommand;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.query.CalculateExpectedAmountQuery;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.CalculateExpectedAmountUseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.ProcessRentalMidConditionFailureUseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.ProcessRentalMidConditionSucceededUseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.ProcessReturnMidConditionFailureUseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.ProcessReturnMidConditionSucceededUseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.ProcessUserTempLockMidConditionFailureUseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.ProcessUserTempLockMidConditionSucceededUseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.ProcessUserTempUnlockMidConditionFailureUseCase;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.in.usecase.ProcessUserTempUnlockMidConditionSucceededUseCase;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@IntegrationEventInboundAdapter
public class RentalSessionIntegrationEventInboundAdapter {

    private final ProcessRentalMidConditionFailureUseCase processRentalMidConditionFailureUseCase;
    private final ProcessRentalMidConditionSucceededUseCase processRentalMidConditionSucceededUseCase;
    private final ProcessUserTempLockMidConditionFailureUseCase processUserTempLockMidConditionFailureUseCase;
    private final ProcessUserTempLockMidConditionSucceededUseCase processUserTempLockMidConditionSucceededUseCase;
    private final ProcessUserTempUnlockMidConditionFailureUseCase processUserTempUnlockMidConditionFailureUseCase;
    private final ProcessUserTempUnlockMidConditionSucceededUseCase processUserTempUnlockMidConditionSucceededUseCase;
    private final ProcessReturnMidConditionFailureUseCase processReturnMidConditionFailureUseCase;
    private final ProcessReturnMidConditionSucceededUseCase processReturnMidConditionSucceededUseCase;
    private final CalculateExpectedAmountUseCase calculateExpectedAmountUseCase;

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.BIKE_RENTAL_MID_CONDITION_FAILED)
    public void onRentalMidConditionFailed(IntegrationEvent<?> event) {
        ProcessRentalMidConditionFailureRequestDto dto = event.convertPayloadTo(ProcessRentalMidConditionFailureRequestDto.class);
        processRentalMidConditionFailureUseCase.execute(
                ProcessRentalMidConditionFailureCommand.of(dto.bikeId())
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.BIKE_RENTAL_MID_CONDITION_SUCCEEDED)
    public void onRentalMidConditionSucceeded(IntegrationEvent<?> event) {
        ProcessRentalMidConditionSucceededRequestDto dto = event.convertPayloadTo(ProcessRentalMidConditionSucceededRequestDto.class);
        processRentalMidConditionSucceededUseCase.execute(
                ProcessRentalMidConditionSucceededCommand.of(dto.bikeId(), dto.coordinate())
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.BIKE_TEMP_LOCK_MID_CONDITION_FAILED)
    public void onTempLockMidConditionFailed(IntegrationEvent<?> event) {
        ProcessTempLockMidConditionFailureRequestDto dto = event.convertPayloadTo(ProcessTempLockMidConditionFailureRequestDto.class);
        processUserTempLockMidConditionFailureUseCase.execute(
                ProcessUserTempLockMidConditionFailureCommand.of(dto.bikeId(), dto.accountId())
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.BIKE_TEMP_LOCK_MID_CONDITION_SUCCEEDED)
    public void onTempLockMidConditionSucceeded(IntegrationEvent<?> event) {
        ProcessTempLockMidConditionSucceededRequestDto dto = event.convertPayloadTo(ProcessTempLockMidConditionSucceededRequestDto.class);
        processUserTempLockMidConditionSucceededUseCase.execute(
                ProcessUserTempLockMidConditionSucceededCommand.of(dto.bikeId(), dto.coordinate())
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.BIKE_TEMP_UNLOCK_MID_CONDITION_FAILED)
    public void onTempUnlockMidConditionFailed(IntegrationEvent<?> event) {
        ProcessTempUnlockMidConditionFailureRequestDto dto = event.convertPayloadTo(ProcessTempUnlockMidConditionFailureRequestDto.class);
        processUserTempUnlockMidConditionFailureUseCase.execute(
                ProcessUserTempUnlockMidConditionFailureCommand.of(dto.bikeId(), dto.accountId())
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.BIKE_TEMP_UNLOCK_MID_CONDITION_SUCCEEDED)
    public void onTempUnlockMidConditionSucceeded(IntegrationEvent<?> event) {
        ProcessTempUnlockMidConditionSucceededRequestDto dto = event.convertPayloadTo(ProcessTempUnlockMidConditionSucceededRequestDto.class);
        processUserTempUnlockMidConditionSucceededUseCase.execute(
                ProcessUserTempUnlockMidConditionSucceededCommand.of(dto.bikeId(), dto.coordinate())
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.BIKE_RETURN_MID_CONDITION_FAILED)
    public void onReturnMidConditionFailed(IntegrationEvent<?> event) {
        ProcessReturnMidConditionFailureRequestDto dto = event.convertPayloadTo(ProcessReturnMidConditionFailureRequestDto.class);

        processReturnMidConditionFailureUseCase.execute(
                ProcessReturnMidConditionFailureCommand.of(dto.bikeId(), dto.accountId())
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.BIKE_RETURN_MID_CONDITION_SUCCEEDED)
    public void onReturnMidConditionSucceeded(IntegrationEvent<?> event) {
        ProcessReturnMidConditionSucceededRequestDto dto = event.convertPayloadTo(ProcessReturnMidConditionSucceededRequestDto.class);

        processReturnMidConditionSucceededUseCase.execute(
                ProcessReturnMidConditionSucceededCommand.of(dto.bikeId(), dto.coordinate())
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.CALCULATE_EXPECTED_AMOUNT_REQUEST)
    public void onCalculateExpectedAmount(IntegrationEvent<?> event) {
        CalculateExpectedAmountRequestDto dto = event.convertPayloadTo(CalculateExpectedAmountRequestDto.class);

        calculateExpectedAmountUseCase.execute(
                CalculateExpectedAmountQuery.of(dto.renterAccountId())
        );
    }
}
