package com.balkensharing.renewalbikev3.telemetry.adapter.out.kafka;

import com.balkensharing.renewalbikev3.common.constant.KafkaTopicConstants;
import com.balkensharing.renewalbikev3.common.integration.integrationevent.EIntegrationEventType;
import com.balkensharing.renewalbikev3.common.integration.integrationevent.IntegrationEvent;
import com.balkensharing.renewalbikev3.common.utility.JsonParseUtil;
import com.balkensharing.renewalbikev3.telemetry.adapter.out.kafka.dto.PublishCrashDetectedMessageRequestDto;
import com.balkensharing.renewalbikev3.telemetry.adapter.out.kafka.dto.PublishPeriodicBatteryMessageRequestDto;
import com.balkensharing.renewalbikev3.telemetry.adapter.out.kafka.dto.PublishPeriodicLocationMessageRequestDto;
import com.balkensharing.renewalbikev3.telemetry.adapter.out.kafka.dto.PublishRebalancingRentalMidConditionSucceededMessageRequestDto;
import com.balkensharing.renewalbikev3.telemetry.adapter.out.kafka.dto.PublishRebalancingReturnMidConditionSucceededMessageRequestDto;
import com.balkensharing.renewalbikev3.telemetry.adapter.out.kafka.dto.PublishRentalMidConditionSucceededMessageRequestDto;
import com.balkensharing.renewalbikev3.telemetry.adapter.out.kafka.dto.PublishRequestedLocationMessageRequestDto;
import com.balkensharing.renewalbikev3.telemetry.adapter.out.kafka.dto.PublishReturnMidConditionSucceededMessageRequestDto;
import com.balkensharing.renewalbikev3.telemetry.adapter.out.kafka.dto.PublishTaskRentalMidConditionSucceededMessageRequestDto;
import com.balkensharing.renewalbikev3.telemetry.adapter.out.kafka.dto.PublishTaskReturnMidConditionSucceededMessageRequestDto;
import com.balkensharing.renewalbikev3.telemetry.adapter.out.kafka.dto.PublishTempLockMidConditionSucceededMessageRequestDto;
import com.balkensharing.renewalbikev3.telemetry.adapter.out.kafka.dto.PublishTempUnlockMidConditionSucceededMessageRequestDto;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.TelemetryKafkaPort;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishCrashDetectedMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishPeriodicBatteryMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishPeriodicLocationMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishRebalancingRentalMidConditionSucceededMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishRebalancingReturnMidConditionSucceededMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishRentalMidConditionSucceededMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishRequestedLocationMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishReturnMidConditionSucceededMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishTaskRentalMidConditionSucceededMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishTaskReturnMidConditionSucceededMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishTempLockMidConditionSucceededMessageInput;
import com.balkensharing.renewalbikev3.telemetry.application.port.out.input.PublishTempUnlockMidConditionSucceededMessageInput;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TelemetryKafkaAdapter implements TelemetryKafkaPort {

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Async
    @Override
    public void publishRentalMidConditionSucceededMessage(PublishRentalMidConditionSucceededMessageInput input) {
        publishToMain(EIntegrationEventType.BIKE_RENTAL_MID_CONDITION_SUCCEEDED,
                PublishRentalMidConditionSucceededMessageRequestDto.from(input));
    }

    @Async
    @Override
    public void publishTaskRentalMidConditionSucceededMessage(PublishTaskRentalMidConditionSucceededMessageInput input) {
        publishToMain(EIntegrationEventType.BIKE_TASK_RENTAL_MID_CONDITION_SUCCEEDED,
                PublishTaskRentalMidConditionSucceededMessageRequestDto.from(input));
    }

    @Async
    @Override
    public void publishRequestedLocationMessage(PublishRequestedLocationMessageInput input) {
        publishToMain(EIntegrationEventType.BIKE_REQUESTED_LOCATION,
                PublishRequestedLocationMessageRequestDto.from(input));
    }

    @Async
    @Override
    public void publishPeriodicLocationMessage(PublishPeriodicLocationMessageInput input) {
        publishToMain(EIntegrationEventType.BIKE_PERIODIC_LOCATION,
                PublishPeriodicLocationMessageRequestDto.from(input));
    }

    @Async
    @Override
    public void publishTempLockMidConditionSucceededMessage(PublishTempLockMidConditionSucceededMessageInput input) {
        publishToMain(EIntegrationEventType.BIKE_TEMP_LOCK_MID_CONDITION_SUCCEEDED,
                PublishTempLockMidConditionSucceededMessageRequestDto.from(input));
    }

    @Async
    @Override
    public void publishTempUnlockMidConditionSucceededMessage(PublishTempUnlockMidConditionSucceededMessageInput input) {
        publishToMain(EIntegrationEventType.BIKE_TEMP_UNLOCK_MID_CONDITION_SUCCEEDED,
                PublishTempUnlockMidConditionSucceededMessageRequestDto.from(input));
    }

    @Async
    @Override
    public void publishPeriodicBatteryMessage(PublishPeriodicBatteryMessageInput input) {
        publishToMain(EIntegrationEventType.BIKE_PERIODIC_BATTERY,
                PublishPeriodicBatteryMessageRequestDto.from(input));
    }

    @Async
    @Override
    public void publishCrashDetectedMessage(PublishCrashDetectedMessageInput input) {
        publishToMain(EIntegrationEventType.BIKE_CRASH_DETECTED,
                PublishCrashDetectedMessageRequestDto.from(input));
    }

    @Async
    @Override
    public void publishReturnMidConditionSucceededMessage(PublishReturnMidConditionSucceededMessageInput input) {
        publishToMain(EIntegrationEventType.BIKE_RETURN_MID_CONDITION_SUCCEEDED,
                PublishReturnMidConditionSucceededMessageRequestDto.from(input));
    }

    @Async
    @Override
    public void publishTaskReturnMidConditionSucceededMessage(PublishTaskReturnMidConditionSucceededMessageInput input) {
        publishToMain(EIntegrationEventType.BIKE_TASK_RETURN_MID_CONDITION_SUCCEEDED,
                PublishTaskReturnMidConditionSucceededMessageRequestDto.from(input));
    }

    @Async
    @Override
    public void publishRebalancingRentalMidConditionSucceededMessage(PublishRebalancingRentalMidConditionSucceededMessageInput input) {
        publishToMain(EIntegrationEventType.BIKE_REBALANCING_RENTAL_MID_CONDITION_SUCCEEDED,
                PublishRebalancingRentalMidConditionSucceededMessageRequestDto.from(input));
    }

    @Async
    @Override
    public void publishRebalancingReturnMidConditionSucceededMessage(PublishRebalancingReturnMidConditionSucceededMessageInput input) {
        publishToMain(EIntegrationEventType.BIKE_REBALANCING_RETURN_MID_CONDITION_SUCCEEDED,
                PublishRebalancingReturnMidConditionSucceededMessageRequestDto.from(input));
    }

    /**
     * ============================= PRIVATE METHODS =============================
     */
    private <T> void publishToMain(EIntegrationEventType eventType, T payload) {
        publishEvent(KafkaTopicConstants.MAIN_TOPIC, eventType, payload);
    }

    @SuppressWarnings("SameParameterValue")
    private <T> void publishEvent(String topic, EIntegrationEventType eventType, T payload) {
        IntegrationEvent<T> event = IntegrationEvent.of(eventType, payload);
        String value = JsonParseUtil.convertFromObjectToJson(event);

        kafkaTemplate.send(topic, value)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("[Kafka] 통합 이벤트 전송 실패: topic={}, eventType={}, payload={}",
                                topic, eventType, value, ex);
                    }
                });
    }
}
