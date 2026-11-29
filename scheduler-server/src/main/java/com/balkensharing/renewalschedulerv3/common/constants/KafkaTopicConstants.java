package com.balkensharing.renewalschedulerv3.common.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class KafkaTopicConstants {

    public static final String MAIN_TOPIC = "main.integration.event";
    public static final String BIKE_TOPIC = "bike.integration.event";
    public static final String SCHEDULER_TOPIC = "scheduler.integration.event";
    public static final String MQTT_TOPIC = "mqtt.integration.event";
    public static final String SOCKET_TOPIC = "socket.integration.event";
}
