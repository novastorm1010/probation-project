package com.vncdc.probation.controller;

import com.vncdc.probation.dto.request.TopUpRequest;
import com.vncdc.probation.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/wallets")
public class WalletController {
    private final WalletService walletService;

    @PostMapping("/topup")
    public ResponseEntity<?> topup(@RequestBody TopUpRequest req) {
        return ResponseEntity.ok(walletService.topup(req));
    }
}
