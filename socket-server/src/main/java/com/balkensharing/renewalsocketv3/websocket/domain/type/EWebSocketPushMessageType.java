package com.balkensharing.renewalsocketv3.websocket.domain.type;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EWebSocketPushMessageType {
    ERROR("오류 발생", "ERROR"),
    CONNECT_SESSION_SUCCEEDED("세션 연결 성공", "CONNECT_SESSION_SUCCEEDED"),
    RENTAL_SUCCEEDED("대여 성공", "RENTAL_SESSION_SUCCEEDED"),
    BIKE_ZONE_STATUS_UPDATED("자전거존 상태 업데이트", "BIKE_ZONE_STATUS_UPDATED"),
    BIKE_LOCATION_UPDATED("자전거 위치 업데이트", "BIKE_LOCATION_UPDATED"),
    TEMP_LOCK_SUCCEEDED("일시 잠금 성공", "TEMP_LOCK_SUCCEEDED"),
    TEMP_UNLOCK_SUCCEEDED("일시 잠금 해제 성공", "TEMP_UNLOCK_SUCCEEDED"),
    RETURN_SUCCEEDED("반납 성공", "RETURN_SUCCEEDED"),
    EXPECTED_AMOUNT_INFO("예상 금액 정보", "EXPECTED_AMOUNT_INFO"),
    SERVER_DOWN("서버 다운", "SERVER_DOWN"),

    // Task Rental
    TASK_RENTAL_SUCCEEDED("미션 대여 성공", "TASK_RENTAL_SESSION_SUCCEEDED"),
    TASK_RETURN_SUCCEEDED("미션 반납 성공", "TASK_RETURN_SESSION_SUCCEEDED"),
    TASK_TIMEOUT_OCCURRED("미션 제한 시간 경과", "TASK_RENTAL_SESSION_TIMEOUT_OCCURRED"),

    REBALANCING_RENTAL_SUCCEEDED("재배치_자전거_대여_성공", "재배치용 자전거 대여 성공 시 발생"),
    REBALANCING_RETURN_SUCCEEDED("재배치_자전거_반납_성공", "재배치용 자전거 반납 성공 시 발생"),
    REBALANCING_RENTAL_SESSION_FLOW_FAILED("재배치_대여_플로우_실패", "재배치용 대여 프로세스 실패 시 발생"),
    REBALANCING_TIMEOUT_OCCURRED("재배치 제한 시간 경과", "REBALANCING_RENTAL_SESSION_TIMEOUT_OCCURRED"),
    REBALANCING_EXPECTED_AMOUNT_INFO("재배치 예상 금액 정보", "REBALANCING_EXPECTED_AMOUNT_INFO")



    ;

    private final String krName;
    private final String enName;
}
