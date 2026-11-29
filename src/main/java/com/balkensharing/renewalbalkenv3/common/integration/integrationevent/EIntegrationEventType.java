package com.balkensharing.renewalbalkenv3.common.integration.integrationevent;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EIntegrationEventType {

    /* ---------------------------------- */
    /* Produce Topics                     */
    /* ---------------------------------- */

    // To Scheduler Server, MQTT Server
    BIKE_RENTAL_STARTED("자전거_대여_시작", "자전거 대여를 시작할 때 발생"),
    BIKE_RETURN_STARTED("자전거_반납_시작", "자전거 반납을 시작할 때 발생"),
    BIKE_TEMP_LOCK_STARTED("자전거_일시잠금_시작", "자전거 일시잠금 명령 전송 시 발생"),
    BIKE_TEMP_UNLOCK_STARTED("자전거_일시잠금해제_시작", "자전거 일시잠금 해제 명령 전송 시 발생"),

    BIKE_TASK_RENTAL_STARTED("업무용_자전거_대여_시작", "Task 기반 자전거를 대여할 때 발생"),
    BIKE_TASK_RETURN_STARTED("업무용_자전거_반납_시작", "Task 기반 자전거를 반납할 때 발생"),

    BIKE_REBALANCING_RENTAL_STARTED("재배치_자전거_대여_시작", "재배치용 자전거 대여 시작 시 발생"),
    BIKE_REBALANCING_RETURN_STARTED("재배치_자전거_반납_시작", "재배치용 자전거 반납 시작 시 발생"),

    // To WebSocket Server, Scheduler Server
    RENTAL_SUCCEEDED("자전거_대여_성공", "대여 프로세스가 정상적으로 완료된 후 발생"),
    TEMP_LOCK_SUCCEEDED("자전거_일시잠금_성공", "일시잠금 명령이 성공적으로 처리된 후 발생"),
    TEMP_UNLOCK_SUCCEEDED("자전거_일시잠금해제_성공", "일시잠금 해제 명령이 성공적으로 처리된 후 발생"),
    RETURN_SUCCEEDED("자전거_반납_성공", "자전거 반납이 성공적으로 완료된 후 발생"),

    TASK_RENTAL_SUCCEEDED("업무용_자전거_대여_성공", "Task 기반 자전거 대여 성공 시 발생"),
    TASK_RETURN_SUCCEEDED("업무용_자전거_반납_성공", "Task 기반 자전거 반납 성공 시 발생"),

    REBALANCING_RENTAL_SUCCEEDED("재배치_자전거_대여_성공", "재배치용 자전거 대여 성공 시 발생"),
    REBALANCING_RETURN_SUCCEEDED("재배치_자전거_반납_성공", "재배치용 자전거 반납 성공 시 발생"),

    // To Scheduler Server
    TIMEOUT_SUCCEEDED("세션_타임아웃_성공", "스케줄러에 의해 타임아웃이 발생"),

    // To WebSocket Server
    RENTAL_SESSION_FLOW_FAILED("대여_플로우_실패", "대여 프로세스 중 오류 발생 시 웹소켓에 실패 메시지 전송"),
    BIKE_ZONE_STATUS_UPDATED("자전거_존_상태_갱신", "자전거의 구역 상태가 변경될 때 발생"),
    EXPECTED_AMOUNT_UPDATED("예상_금액_갱신", "대여 중 실시간 요금 예측 금액이 변경될 때 발생"),
    LINK_BIKE_TO_SESSION("세션_자전거_연결", "소켓 서버에서 accountId와 bikeId를 세션으로 연결할 때 발생"),

    TASK_RENTAL_SESSION_FLOW_FAILED("테스크_대여_플로우_실패", "Task 기반 대여 프로세스 실패 시 발생"),
    NOTICE_TASK_TIMEOUT("테스크_타임아웃_통지", "Task가 타임아웃 되었음을 통지할 때 발생"),

    REBALANCING_RENTAL_SESSION_FLOW_FAILED("재배치_대여_플로우_실패", "재배치용 대여 프로세스 실패 시 발생"),
    REBALANCING_EXPECTED_AMOUNT_UPDATED("재배치_예상_금액_갱신", "재배치 대여 중 실시간 요금 예측 금액이 변경될 때 발생"),

    FORCE_REMOVE_ACCOUNT_WEBSOCKET_SESSIONS("계정_웹소켓_세션_강제제거", "특정 계정의 웹소켓 세션을 강제로 제거할 때 발생"),


    // To MQTT Server
    BIKE_POWER_ON("자전거_전원_켜기", "자전거의 전원을 켜는 명령 발생"),
    BIKE_POWER_OFF("자전거_전원_끄기", "자전거의 전원을 끄는 명령 발생"),
    BIKE_TEMP_LOCK("자전거_일시잠금", "MQTT를 통해 자전거를 일시잠금 명령 전송"),
    BIKE_TEMP_UNLOCK("자전거_일시잠금해제", "MQTT를 통해 자전거를 일시잠금 해제 명령 전송"),
    BIKE_MOTOR_LOCK("자전거_모터_잠금", "모터를 잠금 상태로 전환"),
    BIKE_MOTOR_UNLOCK("자전거_모터_해제", "모터 잠금을 해제"),
    BIKE_CUSTOM_BEEP_SOUND("자전거_비프음_출력", "커스텀 비프음 재생 명령 발생"),
    BIKE_LIGHT_ON_OFF_REQUEST("자전거_라이트_제어", "라이트 On/Off 명령 요청 발생"),
    BIKE_SECURE_LOCK("자전거_보안잠금", "보안 잠금 명령 전송 (비정상 상태 시 대응용)"),

    /* ---------------------------------- */
    /* Consume Topics                     */
    /* ---------------------------------- */

    // From Scheduler Server
    BIKE_RENTAL_MID_CONDITION_FAILED("대여_중간조건_실패", "스케줄러에서 대여 중간 검증 실패 시 발생"),
    BIKE_TEMP_LOCK_MID_CONDITION_FAILED("일시잠금_중간조건_실패", "스케줄러에서 일시잠금 검증 실패 시 발생"),
    BIKE_TEMP_UNLOCK_MID_CONDITION_FAILED("일시잠금해제_중간조건_실패", "스케줄러에서 잠금 해제 검증 실패 시 발생"),
    BIKE_RETURN_MID_CONDITION_FAILED("반납_중간조건_실패", "스케줄러에서 반납 검증 실패 시 발생"),
    EXPIRE_USER_COUPON("쿠폰_만료", "스케줄러가 사용자 쿠폰 만료 처리 시 발생"),
    DETECT_NO_SIGNAL_BIKE_STARTED("신호미수신_자전거_탐지", "스케줄러가 일정 시간 신호 없는 자전거 탐지 시 발생"),
    CALCULATE_EXPECTED_AMOUNT_REQUEST("예상_금액_계산_요청", "스케줄러가 금액 계산을 요청할 때 발생"),

    SETTLEMENT_CALCULATE_RENTAL("정산_대여_계산", "정산 서버로 대여 금액 계산 요청 시 발생"),

    BIKE_TASK_RENTAL_MID_CONDITION_FAILED("테스크_대여_중간조건_실패", "Task 기반 대여 검증 실패 시 발생"),
    BIKE_TASK_RETURN_MID_CONDITION_FAILED("테스크_반납_중간조건_실패", "Task 기반 반납 검증 실패 시 발생"),
    TASK_TIMEOUT("태스크_타임아웃", "Task 실행이 제한 시간 초과 시 발생"),

    BIKE_REBALANCING_RENTAL_MID_CONDITION_FAILED("재배치_대여_중간조건_실패", "재배치용 자전거 대여 검증 실패 시 발생"),
    BIKE_REBALANCING_RETURN_MID_CONDITION_FAILED("재배치_반납_중간조건_실패", "재배치용 자전거 반납 검증 실패 시 발생"),
    CALCULATE_REBALANCING_EXPECTED_AMOUNT_REQUEST("재배치_예상_금액_계산_요청", "스케줄러가 재배치 금액 계산을 요청할 때 발생"),
    NOTICE_REBALANCING_TIMEOUT("재배치_타임아웃", "재배치 대여 제한 시간 초과 시 발생"),

    TRIGGER_FORCE_REMOVE_ACCOUNT_WEBSOCKET_SESSIONS("계정_웹소켓_세션_강제_제거_트리커", "모든 웹소켓 세션 강제 제거 시 트리거 발생"),

    // From Bike Server
    BIKE_REQUESTED_LOCATION("자전거_위치_요청", "자전거에서 위치 요청 신호 수신 시 발생"),
    BIKE_PERIODIC_LOCATION("자전거_주기적_위치", "주기적 위치 업데이트 이벤트"),
    BIKE_RENTAL_MID_CONDITION_SUCCEEDED("대여_중간조건_성공", "자전거 대여 전 검증 성공 시 발생"),
    BIKE_TEMP_LOCK_MID_CONDITION_SUCCEEDED("일시잠금_중간조건_성공", "자전거 일시잠금 검증 성공 시 발생"),
    BIKE_TEMP_UNLOCK_MID_CONDITION_SUCCEEDED("일시잠금해제_중간조건_성공", "잠금 해제 검증 성공 시 발생"),
    BIKE_PERIODIC_BATTERY("자전거_배터리_주기전송", "자전거가 배터리 상태를 주기적으로 송신할 때 발생"),
    BIKE_CRASH_DETECTED("자전거_충돌_감지", "충돌 센서 이벤트 감지 시 발생"),
    BIKE_RETURN_MID_CONDITION_SUCCEEDED("반납_중간조건_성공", "반납 검증 성공 시 발생"),

    BIKE_TASK_RENTAL_MID_CONDITION_SUCCEEDED("테스크_대여_중간조건_성공", "Task 기반 자전거 대여 검증 성공 시 발생"),
    BIKE_TASK_RETURN_MID_CONDITION_SUCCEEDED("테스크_반납_중간조건_성공", "Task 기반 자전거 반납 검증 성공 시 발생"),

    BIKE_REBALANCING_RENTAL_MID_CONDITION_SUCCEEDED("재배치_대여_중간조건_성공", "재배치용 자전거 대여 검증 성공 시 발생"),
    BIKE_REBALANCING_RETURN_MID_CONDITION_SUCCEEDED("재배치_반납_중간조건_성공", "재배치용 자전거 반납 검증 성공 시 발생");

    private final String eventName;
    private final String description;

}
