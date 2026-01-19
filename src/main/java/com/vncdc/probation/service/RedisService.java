package com.vncdc.probation.service;

import com.vncdc.probation.repository.RedisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class RedisService {

    private final RedisRepository redisRepository;

    public boolean rateLimitByUserId(Long userId){
        return redisRepository.rateLimitByUserId(userId);
    }

    public boolean checkExistedRequest(String requestId) {
        return redisRepository.checkExistedRequest(requestId);
    }

    public boolean tryReserveUser(Long userId, LocalDate reservationDate){
        return redisRepository.tryReserveUser(userId, reservationDate);
    }

    public void releaseUser(Long userId, LocalDate reservationDate) {
        redisRepository.releaseUser(userId, reservationDate);
    }

    public boolean isUserReserved(Long userId, LocalDate reservationDate) {
        return redisRepository.isUserReserved(userId, reservationDate);
    }

    public boolean tryLockParking(Integer slotId, LocalDate date) {
        return  redisRepository.tryLockParking(slotId, date);
    }

    public void releaseParkingLock(Integer slotId, LocalDate date) {
        redisRepository.releaseParkingLock(slotId, date);
    }

    public void markParkingReserved(Integer slotId, LocalDate date) {
        redisRepository.markParkingReserved(slotId, date);
    }

    public boolean isParkingReserved(Integer slotId, LocalDate date) {
        return redisRepository.isParkingReserved(slotId, date);
    }

}
