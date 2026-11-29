package com.balkensharing.renewalmqttv3.bikemessage.adapter.out.persistence;

import com.balkensharing.renewalmqttv3.bikemessage.application.port.out.PublishCommandPort;
import com.balkensharing.renewalmqttv3.common.constants.MqttConstants;
import com.balkensharing.renewalmqttv3.common.util.BikeCommandUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.integration.mqtt.outbound.MqttPahoMessageHandler;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BikeMessageMqttAdapter implements PublishCommandPort {

    private final MqttPahoMessageHandler mqttPahoMessageHandler;

    @Override
    public void publishLockCommand(String bikeId) {
        publish(bikeId, BikeCommandUtil.getLockCommand(), "잠금");
    }

    @Override
    public void publishUnlockCommand(String bikeId) {
        publish(bikeId, BikeCommandUtil.getUnlockCommand(), "잠금 해제");
    }

    @Override
    public void publishTempLockCommand(String bikeId) {
        publish(bikeId, BikeCommandUtil.getTempLockCommand(), "일시 잠금");
    }

    @Override
    public void publishTempUnlockCommand(String bikeId) {
        publish(bikeId, BikeCommandUtil.getTempUnlockCommand(), "일시 잠금 해제");
    }

    @Override
    public void publishRequestedLocationCommand(String bikeId) {
        publish(bikeId, BikeCommandUtil.getRequestedLocationCommand(), "위치 요청");
    }

    @Override
    public void publishMotorLockCommand(String bikeId) {
        publish(bikeId, BikeCommandUtil.getMotorLockCommand(), "모터 잠금");
    }

    @Override
    public void publishMotorUnlockCommand(String bikeId) {
        publish(bikeId, BikeCommandUtil.getMotorUnlockCommand(), "모터 잠금 해제");
    }

    @Override
    public void publishCustomBeepCommand(String bikeId) {
        publish(bikeId, BikeCommandUtil.getCustomBeepSoundCommand(), "커스텀 비프");
    }

    @Override
    public void publishBikeLightOnCommand(String bikeId) {
        publish(bikeId, BikeCommandUtil.getLightOnCommand(), "라이트 켜기");
    }

    @Override
    public void publishBikeLightOffCommand(String bikeId) {
        publish(bikeId, BikeCommandUtil.getLightOffCommand(), "라이트 끄기");
    }

    /**
     * ============================= PRIVATE METHODS =============================
     */
    private void publish(String bikeId, String command, String actionName) {
        try {
            Message<String> mqttMessage = MessageBuilder
                    .withPayload(command)
                    .setHeader(MqttConstants.MQTT_HEADER_PREFIX, bikeId)
                    .build();

            mqttPahoMessageHandler.handleMessage(mqttMessage);

        } catch (Exception e) {
            log.error("[MQTT] {} 메시지 전송 실패: bikeId={}, error={}",
                    actionName, bikeId, e.getMessage(), e);
        }
    }
}
