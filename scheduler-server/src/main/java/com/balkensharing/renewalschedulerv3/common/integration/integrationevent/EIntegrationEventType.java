package com.balkensharing.renewalschedulerv3.common.integration.integrationevent;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EIntegrationEventType {

    /* ---------------------------------- */
    /* Produce Topics                     */
    /* ---------------------------------- */
    // To Main Server
    BIKE_RENTAL_MID_CONDITION_FAILED("대여_중간조건_실패", "스케줄러에서 대여 중간 검증 실패 시 발생"),
    BIKE_TEMP_LOCK_MID_CONDITION_FAILED("일시잠금_중간조건_실패", "스케줄러에서 일시잠금 검증 실패 시 발생"),
    BIKE_TEMP_UNLOCK_MID_CONDITION_FAILED("일시잠금해제_중간조건_실패", "스케줄러에서 잠금 해제 검증 실패 시 발생"),
    BIKE_RETURN_MID_CONDITION_FAILED("반납_중간조건_실패", "스케줄러에서 반납 검증 실패 시 발생"),
    EXPIRE_USER_COUPON("쿠폰_만료", "스케줄러가 사용자 쿠폰 만료 처리 시 발생"),
    DETECT_NO_SIGNAL_BIKE_STARTED("신호미수신_자전거_탐지", "스케줄러가 일정 시간 신호 없는 자전거 탐지 시 발생"),
    CALCULATE_EXPECTED_AMOUNT_REQUEST("예상_금액_계산_요청", "스케줄러가 금액 계산을 요청할 때 발생"),
    TRIGGER_FORCE_REMOVE_ACCOUNT_WEBSOCKET_SESSIONS("계정_웹소켓_세션_강제_제거_트리커", "모든 웹소켓 세션 강제 제거 시 트리거 발생"),
    CALCULATE_REBALANCING_EXPECTED_AMOUNT_REQUEST("재배치_예상_금액_계산_요청", "스케줄러가 재배치 금액 계산을 요청할 때 발생"),

    BIKE_TASK_RENTAL_MID_CONDITION_FAILED("테스크_대여_중간조건_실패", "Task 기반 대여 검증 실패 시 발생"),
    BIKE_TASK_RETURN_MID_CONDITION_FAILED("테스크_반납_중간조건_실패", "Task 기반 반납 검증 실패 시 발생"),
    BIKE_REBALANCING_RENTAL_MID_CONDITION_FAILED("재배치_대여_중간조건_실패", "재배치용 자전거 대여 검증 실패 시 발생"),
    BIKE_REBALANCING_RETURN_MID_CONDITION_FAILED("재배치_반납_중간조건_실패", "재배치용 자전거 반납 검증 실패 시 발생"),

    TASK_TIMEOUT("태스크_타임아웃", "Task 실행이 제한 시간 초과 시 발생"),
    SETTLEMENT_CALCULATE_RENTAL("정산_대여_계산", "정산 서버로 대여 금액 계산 요청 시 발생"),

    // TO Main Server, To Socket Server
    NOTICE_REBALANCING_TIMEOUT("재배치_타임아웃", "재배치 대여 제한 시간 초과 시 발생"),


    // To Mqtt Server
    BIKE_REQUESTED_LOCATION_REQUEST("자전거_위치_요청", "자전거의 현재 위치 요청 시 발생"),
    BIKE_REQUESTED_TASK_LOCATION_REQUEST("테스크_자전거_위치_요청", "테스크 자전거의 현재 위치 요청 시 발생"),


    /* ---------------------------------- */
    /* Consume Topics                     */
    /* ---------------------------------- */
    // From Main Server
    BIKE_RENTAL_STARTED("자전거_대여_시작", "자전거 대여를 시작할 때 발생"),
    BIKE_RETURN_STARTED("자전거_반납_시작", "자전거 반납을 시작할 때 발생"),
    BIKE_TEMP_LOCK_STARTED("자전거_일시잠금_시작", "자전거 일시잠금 명령 전송 시 발생"),
    BIKE_TEMP_UNLOCK_STARTED("자전거_일시잠금해제_시작", "자전거 일시잠금 해제 명령 전송 시 발생"),
    RENTAL_SUCCEEDED("자전거_대여_성공", "대여 프로세스가 정상적으로 완료된 후 발생"),
    TEMP_LOCK_SUCCEEDED("자전거_일시잠금_성공", "일시잠금 명령이 성공적으로 처리된 후 발생"),
    TEMP_UNLOCK_SUCCEEDED("자전거_일시잠금해제_성공", "일시잠금 해제 명령이 성공적으로 처리된 후 발생"),
    RETURN_SUCCEEDED("자전거_반납_성공", "자전거 반납이 성공적으로 완료된 후 발생"),

    BIKE_TASK_RENTAL_STARTED("업무용_자전거_대여_시작", "Task 기반 자전거를 대여할 때 발생"),
    BIKE_TASK_RETURN_STARTED("업무용_자전거_반납_시작", "Task 기반 자전거를 반납할 때 발생"),
    TASK_RENTAL_SUCCEEDED("업무용_자전거_대여_성공", "Task 기반 자전거 대여 성공 시 발생"),
    TASK_RETURN_SUCCEEDED("업무용_자전거_반납_성공", "Task 기반 자전거 반납 성공 시 발생"),
    TIMEOUT_SUCCEEDED("세션_타임아웃_성공", "스케줄러에 의해 타임아웃이 발생"),

    BIKE_REBALANCING_RENTAL_STARTED("재배치_자전거_대여_시작", "재배치용 자전거 대여 시작 시 발생"),
    BIKE_REBALANCING_RETURN_STARTED("재배치_자전거_반납_시작", "재배치용 자전거 반납 시작 시 발생"),
    REBALANCING_RENTAL_SUCCEEDED("재배치_자전거_대여_성공", "재배치용 자전거 대여 성공 시 발생"),
    REBALANCING_RETURN_SUCCEEDED("재배치_자전거_반납_성공", "재배치용 자전거 반납 성공 시 발생"),

    ;

    private final String eventName;
    private final String description;

}
