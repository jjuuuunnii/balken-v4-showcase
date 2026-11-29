package com.balkensharing.renewalmqttv3.common.config.kafka;

import com.balkensharing.renewalmqttv3.common.integration.adapter.in.kafka.IntegrationKafkaInboundAdapter;
import com.balkensharing.renewalmqttv3.common.bootstrap.IntegrationEventDispatcher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class IntegrationKafkaConfig {

    @Bean
    public IntegrationKafkaInboundAdapter integrationKafkaInboundAdapter(
            IntegrationEventDispatcher dispatcher
    ) {
        return new IntegrationKafkaInboundAdapter(dispatcher);
    }
}
