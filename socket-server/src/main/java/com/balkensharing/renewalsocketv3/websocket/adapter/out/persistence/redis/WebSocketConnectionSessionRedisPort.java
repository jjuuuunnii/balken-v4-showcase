package com.balkensharing.renewalsocketv3.websocket.adapter.out.persistence.redis;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class WebSocketConnectionSessionRedisPort {

    private static final String PREFIX = "bike_connect_session:";
    private static final String BIKE_KEY_PREFIX = PREFIX + "bike:";      // bikeId → accountIds
    private static final String ACCOUNT_KEY_PREFIX = PREFIX + "account:"; // accountId → bikeIds

    private final RedisTemplate<String, String> redisTemplate;

    /** bike ↔ account 매핑 */
    public void linkBikeToSession(Long accountId, String bikeId) {
        RedisSerializer<String> serializer = redisTemplate.getStringSerializer();
        redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
            byte[] accountKey = serialize(serializer, getAccountKey(accountId));
            byte[] accountVal = serialize(serializer, bikeId);
            byte[] bikeKey = serialize(serializer, getBikeKey(bikeId));
            byte[] bikeVal = serialize(serializer, accountId.toString());
            connection.setCommands().sAdd(accountKey, accountVal);
            connection.setCommands().sAdd(bikeKey, bikeVal);
            return null;
        });
    }

    /** 매핑 해제 */
    public void unregister(Long accountId, String bikeId) {
        RedisSerializer<String> serializer = redisTemplate.getStringSerializer();
        redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
            byte[] accountKey = serialize(serializer, getAccountKey(accountId));
            byte[] accountVal = serialize(serializer, bikeId);
            byte[] bikeKey = serialize(serializer, getBikeKey(bikeId));
            byte[] bikeVal = serialize(serializer, accountId.toString());
            connection.setCommands().sRem(bikeKey, bikeVal);
            connection.setCommands().sRem(accountKey, accountVal);
            return null;
        });
        cleanupEmptyKeys(accountId, Set.of(bikeId));
    }

    /** bikeId에 연결된 모든 accountId 매핑 해제 */
    public void unregisterAllByBikeId(String bikeId) {
        String bikeKey = getBikeKey(bikeId);
        Set<String> accountIds = redisTemplate.opsForSet().members(bikeKey);
        if (accountIds == null || accountIds.isEmpty()) {
            return;
        }

        RedisSerializer<String> serializer = redisTemplate.getStringSerializer();
        redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
            byte[] bikeKeyBytes = serialize(serializer, bikeKey);
            for (String accountId : accountIds) {
                connection.setCommands().sRem(
                        serialize(serializer, getAccountKey(Long.parseLong(accountId))),
                        serialize(serializer, bikeId)
                );
                connection.setCommands().sRem(bikeKeyBytes, serialize(serializer, accountId));
            }
            return null;
        });

        for (String accountId : accountIds) {
            cleanupEmptyKeys(Long.parseLong(accountId), Set.of(bikeId));
        }
    }

    /** accountId에 연결된 모든 bikeId 조회 */
    public Set<String> findAllBikesByAccountId(Long accountId) {
        String accountKey = getAccountKey(accountId);
        Set<String> bikes = redisTemplate.opsForSet().members(accountKey);
        return bikes != null ? bikes : Set.of();
    }

    /** rentBikeIds에 없는 세션 강제 제거 */
    public void forceRemoveSessions(List<String> rentBikeIds) {

        RedisSerializer<String> serializer = redisTemplate.getStringSerializer();

        // 0️⃣ 대여 중인 자전거가 하나도 없으면 → 전부 제거
        if (rentBikeIds == null || rentBikeIds.isEmpty()) {

            Set<String> accountKeys = redisTemplate.keys(ACCOUNT_KEY_PREFIX + "*");
            if (accountKeys.isEmpty()) return;

            for (String accountKey : accountKeys) {
                Long accountId = extractAccountId(accountKey);

                Set<String> subscribedBikes = redisTemplate.opsForSet().members(accountKey);
                if (subscribedBikes == null || subscribedBikes.isEmpty()) {
                    redisTemplate.unlink(accountKey);
                    continue;
                }

                redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
                    for (String bikeId : subscribedBikes) {
                        connection.setCommands().sRem(
                                serialize(serializer, getBikeKey(bikeId)),
                                serialize(serializer, accountId.toString())
                        );
                    }
                    connection.keyCommands().unlink(serialize(serializer, accountKey));
                    return null;
                });

                cleanupEmptyBikeKeys(subscribedBikes);
            }
            return;
        }

        // ================== 기존 부분 유지 ==================

        Set<String> rentBikeIdSet = Set.copyOf(rentBikeIds);

        Set<String> accountKeys = redisTemplate.keys(ACCOUNT_KEY_PREFIX + "*");
        if (accountKeys.isEmpty()) return;

        for (String accountKey : accountKeys) {
            Long accountId = extractAccountId(accountKey);

            Set<String> subscribedBikes = redisTemplate.opsForSet().members(accountKey);
            if (subscribedBikes == null || subscribedBikes.isEmpty()) {
                redisTemplate.unlink(accountKey);
                continue;
            }

            boolean shouldKeep = false;
            for (String bikeId : subscribedBikes) {
                if (rentBikeIdSet.contains(bikeId)) {
                    shouldKeep = true;
                    break;
                }
            }

            if (shouldKeep) continue;

            redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
                for (String bikeId : subscribedBikes) {
                    connection.setCommands().sRem(
                            serialize(serializer, getBikeKey(bikeId)),
                            serialize(serializer, accountId.toString())
                    );
                }
                connection.keyCommands().unlink(serialize(serializer, accountKey));
                return null;
            });

            cleanupEmptyBikeKeys(subscribedBikes);
        }
    }



    /** ================= PRIVATE ================= */
    private void cleanupEmptyKeys(Long accountId, Set<String> bikeIds) {
        RedisSerializer<String> serializer = redisTemplate.getStringSerializer();
        redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
            for (String bikeId : bikeIds) {
                String bikeKey = getBikeKey(bikeId);
                if (isKeyEmpty(bikeKey)) {
                    connection.keyCommands().unlink(serialize(serializer, bikeKey));
                }
            }
            String accountKey = getAccountKey(accountId);
            if (isKeyEmpty(accountKey)) {
                connection.keyCommands().unlink(serialize(serializer, accountKey));
            }
            return null;
        });
    }

    private void cleanupEmptyBikeKeys(Set<String> bikeIds) {
        RedisSerializer<String> serializer = redisTemplate.getStringSerializer();

        redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
            for (String bikeId : bikeIds) {
                String bikeKey = getBikeKey(bikeId);
                Long size = redisTemplate.opsForSet().size(bikeKey);
                if (size == null || size == 0) {
                    connection.keyCommands().unlink(serialize(serializer, bikeKey));
                }
            }
            return null;
        });
    }

    private Long extractAccountId(String accountKey) {
        return Long.parseLong(accountKey.substring(ACCOUNT_KEY_PREFIX.length()));
    }

    private boolean isKeyEmpty(String key) {
        Long size = redisTemplate.opsForSet().size(key);
        return size == null || size == 0;
    }

    private byte[] serialize(RedisSerializer<String> serializer, String value) {
        return Objects.requireNonNull(serializer.serialize(value));
    }

    private String getBikeKey(String bikeId) {
        return BIKE_KEY_PREFIX + bikeId;
    }

    private String getAccountKey(Long accountId) {
        return ACCOUNT_KEY_PREFIX + accountId;
    }
}
