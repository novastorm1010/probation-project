package com.vncdc.probation.controller;

import com.vncdc.probation.dto.request.ReservationRequest;
import com.vncdc.probation.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService reservationService;

    @PostMapping("/reserve")
    public ResponseEntity<?> reserve(@RequestBody ReservationRequest req) {
        return ResponseEntity.ok(reservationService.reserve(req));
    }
}
