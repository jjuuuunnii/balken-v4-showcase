package com.balkensharing.renewalmqttv3.bikemessage.adapter.in.integrationevent;

import com.balkensharing.renewalmqttv3.bikemessage.adapter.in.integrationevent.dto.PublishBikeCustomBeepSoundRequestDto;
import com.balkensharing.renewalmqttv3.bikemessage.adapter.in.integrationevent.dto.PublishBikeLightOnOffRequestDto;
import com.balkensharing.renewalmqttv3.bikemessage.adapter.in.integrationevent.dto.PublishLockCommandRequestDto;
import com.balkensharing.renewalmqttv3.bikemessage.adapter.in.integrationevent.dto.PublishMotorLockCommandRequestDto;
import com.balkensharing.renewalmqttv3.bikemessage.adapter.in.integrationevent.dto.PublishMotorUnlockCommandRequestDto;
import com.balkensharing.renewalmqttv3.bikemessage.adapter.in.integrationevent.dto.PublishRequestedLocationRequestDto;
import com.balkensharing.renewalmqttv3.bikemessage.adapter.in.integrationevent.dto.PublishRequestedTaskLocationRequestDto;
import com.balkensharing.renewalmqttv3.bikemessage.adapter.in.integrationevent.dto.PublishTempLockRequestDto;
import com.balkensharing.renewalmqttv3.bikemessage.adapter.in.integrationevent.dto.PublishTempUnlockRequestDto;
import com.balkensharing.renewalmqttv3.bikemessage.adapter.in.integrationevent.dto.PublishUnlockCommandRequestDto;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.command.PublishBikeCustomBeepCommand;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.command.PublishBikeLightOnOffCommand;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.command.PublishLockCommand;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.command.PublishMotorLockCommand;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.command.PublishMotorUnlockCommand;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.command.PublishRequestedLocationCommand;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.command.PublishTempLockCommand;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.command.PublishTempUnlockCommand;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.command.PublishUnlockCommand;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.usecase.PublishBikeCustomBeepSoundUseCase;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.usecase.PublishBikeLightOnOffUseCase;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.usecase.PublishLockUseCase;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.usecase.PublishMotorLockUseCase;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.usecase.PublishMotorUnlockUseCase;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.usecase.PublishRequestedLocationUseCase;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.usecase.PublishTempLockUseCase;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.usecase.PublishTempUnlockUseCase;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.usecase.PublishUnlockUseCase;
import com.balkensharing.renewalmqttv3.common.annotation.IntegrationEventHandler;
import com.balkensharing.renewalmqttv3.common.annotation.IntegrationEventInboundAdapter;
import com.balkensharing.renewalmqttv3.common.integration.integrationevent.EIntegrationEventType;
import com.balkensharing.renewalmqttv3.common.integration.integrationevent.IntegrationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@IntegrationEventInboundAdapter
public class BikeMessageIntegrationEventInboundAdapter {

    private final PublishUnlockUseCase publishUnlockUseCase;
    private final PublishLockUseCase publishLockUseCase;
    private final PublishTempUnlockUseCase publishTempUnlockUseCase;
    private final PublishTempLockUseCase publishTempLockUseCase;
    private final PublishRequestedLocationUseCase publishRequestedLocationUseCase;
    private final PublishMotorUnlockUseCase publishMotorUnlockUseCase;
    private final PublishMotorLockUseCase publishMotorLockUseCase;
    private final PublishBikeCustomBeepSoundUseCase publishBikeCustomBeepSoundUseCase;
    private final PublishBikeLightOnOffUseCase publishBikeLightOnOffUseCase;

