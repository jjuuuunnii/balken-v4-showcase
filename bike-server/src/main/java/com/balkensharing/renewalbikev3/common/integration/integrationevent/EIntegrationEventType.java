package com.balkensharing.renewalbikev3.common.integration.integrationevent;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EIntegrationEventType {

    /* ---------------------------------- */
    /* Produce Topics                     */
    /* ---------------------------------- */

    // To Main Server
    BIKE_RENTAL_MID_CONDITION_SUCCEEDED("대여_중간조건_성공", "자전거 대여 전 검증 성공 시 발생"),
    BIKE_TEMP_LOCK_MID_CONDITION_SUCCEEDED("일시잠금_중간조건_성공", "자전거 일시잠금 검증 성공 시 발생"),
    BIKE_TEMP_UNLOCK_MID_CONDITION_SUCCEEDED("일시잠금해제_중간조건_성공", "잠금 해제 검증 성공 시 발생"),
    BIKE_REQUESTED_LOCATION("자전거_위치_요청", "자전거에서 위치 요청 신호 수신 시 발생"),
    BIKE_PERIODIC_LOCATION("자전거_주기적_위치", "주기적 위치 업데이트 이벤트"),
    BIKE_PERIODIC_BATTERY("자전거_배터리_주기전송", "자전거가 배터리 상태를 주기적으로 송신할 때 발생"),
    BIKE_CRASH_DETECTED("자전거_충돌_감지", "충돌 센서 이벤트 감지 시 발생"),
    BIKE_RETURN_MID_CONDITION_SUCCEEDED("반납_중간조건_성공", "반납 검증 성공 시 발생"),

    BIKE_TASK_RENTAL_MID_CONDITION_SUCCEEDED("업무용_대여_중간조건_성공", "Task 기반 자전거 대여 검증 성공 시 발생"),
    BIKE_TASK_RETURN_MID_CONDITION_SUCCEEDED("업무용_반납_중간조건_성공", "Task 기반 자전거 반납 검증 성공 시 발생"),

    BIKE_REBALANCING_RENTAL_MID_CONDITION_SUCCEEDED("재배치_대여_중간조건_성공", "재배치용 자전거 대여 검증 성공 시 발생"),
    BIKE_REBALANCING_RETURN_MID_CONDITION_SUCCEEDED("재배치_반납_중간조건_성공", "재배치용 자전거 반납 검증 성공 시 발생"),

    /* ---------------------------------- */
    /* Consume Topics                     */
    /* ---------------------------------- */

    // From Mqtt Server
    RECEIEVED_MESSAGE_FROM_BIKE("자전거_메시지_수신", "자전거로부터 MQTT 메시지 수신 시 발생"),

    ;

    private final String eventName;
    private final String description;
}
