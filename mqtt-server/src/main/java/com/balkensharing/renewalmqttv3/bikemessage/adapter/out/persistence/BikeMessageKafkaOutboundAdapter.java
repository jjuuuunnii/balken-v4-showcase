package com.balkensharing.renewalmqttv3.bikemessage.adapter.out.persistence;

import com.balkensharing.renewalmqttv3.bikemessage.application.port.out.SendBikeMessagePort;
import com.balkensharing.renewalmqttv3.common.constants.KafkaTopicConstants;
import com.balkensharing.renewalmqttv3.common.integration.integrationevent.EIntegrationEventType;
import com.balkensharing.renewalmqttv3.common.integration.integrationevent.IntegrationEvent;
import com.balkensharing.renewalmqttv3.common.util.JsonParseUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BikeMessageKafkaOutboundAdapter implements
        SendBikeMessagePort
{
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Async
    @Override
    public void sendBikeMessage(String message) {
        publishToBike(EIntegrationEventType.RECEIEVED_MESSAGE_FROM_BIKE, message);
    }

    /**
     * ============================= PRIVATE METHODS =============================
     */
    @SuppressWarnings("SameParameterValue")
    private <T> void publishToBike(EIntegrationEventType eventType, T payload) {
        publishEvent(KafkaTopicConstants.BIKE_TOPIC, eventType, payload);
    }

    @SuppressWarnings("SameParameterValue")
    private <T> void publishEvent(String topic, EIntegrationEventType eventType, T payload) {
        IntegrationEvent<T> event = IntegrationEvent.of(eventType, payload);
        String jsonValue = JsonParseUtil.convertFromObjectToJson(event);

        kafkaTemplate.send(topic, jsonValue)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error(
                                "[Kafka] 통합 이벤트 전송 실패: topic={}, eventType={}",
                                topic, eventType, ex
                        );
                    }
                });
    }
}