    @SuppressWarnings("unused")
    @IntegrationEventHandler({
            EIntegrationEventType.BIKE_RENTAL_STARTED,
            EIntegrationEventType.BIKE_POWER_ON,
            EIntegrationEventType.BIKE_TASK_RENTAL_STARTED,
            EIntegrationEventType.BIKE_REBALANCING_RENTAL_STARTED
    })
    public void onUnlockCommand(IntegrationEvent<?> event) {
        PublishUnlockCommandRequestDto dto =
                event.convertPayloadTo(PublishUnlockCommandRequestDto.class);

        publishUnlockUseCase.execute(
                PublishUnlockCommand.of(dto.bikeId())
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler({
            EIntegrationEventType.BIKE_RETURN_STARTED,
            EIntegrationEventType.BIKE_POWER_OFF,
            EIntegrationEventType.BIKE_SECURE_LOCK,
            EIntegrationEventType.BIKE_TASK_RETURN_STARTED,
            EIntegrationEventType.BIKE_REBALANCING_RETURN_STARTED
    })
    public void onLockCommand(IntegrationEvent<?> event) {
        PublishLockCommandRequestDto dto =
                event.convertPayloadTo(PublishLockCommandRequestDto.class);

        publishLockUseCase.execute(
                PublishLockCommand.of(dto.bikeId())
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler({
            EIntegrationEventType.BIKE_TEMP_LOCK_STARTED,
            EIntegrationEventType.BIKE_TEMP_LOCK
    })
    public void onTempLockCommand(IntegrationEvent<?> event) {
        PublishTempLockRequestDto dto =
                event.convertPayloadTo(PublishTempLockRequestDto.class);

        publishTempLockUseCase.execute(
                PublishTempLockCommand.of(dto.bikeId())
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler({
            EIntegrationEventType.BIKE_TEMP_UNLOCK_STARTED,
            EIntegrationEventType.BIKE_TEMP_UNLOCK
    })
    public void onTempUnlockCommand(IntegrationEvent<?> event) {
        PublishTempUnlockRequestDto dto =
                event.convertPayloadTo(PublishTempUnlockRequestDto.class);

        publishTempUnlockUseCase.execute(
                PublishTempUnlockCommand.of(dto.bikeId())
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.BIKE_REQUESTED_LOCATION_REQUEST)
    public void onRequestedLocation(IntegrationEvent<?> event) {
        PublishRequestedLocationRequestDto dto =
                event.convertPayloadTo(PublishRequestedLocationRequestDto.class);

        publishRequestedLocationUseCase.execute(
                PublishRequestedLocationCommand.of(dto.bikeId())
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.BIKE_REQUESTED_TASK_LOCATION_REQUEST)
    public void onTaskRequestedLocation(IntegrationEvent<?> event) {
        PublishRequestedTaskLocationRequestDto dto =
                event.convertPayloadTo(PublishRequestedTaskLocationRequestDto.class);

        publishRequestedLocationUseCase.execute(
                PublishRequestedLocationCommand.of(dto.bikeId())
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.BIKE_MOTOR_LOCK)
    public void onMotorLock(IntegrationEvent<?> event) {
        PublishMotorLockCommandRequestDto dto =
                event.convertPayloadTo(PublishMotorLockCommandRequestDto.class);

        publishMotorLockUseCase.execute(
                PublishMotorLockCommand.of(dto.bikeId())
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.BIKE_MOTOR_UNLOCK)
    public void onMotorUnlock(IntegrationEvent<?> event) {
        PublishMotorUnlockCommandRequestDto dto =
                event.convertPayloadTo(PublishMotorUnlockCommandRequestDto.class);

        publishMotorUnlockUseCase.execute(
                PublishMotorUnlockCommand.of(dto.bikeId())
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.BIKE_CUSTOM_BEEP_SOUND)
    public void onCustomBeepSound(IntegrationEvent<?> event) {
        PublishBikeCustomBeepSoundRequestDto dto =
                event.convertPayloadTo(PublishBikeCustomBeepSoundRequestDto.class);

        publishBikeCustomBeepSoundUseCase.execute(
                PublishBikeCustomBeepCommand.of(dto.bikeId())
        );
    }

    @SuppressWarnings("unused")
    @IntegrationEventHandler(EIntegrationEventType.BIKE_LIGHT_ON_OFF_REQUEST)
    public void onBikeLightOnOff(IntegrationEvent<?> event) {
        PublishBikeLightOnOffRequestDto dto =
                event.convertPayloadTo(PublishBikeLightOnOffRequestDto.class);

        publishBikeLightOnOffUseCase.execute(
                PublishBikeLightOnOffCommand.of(
                        dto.bikeId(),
                        dto.lightOn()
                )
        );
    }
}
