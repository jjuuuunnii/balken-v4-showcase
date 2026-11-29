package com.balkensharing.renewalsocketv3.websocket.adapter.out.persistence.memory;

import com.balkensharing.renewalsocketv3.websocket.application.port.out.WebSocketConnection;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Component
public class WebSocketConnectionInMemoryPort {

    private final Map<Long, WebSocketConnection> accountConnections = new ConcurrentHashMap<>();
    private final Map<Long, Set<String>> accountToBikes = new ConcurrentHashMap<>();
    private final Map<String, Set<Long>> bikeToAccounts = new ConcurrentHashMap<>();

    /** 계정 세션 등록 */
    public void registerSession(Long accountId, WebSocketConnection connection) {
        WebSocketConnection existing = accountConnections.get(accountId);
        if (existing != null && !existing.equals(connection)) {
            safelyClose(existing, accountId);
        }
        accountConnections.put(accountId, connection);
    }

    /** bike ↔ account 매핑 */
    public void linkBikeToSession(String bikeId, Long accountId, WebSocketConnection connection) {
        registerSession(accountId, connection);
        accountToBikes.computeIfAbsent(accountId, id -> ConcurrentHashMap.newKeySet()).add(bikeId);
        bikeToAccounts.computeIfAbsent(bikeId, id -> ConcurrentHashMap.newKeySet()).add(accountId);
    }

    /** 단일 bike 구독 해제 */
    public void unregister(String bikeId, Long accountId) {
        bikeToAccounts.computeIfPresent(bikeId, (k, accounts) -> {
            accounts.remove(accountId);
            return accounts.isEmpty() ? null : accounts;
        });

        accountToBikes.computeIfPresent(accountId, (k, bikes) -> {
            bikes.remove(bikeId);
            if (bikes.isEmpty()) {
                safelyClose(accountConnections.remove(accountId), accountId);
                return null;
            }
            return bikes;
        });
    }

    /** 안전한 WebSocket 종료 */
    private void safelyClose(WebSocketConnection connection, Long accountId) {
        if (connection == null) return;
        try {
            connection.close();
        } catch (Exception e) {
            log.warn("Failed to close WebSocketConnection for accountId={}", accountId, e);
        }
    }

    /** 단일 bikeId ↔ accountId 연결 조회 */
    public Optional<WebSocketConnection> get(String bikeId, Long accountId) {
        if (bikeToAccounts.getOrDefault(bikeId, Collections.emptySet()).contains(accountId)) {
            return Optional.ofNullable(accountConnections.get(accountId));
        }
        return Optional.empty();
    }

    /** bikeId 기준 전체 연결 조회 */
    public Set<WebSocketConnection> getAllByBikeId(String bikeId) {
        return bikeToAccounts.getOrDefault(bikeId, Collections.emptySet()).stream()
                .map(accountConnections::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    /** bikeId 기준 전체 세션 해제 */
    public void unregisterAllByBikeId(String bikeId) {
        Set<Long> accountIds = bikeToAccounts.remove(bikeId);
        if (accountIds == null || accountIds.isEmpty()) {
            return;
        }

        for (Long accountId : accountIds) {
            accountToBikes.computeIfPresent(accountId, (key, bikes) -> {
                bikes.remove(bikeId);
                if (bikes.isEmpty()) {
                    safelyClose(accountConnections.remove(accountId), accountId);
                    return null;
                }
                return bikes;
            });
        }
    }

    /** accountId 기준 단일 세션 조회 */
    public Optional<WebSocketConnection> getByAccountId(Long accountId) {
        return Optional.ofNullable(accountConnections.get(accountId));
    }

    /** 여러 bikeIds 중 해당 계정의 연결 조회 */
    public Optional<WebSocketConnection> getByBikeIdsAndAccountId(Set<String> bikeIds, Long accountId) {
        Set<String> subscribed = accountToBikes.getOrDefault(accountId, Collections.emptySet());
        return Collections.disjoint(subscribed, bikeIds)
                ? Optional.empty()
                : Optional.ofNullable(accountConnections.get(accountId));
    }

    /** 모든 세션 조회 */
    public Set<WebSocketConnection> getAllConnections() {
        return Set.copyOf(accountConnections.values());
    }

    /** 비활성 연결 정리 */
    public void closeIfInactive(Long accountId) {
        Optional.ofNullable(accountConnections.get(accountId))
                .filter(conn -> !conn.isOpen())
                .ifPresent(conn -> {
                    safelyClose(conn, accountId);

                    Set<String> bikes = new HashSet<>(accountToBikes.getOrDefault(accountId, Collections.emptySet()));
                    bikes.forEach(bikeId ->
                            bikeToAccounts.computeIfPresent(bikeId, (k, accounts) -> {
                                accounts.remove(accountId);
                                return accounts.isEmpty() ? null : accounts;
                            })
                    );

                    accountToBikes.remove(accountId);
                    accountConnections.remove(accountId);
                });
    }

    public Set<Long> getAllAccountIds() {
        return Set.copyOf(accountConnections.keySet());
    }

    public void forceRemoveAccountSession(Long accountId) {
        WebSocketConnection conn = accountConnections.remove(accountId);
        if (conn != null) safelyClose(conn, accountId);

        Set<String> bikeIds = accountToBikes.remove(accountId);
        if (bikeIds != null) {
            for (String bikeId : bikeIds) {
                bikeToAccounts.computeIfPresent(bikeId, (key, accountIds) -> {
                    accountIds.remove(accountId);
                    return accountIds.isEmpty() ? null : accountIds;
                });
            }
        }
    }

    public void forceRemoveSessions(List<String> rentBikeIds) {

        if (rentBikeIds == null || rentBikeIds.isEmpty()) {
            for (Long accountId : Set.copyOf(accountToBikes.keySet())) {

                WebSocketConnection conn = accountConnections.remove(accountId);
                if (conn != null) {
                    safelyClose(conn, accountId);
                }

                Set<String> bikeIds = accountToBikes.remove(accountId);
                if (bikeIds != null) {
                    for (String bikeId : bikeIds) {
                        bikeToAccounts.computeIfPresent(bikeId, (key, accountIds) -> {
                            accountIds.remove(accountId);
                            return accountIds.isEmpty() ? null : accountIds;
                        });
                    }
                }
            }
            return;
        }

        Set<String> rentBikeIdSet = Set.copyOf(rentBikeIds);

        for (Map.Entry<Long, Set<String>> entry : accountToBikes.entrySet()) {
            Long accountId = entry.getKey();
            Set<String> subscribedBikeIds = entry.getValue();

            boolean shouldKeep = false;
            for (String bikeId : subscribedBikeIds) {
                if (rentBikeIdSet.contains(bikeId)) {
                    shouldKeep = true;
                    break;
                }
            }

            if (shouldKeep) continue;

            WebSocketConnection conn = accountConnections.remove(accountId);
            if (conn != null) {
                safelyClose(conn, accountId);
            }

            for (String bikeId : subscribedBikeIds) {
                bikeToAccounts.computeIfPresent(bikeId, (key, accountIds) -> {
                    accountIds.remove(accountId);
                    return accountIds.isEmpty() ? null : accountIds;
                });
            }

            accountToBikes.remove(accountId);
        }
    }
}
