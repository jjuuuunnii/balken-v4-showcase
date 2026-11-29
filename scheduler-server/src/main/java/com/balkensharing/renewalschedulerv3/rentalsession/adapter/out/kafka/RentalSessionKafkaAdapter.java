package com.balkensharing.renewalschedulerv3.rentalsession.adapter.out.kafka;

import com.balkensharing.renewalschedulerv3.common.constants.KafkaTopicConstants;
import com.balkensharing.renewalschedulerv3.common.integration.integrationevent.EIntegrationEventType;
import com.balkensharing.renewalschedulerv3.common.integration.integrationevent.IntegrationEvent;
import com.balkensharing.renewalschedulerv3.common.util.JsonParseUtil;
import com.balkensharing.renewalschedulerv3.rentalsession.adapter.out.kafka.dto.request.PublishBikeRequestedLocationMessageDto;
import com.balkensharing.renewalschedulerv3.rentalsession.adapter.out.kafka.dto.request.PublishCalculateExpectedAmountMessageDto;
import com.balkensharing.renewalschedulerv3.rentalsession.adapter.out.kafka.dto.request.PublishRentalMidConditionFailureMessageDto;
import com.balkensharing.renewalschedulerv3.rentalsession.adapter.out.kafka.dto.request.PublishReturnMidConditionFailureMessageDto;
import com.balkensharing.renewalschedulerv3.rentalsession.adapter.out.kafka.dto.request.PublishTempLockMidConditionFailureMessageDto;
import com.balkensharing.renewalschedulerv3.rentalsession.adapter.out.kafka.dto.request.PublishTempUnlockMidConditionFailureMessageDto;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.PublishKafkaMessagePort;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.PublishBikeRequestedLocationInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.PublishCalculateExpectedAmountInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.PublishRentalMidConditionFailureInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.PublishReturnMidConditionFailureInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.PublishTempLockMidConditionFailureInput;
import com.balkensharing.renewalschedulerv3.rentalsession.application.port.out.input.PublishTempUnlockMidConditionFailureInput;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RentalSessionKafkaAdapter implements PublishKafkaMessagePort {

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Async
    @Override
    public void publishRentalMidConditionFailure(PublishRentalMidConditionFailureInput input) {
        publishToMain(
                EIntegrationEventType.BIKE_RENTAL_MID_CONDITION_FAILED,
                PublishRentalMidConditionFailureMessageDto.from(input)
        );
    }

    @Async
    @Override
    public void publishBikeRequestedLocation(PublishBikeRequestedLocationInput input) {
        publishToMqtt(
                EIntegrationEventType.BIKE_REQUESTED_LOCATION_REQUEST,
                PublishBikeRequestedLocationMessageDto.from(input)
        );
    }

    @Async
    @Override
    public void publishTempLockMidConditionFailure(PublishTempLockMidConditionFailureInput input) {
        publishToMain(
                EIntegrationEventType.BIKE_TEMP_LOCK_MID_CONDITION_FAILED,
                PublishTempLockMidConditionFailureMessageDto.from(input)
        );
    }

    @Async
    @Override
    public void publishTempUnlockMidConditionFailure(PublishTempUnlockMidConditionFailureInput input) {
        publishToMain(
                EIntegrationEventType.BIKE_TEMP_UNLOCK_MID_CONDITION_FAILED,
                PublishTempUnlockMidConditionFailureMessageDto.from(input)
        );
    }

    @Async
    @Override
    public void publishReturnMidConditionFailure(PublishReturnMidConditionFailureInput input) {
        publishToMain(
                EIntegrationEventType.BIKE_RETURN_MID_CONDITION_FAILED,
                PublishReturnMidConditionFailureMessageDto.from(input)
        );
    }

    @Async
    @Override
    public void publishCalculateExpectedAmount(PublishCalculateExpectedAmountInput input) {
        publishToMain(
                EIntegrationEventType.CALCULATE_EXPECTED_AMOUNT_REQUEST,
                PublishCalculateExpectedAmountMessageDto.from(input)
        );
    }

    /**
     * ============================= PRIVATE METHODS =============================
     */
    private <T> void publishToMain(EIntegrationEventType eventType, T payload) {
        publishEvent(KafkaTopicConstants.MAIN_TOPIC, eventType, payload);
    }

    @SuppressWarnings("SameParameterValue")
    private <T> void publishToMqtt(EIntegrationEventType eventType, T payload) {
        publishEvent(KafkaTopicConstants.MQTT_TOPIC, eventType, payload);
    }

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
