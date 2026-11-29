package com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.persistence;

import com.balkensharing.renewalbalkenv3.common.exception.definition.ErrorCode;
import com.balkensharing.renewalbalkenv3.common.exception.type.CommonException;
import com.balkensharing.renewalbalkenv3.common.exception.type.ExternalServerException;
import com.balkensharing.renewalbalkenv3.common.utility.JsonParseUtil;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.adapter.out.persistence.redis.RentalSessionRedisEntity;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.CheckRentalSessionPort;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.CommandRentalSessionPort;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.LoadRentalSessionPort;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.application.port.out.RentalSessionPersistencePort;
import com.balkensharing.renewalbalkenv3.rental.core.rentalsession.domain.aggregate.RentalSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class RentalSessionPersistenceAdapter implements
        RentalSessionPersistencePort,
        LoadRentalSessionPort,
        CheckRentalSessionPort,
        CommandRentalSessionPort
{

    private static final String PREFIX = "rental_sessions:";
    private static final String BIKE_KEY_PREFIX = PREFIX + "bike:";
    private static final String ACCOUNT_KEY_PREFIX = PREFIX + "account:";

    private final RedisTemplate<String, String> redisTemplate;
    private final RentalSessionMapper rentalSessionMapper;

    /**
     * ================================== LOAD ==================================
     */
    @Override
    public RentalSession loadRentalSessionByBikeIdOrElseNull(String bikeId) {
        try {
            String json = redisTemplate.opsForValue().get(generateBikeKey(bikeId));
            return toDomainSafely(json);
        } catch (Exception e) {
            log.error("Redis 대여 세션 조회 실패(bikeId): {}", e.getMessage(), e);
            throw new CommonException(ErrorCode.EXTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public RentalSession loadRentalSessionByUserIdOrElseNull(Long accountId) {
        try {
            String bikeId = redisTemplate.opsForValue().get(generateAccountKey(accountId));
            if (bikeId == null) return null;
            return loadRentalSessionByBikeIdOrElseNull(bikeId);
        } catch (Exception e) {
            log.error("Redis 대여 세션 조회 실패(userId): {}", e.getMessage(), e);
            throw new CommonException(ErrorCode.EXTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public List<RentalSession> loadRentalSessionsBySupervisorId(Long supervisorId) {
        try {
            String accountKey = generateAccountKey(supervisorId);
            Set<String> bikeIds = redisTemplate.opsForSet().members(accountKey);

            if (bikeIds == null || bikeIds.isEmpty()) {
                return List.of();
            }

            List<String> keys = bikeIds.stream()
                    .map(this::generateBikeKey)
                    .toList();

            List<String> jsonValues = redisTemplate.opsForValue().multiGet(keys);
            if (jsonValues == null) return List.of();

            return jsonValues.stream()
                    .map(this::toDomainSafely)
                    .filter(Objects::nonNull)
                    .toList();
        } catch (Exception e) {
            log.error("Redis 대여 세션 조회 실패(supervisorId={}): {}", supervisorId, e.getMessage(), e);
            throw new CommonException(ErrorCode.EXTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public List<RentalSession> loadAllRentalSessions() {
        try {
            List<RentalSession> sessions = new ArrayList<>();

            ScanOptions options = ScanOptions.scanOptions()
                    .match(BIKE_KEY_PREFIX + "*")
                    .count(500)
                    .build();

            try (Cursor<byte[]> cursor = Objects.requireNonNull(
                            redisTemplate.getConnectionFactory())
                    .getConnection()
                    .keyCommands()
                    .scan(options)) {

                while (cursor.hasNext()) {
                    String key = new String(cursor.next());
                    String json = redisTemplate.opsForValue().get(key);
                    RentalSession session = toDomainSafely(json);
                    if (session != null) sessions.add(session);
                }
            }

            return sessions;
        } catch (Exception e) {
            log.error("Redis 모든 대여 세션 조회 실패: {}", e.getMessage(), e);
            throw new CommonException(ErrorCode.EXTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public List<RentalSession> loadRentalSessionsByBikeIds(List<String> bikeIds) {
        try {
            if (bikeIds == null || bikeIds.isEmpty()) return List.of();

            List<String> keys = bikeIds.stream()
                    .map(this::generateBikeKey)
                    .toList();

            List<String> values = redisTemplate.opsForValue().multiGet(keys);
            if (values == null) return List.of();

            return values.stream()
                    .map(this::toDomainSafely)
                    .filter(Objects::nonNull)
                    .toList();
        } catch (Exception e) {
            log.error("Redis 대여 세션 다건 조회 실패: {}", e.getMessage(), e);
            throw new CommonException(ErrorCode.EXTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public List<String> loadAllRentalSessionBikeIds() {
        try {
            List<String> bikeIds = new ArrayList<>();

            ScanOptions options = ScanOptions.scanOptions()
                    .match(BIKE_KEY_PREFIX + "*")
                    .count(500)
                    .build();

            try (Cursor<byte[]> cursor = Objects.requireNonNull(
                            redisTemplate.getConnectionFactory())
                    .getConnection()
                    .keyCommands()
                    .scan(options)) {

                while (cursor.hasNext()) {
                    String key = new String(cursor.next());
                    String bikeId = key.substring(BIKE_KEY_PREFIX.length());
                    bikeIds.add(bikeId);
                }
            }

            return bikeIds;
        } catch (Exception e) {
            log.error("Redis 모든 대여 세션 자전거 ID 조회 실패: {}", e.getMessage(), e);
            throw new CommonException(ErrorCode.EXTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public RentalSession loadRentalSessionsByBikeIdOrElseThrow(String bikeId) {
        RentalSession session = loadRentalSessionByBikeIdOrElseNull(bikeId);
        if (session == null) throw new CommonException(ErrorCode.NOT_FOUND_RENTAL_SESSION);
        return session;
    }

    @Override
    public RentalSession loadRentalSessionByUserIdOrElseThrow(Long accountId) {
        RentalSession session = loadRentalSessionByUserIdOrElseNull(accountId);
        if (session == null) throw new CommonException(ErrorCode.NOT_FOUND_RENTAL_SESSION);
        return session;
    }

    /**
     * ================================== SAVE/UPDATE ==================================
     */
    @Override
    public void saveRentalSession(RentalSession domain) {
        try {
            String bikeKey = generateBikeKey(domain.getBikeId());
            String accountKey = generateAccountKey(domain.getRentalInfo().rentalAccountId());
            RentalSessionRedisEntity entity = rentalSessionMapper.toEntity(domain);
            String json = JsonParseUtil.convertFromObjectToJson(entity);

            // bikeId → full 세션 저장
            redisTemplate.opsForValue().set(bikeKey, json);

            // supervisor / user 분기
            if (domain.isRentedBySupervisor()) {
                redisTemplate.opsForSet().add(accountKey, domain.getBikeId());
            } else {
                redisTemplate.opsForValue().set(accountKey, domain.getBikeId());
            }

        } catch (Exception e) {
            log.error("Redis 저장 실패: {}", e.getMessage(), e);
            throw new CommonException(ErrorCode.EXTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public void createRentalSession(RentalSession rentalSession) {
        try {
            String bikeKey = generateBikeKey(rentalSession.getBikeId());
            String accountKey = generateAccountKey(rentalSession.getRentalInfo().rentalAccountId());
            RentalSessionRedisEntity entity = rentalSessionMapper.toEntity(rentalSession);
            String json = JsonParseUtil.convertFromObjectToJson(entity);

            // bikeId → full 세션 저장
            redisTemplate.opsForValue().set(bikeKey, json);

            // supervisor / user 분기
            if (rentalSession.isRentedBySupervisor()) {
                redisTemplate.opsForSet().add(accountKey, rentalSession.getBikeId());
            } else {
                redisTemplate.opsForValue().set(accountKey, rentalSession.getBikeId());
            }

        } catch (Exception e) {
            log.error("Redis 저장 실패: {}", e.getMessage(), e);
            throw new ExternalServerException(ErrorCode.EXTERNAL_SERVER_ERROR, "데이터 저장 실패");
        }
    }

    @Override
    public void updateRentalSession(RentalSession domain) {
        try {
            String bikeKey = generateBikeKey(domain.getBikeId());
            String accountKey = generateAccountKey(domain.getRentalInfo().rentalAccountId());

            if (!redisTemplate.hasKey(bikeKey)) {
                throw new CommonException(ErrorCode.NOT_FOUND_RENTAL_SESSION);
            }

            RentalSessionRedisEntity entity = rentalSessionMapper.toEntity(domain);
            String json = JsonParseUtil.convertFromObjectToJson(entity);

            redisTemplate.opsForValue().set(bikeKey, json);

            if (domain.isRentedBySupervisor()) {
                redisTemplate.opsForSet().add(accountKey, domain.getBikeId());
            } else {
                redisTemplate.opsForValue().set(accountKey, domain.getBikeId());
            }
        } catch (Exception e) {
            log.error("Redis 업데이트 실패: {}", e.getMessage(), e);
            throw new ExternalServerException(ErrorCode.EXTERNAL_SERVER_ERROR, "데이터 저장 실패");
        }
    }

    /**
     * ================================== DELETE ==================================
     */
    @Override
    public void deleteRentalSession(RentalSession rentalSession) {
        try {
            String bikeKey = generateBikeKey(rentalSession.getBikeId());
            String accountKey = generateAccountKey(rentalSession.getRentalInfo().rentalAccountId());

            redisTemplate.delete(bikeKey);

            if (rentalSession.isRentedBySupervisor()) {
                redisTemplate.opsForSet().remove(accountKey, rentalSession.getBikeId());
            } else {
                redisTemplate.delete(accountKey);
            }

        } catch (Exception e) {
            log.error("Redis 삭제 실패: {}", e.getMessage(), e);
            throw new CommonException(ErrorCode.EXTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public void deleteRentalSessionByBikeId(String bikeId) {
        try {
            RentalSession rentalSession = loadRentalSessionByBikeIdOrElseNull(bikeId);
            redisTemplate.delete(generateBikeKey(bikeId));

            if (rentalSession != null) {
                String accountKey = generateAccountKey(rentalSession.getRentalInfo().rentalAccountId());
                if (rentalSession.isRentedBySupervisor()) {
                    redisTemplate.opsForSet().remove(accountKey, bikeId);
                } else {
                    redisTemplate.delete(accountKey);
                }
            }
        } catch (Exception e) {
            log.error("Redis 삭제 실패(bikeId): {}", e.getMessage(), e);
            throw new CommonException(ErrorCode.EXTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public boolean checkRentalSessionExistsByBikeId(String bikeId) {
        try {
            return redisTemplate.hasKey(generateBikeKey(bikeId));
        } catch (Exception e) {
            log.error("Redis 대여 세션 존재 여부 확인 실패: {}", e.getMessage(), e);
            throw new CommonException(ErrorCode.EXTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public Optional<RentalSession> loadRentalSessionByUserId(Long userId) {
        try {
            String bikeId = redisTemplate.opsForValue().get(generateAccountKey(userId));
            if (bikeId == null) return Optional.empty();
            String json = redisTemplate.opsForValue().get(generateBikeKey(bikeId));
            return toDomainSafelyOptional(json);
        } catch (Exception e) {
            log.error("Redis 대여 세션 조회 실패(userId): {}", e.getMessage(), e);
            throw new CommonException(ErrorCode.EXTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public List<RentalSession> loadAllRentalSessionsBySupervisorId(Long supervisorId) {
        try {
            String accountKey = generateAccountKey(supervisorId);
            Set<String> bikeIds = redisTemplate.opsForSet().members(accountKey);

            if (bikeIds == null || bikeIds.isEmpty()) {
                return List.of();
            }

            List<String> keys = bikeIds.stream()
                    .map(this::generateBikeKey)
                    .toList();

            List<String> jsonValues = redisTemplate.opsForValue().multiGet(keys);
            if (jsonValues == null) return List.of();

            return jsonValues.stream()
                    .map(this::toDomainSafely)
                    .filter(Objects::nonNull)
                    .toList();
        } catch (Exception e) {
            log.error("Redis 대여 세션 조회 실패(supervisorId={}): {}", supervisorId, e.getMessage(), e);
            throw new CommonException(ErrorCode.EXTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public Optional<RentalSession> loadRentalSessionByBikeId(String bikeId) {
        try {
            String json = redisTemplate.opsForValue().get(generateBikeKey(bikeId));
            return toDomainSafelyOptional(json);
        } catch (Exception e) {
            log.error("Redis 대여 세션 조회 실패(bikeId): {}", e.getMessage(), e);
            throw new CommonException(ErrorCode.EXTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public boolean existsByUserId(Long userId) {
        try {
            String bikeId = redisTemplate.opsForValue().get(generateAccountKey(userId));
            if (bikeId == null) return false;
            return redisTemplate.hasKey(generateBikeKey(bikeId));
        } catch (Exception e) {
            log.error("Redis 대여 세션 존재 여부 확인 실패: {}", e.getMessage(), e);
            throw new CommonException(ErrorCode.EXTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public boolean existsByBikeId(String bikeId) {
        try {
            return redisTemplate.hasKey(generateBikeKey(bikeId));
        } catch (Exception e) {
            log.error("Redis 대여 세션 존재 여부 확인 실패: {}", e.getMessage(), e);
            throw new CommonException(ErrorCode.EXTERNAL_SERVER_ERROR);
        }
    }

    /**
     * ============================= PRIVATE METHODS =============================
     */
    private RentalSession toDomainSafely(String json) {
        if (json == null) return null;
        try {
            RentalSessionRedisEntity entity =
                    JsonParseUtil.convertFromMessageToClass(json, RentalSessionRedisEntity.class);
            return rentalSessionMapper.toDomain(entity);
        } catch (Exception e) {
            log.warn("Redis JSON 역직렬화 실패: {}", e.getMessage());
            return null;
        }
    }

    private Optional<RentalSession> toDomainSafelyOptional(String json) {
        if (json == null) return Optional.empty();
        try {
            RentalSessionRedisEntity entity =
                    JsonParseUtil.convertFromMessageToClass(json, RentalSessionRedisEntity.class);
            return Optional.ofNullable(rentalSessionMapper.toDomain(entity));
        } catch (Exception e) {
            log.warn("Redis JSON 역직렬화 실패: {}", e.getMessage());
            return Optional.empty();
        }
    }

    private String generateBikeKey(String bikeId) {
        return BIKE_KEY_PREFIX + bikeId;
    }

    private String generateAccountKey(Long accountId) {
        return ACCOUNT_KEY_PREFIX + accountId;
    }
}
