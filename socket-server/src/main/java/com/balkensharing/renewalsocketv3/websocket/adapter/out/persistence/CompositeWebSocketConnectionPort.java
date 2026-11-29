package com.balkensharing.renewalsocketv3.websocket.adapter.out.persistence;

import com.balkensharing.renewalsocketv3.websocket.adapter.out.persistence.memory.WebSocketConnectionInMemoryPort;
import com.balkensharing.renewalsocketv3.websocket.adapter.out.persistence.redis.WebSocketConnectionSessionRedisPort;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.WebSocketConnection;
import com.balkensharing.renewalsocketv3.websocket.application.port.out.WebSocketConnectionPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class CompositeWebSocketConnectionPort implements WebSocketConnectionPort {

    private final WebSocketConnectionInMemoryPort inMemoryRegistry;
    private final WebSocketConnectionSessionRedisPort redisAdapter;

    @Override
    public void registerSession(Long accountId, WebSocketConnection connection) {
        inMemoryRegistry.registerSession(accountId, connection);
    }

    @Override
    public void linkBikeToSession(String bikeId, Long accountId, WebSocketConnection connection) {
        inMemoryRegistry.linkBikeToSession(bikeId, accountId, connection);
        try {
            redisAdapter.linkBikeToSession(accountId, bikeId);
        } catch (Exception e) {
            log.warn("[RedisSync] Failed to map bikeId={} <-> accountId={}", bikeId, accountId, e);
        }
    }

    @Override
    public void unregister(String bikeId, Long accountId) {
        inMemoryRegistry.unregister(bikeId, accountId);
        try {
            redisAdapter.unregister(accountId, bikeId);
        } catch (Exception e) {
            log.warn("[RedisSync] Failed to unregister Redis mapping for bikeId={}, accountId={}", bikeId, accountId, e);
        }
    }

    @Override
    public void unregisterAll(Set<String> bikeIds, Long accountId) {
        if (bikeIds == null || bikeIds.isEmpty()) return;
        bikeIds.forEach(bikeId -> unregister(bikeId, accountId));
    }

    @Override
    public Optional<WebSocketConnection> get(String bikeId, Long accountId) {
        return inMemoryRegistry.get(bikeId, accountId);
    }

    @Override
    public Set<WebSocketConnection> getAllByBikeId(String bikeId) {
        return inMemoryRegistry.getAllByBikeId(bikeId);
    }

    @Override
    public void unregisterAllByBikeId(String bikeId) {
        inMemoryRegistry.unregisterAllByBikeId(bikeId);
        try {
            redisAdapter.unregisterAllByBikeId(bikeId);
        } catch (Exception e) {
            log.warn("[RedisSync] Failed to unregister all by bikeId={}", bikeId, e);
        }
    }

    @Override
    public Optional<WebSocketConnection> getByAccountId(Long accountId) {
        return inMemoryRegistry.getByAccountId(accountId);
    }

    @Override
    public Optional<WebSocketConnection> getByBikeIdsAndAccountId(Set<String> bikeIds, Long accountId) {
        return inMemoryRegistry.getByBikeIdsAndAccountId(bikeIds, accountId);
    }

    @Override
    public Set<WebSocketConnection> getAllConnections() {
        return inMemoryRegistry.getAllConnections();
    }

    @Override
    public void closeIfInactive(Long accountId) {
        inMemoryRegistry.closeIfInactive(accountId);
    }

    @Override
    public void forceRemoveAccountSession() {
        Set<Long> allAccountIds = inMemoryRegistry.getAllAccountIds();

        for (Long accountId : allAccountIds) {
            Optional<WebSocketConnection> connOpt = inMemoryRegistry.getByAccountId(accountId);

            if (connOpt.isEmpty()) continue;

            WebSocketConnection conn = connOpt.get();
            Set<String> redisBikes = redisAdapter.findAllBikesByAccountId(accountId);
            boolean isOpen = conn.isOpen();
            boolean hasRedisMapping = redisBikes != null && !redisBikes.isEmpty();

            if (!isOpen && !hasRedisMapping) {
                inMemoryRegistry.forceRemoveAccountSession(accountId);
            }
        }
    }

    @Override
    public void forceRemoveSession(List<String> rentBikeIds) {
        inMemoryRegistry.forceRemoveSessions(rentBikeIds);
        redisAdapter.forceRemoveSessions(rentBikeIds);
    }
}
