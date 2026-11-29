package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.kafka;

import com.balkensharing.renewalbalkenv3.common.constant.KafkaTopicConstants;
import com.balkensharing.renewalbalkenv3.common.integration.integrationevent.EIntegrationEventType;
import com.balkensharing.renewalbalkenv3.common.integration.integrationevent.IntegrationEvent;
import com.balkensharing.renewalbalkenv3.common.utility.JsonParseUtil;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.kafka.dto.PublishBikeLightOnOffMessageDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.kafka.dto.PublishBikeZoneStatusUpdatedMessageDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.kafka.dto.PublishCustomBeepSoundMessageDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.kafka.dto.PublishExpectedAmountRequestDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.kafka.dto.PublishFailedMessageDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.kafka.dto.PublishRentalRequestMessageDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.kafka.dto.PublishRentalSucceededMessageDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.kafka.dto.PublishReturnRequestMessageDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.kafka.dto.PublishReturnSucceededMessageDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.kafka.dto.PublishSecureLockRequestMessageDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.kafka.dto.PublishTempLockRequestMessageDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.kafka.dto.PublishTempLockSucceededMessageDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.kafka.dto.PublishTempUnlockRequestMessageDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.kafka.dto.PublishTempUnlockSucceededMessageDto;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.RentalSessionKafkaPort;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.LinkBikeToSessionInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishBikeZoneStatusUpdatedInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishCustomBeepSoundInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishExpectedAmountInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishFailedMessageInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishLightOnOffRequestInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishRentalRequestInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishRentalSucceededInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishReturnRequestInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishReturnSucceededInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishSecureLockRequestInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishTempLockRequestInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishTempLockSucceededInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishTempUnlockRequestInput;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.input.PublishTempUnlockSucceededInput;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RentalSessionKafkaOutboundAdapter implements RentalSessionKafkaPort {

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Async
    @Override
    public void publishBikeRentalRequest(PublishRentalRequestInput input) {
        publishToScheduler(EIntegrationEventType.BIKE_RENTAL_STARTED, PublishRentalRequestMessageDto.from(input));
        publishToMqtt(EIntegrationEventType.BIKE_RENTAL_STARTED, PublishRentalRequestMessageDto.from(input));
    }

    @Override
    public void publishBikeReturnRequest(PublishReturnRequestInput input) {
        publishToScheduler(EIntegrationEventType.BIKE_RETURN_STARTED, PublishReturnRequestMessageDto.from(input));
        publishToMqtt(EIntegrationEventType.BIKE_RETURN_STARTED, PublishReturnRequestMessageDto.from(input));
    }

    @Override
    public void publishBikeTempLockRequest(PublishTempLockRequestInput input) {
        publishToScheduler(EIntegrationEventType.BIKE_TEMP_LOCK_STARTED, PublishTempLockRequestMessageDto.from(input));
        publishToMqtt(EIntegrationEventType.BIKE_TEMP_LOCK_STARTED, PublishTempLockRequestMessageDto.from(input));
    }

    @Override
    public void publishBikeTempUnlockRequest(PublishTempUnlockRequestInput input) {
        publishToScheduler(EIntegrationEventType.BIKE_TEMP_UNLOCK_STARTED, PublishTempUnlockRequestMessageDto.from(input));
        publishToMqtt(EIntegrationEventType.BIKE_TEMP_UNLOCK_STARTED, PublishTempUnlockRequestMessageDto.from(input));
    }

    @Override
    public void publishSecureLockRequest(PublishSecureLockRequestInput input) {
        publishToMqtt(EIntegrationEventType.BIKE_SECURE_LOCK, PublishSecureLockRequestMessageDto.from(input));
    }

    @Override
    public void publishCustomBeepSound(PublishCustomBeepSoundInput input) {
        publishToMqtt(EIntegrationEventType.BIKE_CUSTOM_BEEP_SOUND, PublishCustomBeepSoundMessageDto.from(input));
    }

    @Override
    public void publishBikeLightOnOffRequest(PublishLightOnOffRequestInput input) {
        publishToMqtt(EIntegrationEventType.BIKE_LIGHT_ON_OFF_REQUEST, PublishBikeLightOnOffMessageDto.from(input));
    }

    @Override
    public void publishBikeRentalSucceeded(PublishRentalSucceededInput input) {
        publishToScheduler(EIntegrationEventType.RENTAL_SUCCEEDED, PublishRentalSucceededMessageDto.from(input));
        publishToSocket(EIntegrationEventType.RENTAL_SUCCEEDED, PublishRentalSucceededMessageDto.from(input), input.getAccountId());
    }

    @Override
    public void publishBikeTempLockSucceeded(PublishTempLockSucceededInput input) {
        publishToScheduler(EIntegrationEventType.TEMP_LOCK_SUCCEEDED, PublishTempLockSucceededMessageDto.from(input));
        publishToSocket(EIntegrationEventType.TEMP_LOCK_SUCCEEDED, PublishTempLockSucceededMessageDto.from(input), input.getAccountId());
    }

    @Override
    public void publishBikeTempUnlockSucceeded(PublishTempUnlockSucceededInput input) {
        publishToScheduler(EIntegrationEventType.TEMP_UNLOCK_SUCCEEDED, PublishTempUnlockSucceededMessageDto.from(input));
        publishToSocket(EIntegrationEventType.TEMP_UNLOCK_SUCCEEDED, PublishTempUnlockSucceededMessageDto.from(input), input.getAccountId());
    }

    @Override
    public void publishBikeReturnSucceeded(PublishReturnSucceededInput input) {
        publishToScheduler(EIntegrationEventType.RETURN_SUCCEEDED, PublishReturnSucceededMessageDto.from(input));
        publishToSocket(EIntegrationEventType.RETURN_SUCCEEDED, PublishReturnSucceededMessageDto.from(input), input.getReturnerAccountId());
    }

    @Async
    @Override
    public void publishFailedMessage(PublishFailedMessageInput input) {
        publishToSocket(EIntegrationEventType.RENTAL_SESSION_FLOW_FAILED, PublishFailedMessageDto.from(input), input.getAccountId());
    }

    @Async
    @Override
    public void linkBikeToSession(LinkBikeToSessionInput input) {
        publishToSocket(EIntegrationEventType.LINK_BIKE_TO_SESSION, input, input.getAccountId());
    }

    @Override
    public void publishBikeZoneStatusUpdated(PublishBikeZoneStatusUpdatedInput input) {
        publishToSocket(EIntegrationEventType.BIKE_ZONE_STATUS_UPDATED, PublishBikeZoneStatusUpdatedMessageDto.from(input), input.getAccountId());
    }

    @Override
    public void publishExpectedAmount(PublishExpectedAmountInput input) {
        publishToSocket(EIntegrationEventType.EXPECTED_AMOUNT_UPDATED, PublishExpectedAmountRequestDto.from(input), input.getUserId());
    }

    /**
     * ============================= PRIVATE METHODS =============================
     */
    private <T> void publishToMqtt(EIntegrationEventType type, T payload) {
        publishEvent(KafkaTopicConstants.MQTT_TOPIC, type, payload, null);
    }

    private <T> void publishToSocket(EIntegrationEventType type, T payload, Long accountId) {
        publishEvent(KafkaTopicConstants.SOCKET_TOPIC, type, payload, String.valueOf(accountId));
    }

    private <T> void publishToScheduler(EIntegrationEventType type, T payload) {
        publishEvent(KafkaTopicConstants.SCHEDULER_TOPIC, type, payload, null);
    }

    private <T> void publishEvent(String topic, EIntegrationEventType type, T payload, String key) {
        IntegrationEvent<T> event = IntegrationEvent.of(type, payload);
        String value = JsonParseUtil.convertFromObjectToJson(event);

        if (key != null) {
            kafkaTemplate.send(topic, key, value)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("[Kafka] 통합 이벤트 전송 실패: topic={}, key={}, eventType={}, payload={}", topic, key, type, value, ex);
                        }
                    });
        } else {
            kafkaTemplate.send(topic, value)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("[Kafka] 통합 이벤트 전송 실패: topic={}, eventType={}, payload={}", topic, type, value, ex);
                        }
                    });
        }
    }
}
