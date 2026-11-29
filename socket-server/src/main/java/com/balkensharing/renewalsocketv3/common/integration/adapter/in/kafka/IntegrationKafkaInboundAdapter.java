package com.balkensharing.renewalsocketv3.common.integration.adapter.in.kafka;

import com.balkensharing.renewalsocketv3.common.bootstrap.IntegrationEventDispatcher;
import com.balkensharing.renewalsocketv3.common.constants.KafkaTopicConstants;
import com.balkensharing.renewalsocketv3.common.integration.integrationevent.IntegrationEvent;
import com.balkensharing.renewalsocketv3.common.utility.JsonParseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;

@RequiredArgsConstructor
public class IntegrationKafkaInboundAdapter {

    private final IntegrationEventDispatcher dispatcher;

    @KafkaListener(topics = KafkaTopicConstants.SOCKET_TOPIC)
    public void listen(String message) throws Throwable {
        IntegrationEvent<?> event = JsonParseUtil.convertFromMessageToClass(message, IntegrationEvent.class);
        dispatcher.dispatch(event);
    }
}
