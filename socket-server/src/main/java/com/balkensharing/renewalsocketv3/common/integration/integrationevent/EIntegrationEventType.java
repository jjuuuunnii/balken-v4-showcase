package com.balkensharing.renewalsocketv3.common.integration.integrationevent;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EIntegrationEventType {

    /* ---------------------------------- */
    /* Consume Topics                     */
    /* ---------------------------------- */

    // From Main Server
    RENTAL_SUCCEEDED("자전거_대여_성공", "대여 프로세스가 정상적으로 완료된 후 발생"),
    TEMP_LOCK_SUCCEEDED("자전거_일시잠금_성공", "일시잠금 명령이 성공적으로 처리된 후 발생"),
    TEMP_UNLOCK_SUCCEEDED("자전거_일시잠금해제_성공", "일시잠금 해제 명령이 성공적으로 처리된 후 발생"),
    RETURN_SUCCEEDED("자전거_반납_성공", "자전거 반납이 성공적으로 완료된 후 발생"),
    RENTAL_SESSION_FLOW_FAILED("대여_플로우_실패", "대여 프로세스 중 오류 발생 시 웹소켓에 실패 메시지 전송"),
    BIKE_ZONE_STATUS_UPDATED("자전거_존_상태_갱신", "자전거의 구역 상태가 변경될 때 발생"),
    EXPECTED_AMOUNT_UPDATED("예상_금액_갱신", "대여 중 실시간 요금 예측 금액이 변경될 때 발생"),
    LINK_BIKE_TO_SESSION("세션_자전거_연결", "소켓 서버에서 accountId와 bikeId를 세션으로 연결할 때 발생"),

    TASK_RENTAL_SUCCEEDED("미션_자전거_대여_성공", "Task 기반 자전거 대여 성공 시 발생"),
    TASK_RETURN_SUCCEEDED("미션_자전거_반납_성공", "Task 기반 자전거 반납 성공 시 발생"),
    TASK_RENTAL_SESSION_FLOW_FAILED("테스크_대여_플로우_실패", "Task 기반 대여 프로세스 실패 시 발생"),
    NOTICE_TASK_TIMEOUT("테스크_타임아웃_통지", "Task가 타임아웃 되었음을 통지할 때 발생"),

    REBALANCING_RENTAL_SUCCEEDED("재배치_자전거_대여_성공", "재배치용 자전거 대여 성공 시 발생"),
    REBALANCING_RETURN_SUCCEEDED("재배치_자전거_반납_성공", "재배치용 자전거 반납 성공 시 발생"),
    REBALANCING_RENTAL_SESSION_FLOW_FAILED("재배치_대여_플로우_실패", "재배치용 대여 프로세스 실패 시 발생"),
    NOTICE_REBALANCING_TIMEOUT("재배치_타임아웃", "재배치 대여 제한 시간 초과 시 발생"),
    REBALANCING_EXPECTED_AMOUNT_UPDATED("재배치_예상_금액_갱신", "재배치 대여 중 실시간 요금 예측 금액이 변경될 때 발생"),


    FORCE_REMOVE_ACCOUNT_WEBSOCKET_SESSIONS("계정_웹소켓_세션_강제제거", "특정 계정의 웹소켓 세션을 강제로 제거할 때 발생"),

    /* ---------------------------------- */
    /* Internal Topics                    */
    /* ---------------------------------- */
    CLOSE_INACTIVE_WEBSOCKET_IN_MEMORY_SESSIONS("비활성_웹소켓_인메모리_세션_종료", "비활성 상태의 웹소켓 인메모리 세션을 종료할 때 발생")

    ;

    private final String eventName;
    private final String description;

}
