package com.balkensharing.renewalmqttv3.common.integration.integrationevent;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EIntegrationEventType {

    /* ---------------------------------- */
    /* Produce Topics                     */
    /* ---------------------------------- */

    // To Bike Server
    RECEIEVED_MESSAGE_FROM_BIKE("자전거_메시지_수신", "자전거로부터 수신된 메시지"),

    /* ---------------------------------- */
    /* Consume Topics                     */
    /* ---------------------------------- */

    // From Main Server
    BIKE_RENTAL_STARTED("자전거_대여_시작", "자전거 대여를 시작할 때 발생"),
    BIKE_RETURN_STARTED("자전거_반납_시작", "자전거 반납을 시작할 때 발생"),
    BIKE_TEMP_LOCK_STARTED("자전거_일시잠금_시작", "자전거 일시잠금 명령 전송 시 발생"),
    BIKE_TEMP_UNLOCK_STARTED("자전거_일시잠금해제_시작", "자전거 일시잠금 해제 명령 전송 시 발생"),

    BIKE_POWER_ON("자전거_전원_켜기", "자전거의 전원을 켜는 명령 발생"),
    BIKE_POWER_OFF("자전거_전원_끄기", "자전거의 전원을 끄는 명령 발생"),
    BIKE_TEMP_LOCK("자전거_일시잠금", "MQTT를 통해 자전거를 일시잠금 명령 전송"),
    BIKE_TEMP_UNLOCK("자전거_일시잠금해제", "MQTT를 통해 자전거를 일시잠금 해제 명령 전송"),
    BIKE_MOTOR_LOCK("자전거_모터_잠금", "모터를 잠금 상태로 전환"),
    BIKE_MOTOR_UNLOCK("자전거_모터_해제", "모터 잠금을 해제"),
    BIKE_CUSTOM_BEEP_SOUND("자전거_비프음_출력", "커스텀 비프음 재생 명령 발생"),
    BIKE_LIGHT_ON_OFF_REQUEST("자전거_라이트_제어", "라이트 On/Off 명령 요청 발생"),
    BIKE_SECURE_LOCK("자전거_보안잠금", "보안 잠금 명령 전송 (비정상 상태 시 대응용)"),

    BIKE_TASK_RENTAL_STARTED("업무용_자전거_대여_시작", "Task 기반 자전거를 대여할 때 발생"),
    BIKE_TASK_RETURN_STARTED("업무용_자전거_반납_시작", "Task 기반 자전거를 반납할 때 발생"),

    BIKE_REBALANCING_RENTAL_STARTED("재배치_자전거_대여_시작", "재배치용 자전거 대여 시작 시 발생"),
    BIKE_REBALANCING_RETURN_STARTED("재배치_자전거_반납_시작", "재배치용 자전거 반납 시작 시 발생"),

    BIKE_REQUESTED_LOCATION_REQUEST("자전거_위치_요청", "자전거의 현재 위치 요청 시 발생"),
    BIKE_REQUESTED_TASK_LOCATION_REQUEST("테스크_자전거_위치_요청", "테스크 자전거의 현재 위치 요청 시 발생"),

    ;

    private final String eventName;
    private final String description;

}
