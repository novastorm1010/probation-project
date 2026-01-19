package com.vncdc.probation.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;


@Repository
@RequiredArgsConstructor
public class RedisRepository {

    private final StringRedisTemplate redis;

    private static final String RESERVED_VALUE = "RESERVED";
    private static final Duration DEFAULT_TTL = Duration.ofSeconds(60);

    private static final String USER_KEY_PREFIX = "parking:user:";
    private static final String PARKING_LOCK_PREFIX = "parking:lock:";
    private static final String PARKING_FINAL_PREFIX = "parking:reserved:";


    public boolean rateLimitByUserId(Long userId) {
        String key = "booking:rate:" + userId;
        Long count = redis.opsForValue().increment(key);
        if (count == 1) {
            redis.expire(key, Duration.ofSeconds(1));
        }
        return count <= 5;
    }


    public boolean checkExistedRequest(String requestId) {
        return Boolean.FALSE.equals(redis.opsForValue()
                .setIfAbsent(
                        "booking:req:" + requestId,
                        "1",
                        Duration.ofMinutes(5)
                ));
    }

    public boolean tryReserveUser(Long userId, LocalDate reservationDate) {
        String key = buildKeyUser(userId, reservationDate);
        Duration ttl = calculateTtl(reservationDate);

        return Boolean.TRUE.equals(
                redis.opsForValue().setIfAbsent(key, "RESERVED", ttl)
        );
    }

    public void releaseUser(Long userId, LocalDate reservationDate) {
        redis.delete(buildKeyUser(userId, reservationDate));
    }

    public boolean isUserReserved(Long userId, LocalDate reservationDate) {
        return redis.hasKey(buildKeyUser(userId, reservationDate));
    }

    private String buildKeyUser(Long userId, LocalDate date) {
        return USER_KEY_PREFIX + userId + ":reserved:" + date;
    }

    private Duration calculateTtl(LocalDate reservationDate) {
        LocalDateTime expireAt =
                reservationDate.atTime(20, 0);

        return Duration.between(LocalDateTime.now(), expireAt);
    }

    public boolean tryLockParking(Integer slotId, LocalDate date) {
        String key = PARKING_LOCK_PREFIX + date + ":" + slotId;
        return Boolean.TRUE.equals(
                redis.opsForValue().setIfAbsent(key, "LOCK", Duration.ofSeconds(2))
        );
    }

    public void releaseParkingLock(Integer slotId, LocalDate date) {
        redis.delete(PARKING_LOCK_PREFIX + date + ":" + slotId);
    }

    public void markParkingReserved(Integer slotId, LocalDate date) {
        String key = PARKING_FINAL_PREFIX + date + ":" + slotId;
        redis.opsForValue().set(key, "RESERVED", calculateTtl(date));
    }

    public boolean isParkingReserved(Integer slotId, LocalDate date) {
        return redis.hasKey(PARKING_FINAL_PREFIX + date + ":" + slotId);
    }
}
