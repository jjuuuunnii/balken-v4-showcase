package com.balkensharing.renewalmqttv3.bikemessage.adapter.in.mqtt;

import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.command.PublishBikeMessageCommand;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.command.SaveBikeMessageCommand;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.usecase.PublishBikeMessageUseCase;
import com.balkensharing.renewalmqttv3.bikemessage.application.port.in.usecase.SaveBikeMessageUseCase;
import com.balkensharing.renewalmqttv3.common.alarm.application.port.in.usecase.command.SendAlarmUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.messaging.MessageHandler;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class BikeMessageMqttInboundAdapter {

    private final MqttPahoClientFactory factory;
    private final SaveBikeMessageUseCase saveBikeMessageUseCase;
    private final PublishBikeMessageUseCase publishBikeMessageUseCase;
    private final SendAlarmUseCase sendAlarmUseCase;
    @Value("${mqtt.subscribe-topic}")
    private String subscribeTopic;
    @Value("${mqtt.qos}")
    private int qos;

    @Bean
    public IntegrationFlow mqttInbound() {
        try {
            MqttPahoMessageDrivenChannelAdapter adapter = new MqttPahoMessageDrivenChannelAdapter(
                    UUID.randomUUID().toString(),
                    factory,
                    subscribeTopic
            );
            adapter.setCompletionTimeout(5000);
            adapter.setQos(qos);

            return IntegrationFlow
                    .from(adapter)
                    .handle(mqttMessageHandler())
                    .get();

        } catch (Exception e) {
            String errorMessage = String.format(
                    """
                            =========================
                            🚨 [MQTT 어댑터 초기화 실패]
                            - 구독 토픽: %s
                            - 예외 메시지: %s""",
                    subscribeTopic, e.getMessage()
            );
            sendAlarmUseCase.execute(errorMessage);

            return f -> f.handle(m -> log.error("🔥 MQTT 어댑터 초기화 실패. 알람을 전송했습니다."));
        }
    }

    /**
     * ============================= PRIVATE METHODS =============================
     */
    private MessageHandler mqttMessageHandler() {
        return message -> {
            String payload = message.getPayload().toString();
            try {
                log.info("📩 MQTT 메시지 수신: {}", payload);

                saveBikeMessageUseCase.execute(SaveBikeMessageCommand.of(payload));
                publishBikeMessageUseCase.execute(PublishBikeMessageCommand.of(payload));

            } catch (Exception e) {
                String errorMessage = String.format(
                        """
                                =========================
                                🚨 [MQTT 메시지 처리 실패]
                                - 수신된 Payload: %s
                                - 예외 메시지: %s
                                """,
                        payload, e.getMessage()
                );
                log.error("❌ MQTT 메시지 처리 중 예외 발생", e);
                sendAlarmUseCase.execute(errorMessage);
            }
        };
    }
}
