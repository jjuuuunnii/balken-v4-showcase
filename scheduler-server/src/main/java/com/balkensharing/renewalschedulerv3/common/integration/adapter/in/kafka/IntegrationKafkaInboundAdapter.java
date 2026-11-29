package com.balkensharing.renewalschedulerv3.common.integration.adapter.in.kafka;

import com.balkensharing.renewalschedulerv3.common.constants.KafkaTopicConstants;
import com.balkensharing.renewalschedulerv3.common.bootstrap.IntegrationEventDispatcher;
import com.balkensharing.renewalschedulerv3.common.integration.integrationevent.IntegrationEvent;
import com.balkensharing.renewalschedulerv3.common.util.JsonParseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;

@RequiredArgsConstructor
public class IntegrationKafkaInboundAdapter {

    private final IntegrationEventDispatcher dispatcher;

    @KafkaListener(topics = KafkaTopicConstants.SCHEDULER_TOPIC)
    public void listen(String message) throws Throwable{
        IntegrationEvent<?> event = JsonParseUtil.convertFromMessageToClass(message, IntegrationEvent.class);

        if (event == null) {
            return;
        }

        dispatcher.dispatch(event);
    }
}
