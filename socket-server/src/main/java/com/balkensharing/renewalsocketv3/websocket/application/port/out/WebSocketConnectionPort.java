package com.balkensharing.renewalsocketv3.websocket.application.port.out;

import com.balkensharing.renewalsocketv3.common.annotation.bean.Port;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Port
public interface WebSocketConnectionPort {

    /**
     * 기본 WebSocket 세션 등록 (계정 단위)
     * - 하나의 accountId 기준으로 WebSocket 연결을 등록합니다.
     * - 이미 존재하면 기존 세션을 안전하게 교체합니다.
     */
    void registerSession(Long accountId, WebSocketConnection connection);

    /**
     * bikeId ↔ accountId 매핑 등록
     * - 하나의 계정이 여러 자전거를 구독할 수 있습니다.
     * - 해당 accountId가 bikeId를 실시간 구독하도록 등록합니다.
     */
    void linkBikeToSession(String bikeId, Long accountId, WebSocketConnection connection);

    /**
     * 단일 bikeId에 대한 세션 해제
     * - 특정 계정(accountId)이 특정 자전거(bikeId) 구독을 중단합니다.
     * - 관계가 모두 제거되면 WebSocket 세션도 닫힙니다.
     */
    void unregister(String bikeId, Long accountId);

    /**
     * 여러 bikeId에 대한 세션 일괄 해제
     * - 특정 계정(accountId)이 여러 자전거 구독을 한 번에 중단할 때 사용합니다.
     */
    void unregisterAll(Set<String> bikeIds, Long accountId);

    /**
     * 특정 bikeId ↔ accountId 세션 조회
     * - 해당 자전거에 연결된 특정 계정의 세션이 존재하는지 확인합니다.
     */
    Optional<WebSocketConnection> get(String bikeId, Long accountId);

    /**
     * 특정 자전거(bikeId)에 연결된 모든 WebSocket 세션 조회
     * - 여러 Supervisor, Admin 등 다양한 계정이 동일 자전거를 구독할 수 있습니다.
     */
    Set<WebSocketConnection> getAllByBikeId(String bikeId);

    /**
     * 특정 자전거(bikeId)에 연결된 모든 세션 해제
     * - 해당 자전거를 구독 중인 모든 계정과의 매핑을 제거합니다.
     */
    void unregisterAllByBikeId(String bikeId);

    /**
     * 특정 계정(accountId)에 연결된 단일 WebSocket 세션 조회
     * - 사실상 한 계정당 하나의 세션만 존재합니다.
     */
    Optional<WebSocketConnection> getByAccountId(Long accountId);

    /**
     * 여러 자전거(bikeIds)에 대해 특정 계정(accountId)의 연결 여부 조회
     * - 주로 특정 Supervisor가 관리 중인 자전거들 중 현재 구독 중인지 확인할 때 사용됩니다.
     */
    Optional<WebSocketConnection> getByBikeIdsAndAccountId(Set<String> bikeIds, Long accountId);

    /**
     * 현재 서버 인스턴스의 모든 WebSocket 연결 조회
     */
    Set<WebSocketConnection> getAllConnections();

    /**
     * 비활성화된 WebSocket 연결 정리
     * - bikeIds와 accountId 기준으로 유효하지 않은 인메모리 세션을 정리합니다.
     * - Redis와의 정합성을 맞추거나 reconnect 처리 시 사용합니다.
     */
    void closeIfInactive(Long accountId);

    /**
     * 전체 비활성 세션 정리
     * - 주기적으로 호출되어 전체 비활성 WebSocket 세션을 정리합니다.
     */
    void forceRemoveAccountSession();

    void forceRemoveSession(List<String> rentBikeIds);
}
