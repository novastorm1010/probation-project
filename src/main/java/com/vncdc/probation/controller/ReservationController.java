package com.vncdc.probation.controller;

import com.vncdc.probation.common.MessageUtils;
import com.vncdc.probation.dto.request.ReservationRequest;
import com.vncdc.probation.error.BussinessException;
import com.vncdc.probation.service.RedisService;
import com.vncdc.probation.service.ReservationRequestService;
import com.vncdc.probation.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationRequestService reservationRequestService;
    private final RedisService redisService;

    @PostMapping("/reserve")
    public ResponseEntity<?> reserve(@RequestBody ReservationRequest req) throws Exception {

        if (!redisService.rateLimitByUserId(req.getUserId())) {
            throw new BussinessException(MessageUtils.getMessage("USER_002"));
        }

        if (!redisService
                .tryReserveUser(req.getUserId(), LocalDate.now().plusDays(1))) {
            throw new BussinessException(MessageUtils.getMessage("RESERVATION_003"));
        }

        LocalDate reservationDate = LocalDate.now().plusDays(1);

        try {
            if (redisService.checkExistedRequest(req.getRequestId())) {
                throw new BussinessException(MessageUtils.getMessage("RESERVATION_001"));
            }

            if (redisService.isParkingReserved(req.getParkingSpaceId(), reservationDate)) {
                throw new BussinessException(MessageUtils.getMessage("RESERVATION_004"));
            }

            return ResponseEntity.accepted().body(reservationRequestService.create(req));

        } catch (Exception ex) {
            redisService.releaseUser(req.getUserId(), reservationDate);
            throw ex;
        }

    }
}
