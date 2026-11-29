package com.balkensharing.renewalmqttv3.common.config.mqtt;

import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.outbound.MqttPahoMessageHandler;

import java.util.UUID;

@Slf4j
@Configuration
public class MqttClientFactoryConfig {

    @Bean
    public MqttPahoClientFactory mqttClientFactory(
            @Value("${mqtt.url}")
            String brokerUrl,

            @Value("${mqtt.username}")
            String username,

            @Value("${mqtt.password}")
            String password
    ) {
        MqttConnectOptions options = new MqttConnectOptions();
        options.setServerURIs(new String[]{brokerUrl});
        options.setUserName(username);
        options.setPassword(password.toCharArray());
        options.setAutomaticReconnect(true);
        options.setCleanSession(true);

        DefaultMqttPahoClientFactory factory = new DefaultMqttPahoClientFactory();
        factory.setConnectionOptions(options);
        return factory;
    }

    @Bean
    public MqttPahoMessageHandler mqttOutboundHandler(
            MqttPahoClientFactory mqttClientFactory
    ) {
        String clientId = UUID.randomUUID().toString();

        MqttPahoMessageHandler messageHandler =
                new MqttPahoMessageHandler(clientId, mqttClientFactory);

        messageHandler.setAsync(true);
        messageHandler.setDefaultQos(0);
        return messageHandler;
    }
}
