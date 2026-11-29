package com.balkensharing.renewalbalkenv3.common.integration.adapter.in.kafka;

import com.balkensharing.renewalbalkenv3.common.bootstrap.IntegrationEventDispatcher;
import com.balkensharing.renewalbalkenv3.common.constant.KafkaTopicConstants;
import com.balkensharing.renewalbalkenv3.common.integration.integrationevent.IntegrationEvent;
import com.balkensharing.renewalbalkenv3.common.utility.JsonParseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;

@RequiredArgsConstructor
public class IntegrationKafkaInboundAdapter {

    private final IntegrationEventDispatcher dispatcher;

    @KafkaListener(topics = KafkaTopicConstants.MAIN_TOPIC)
    public void listen(String message) throws Throwable {
        IntegrationEvent<?> event =
                JsonParseUtil.convertFromMessageToClass(message, IntegrationEvent.class);

        if (event == null) {
            return;
        }

        dispatcher.dispatch(event);
    }
}
