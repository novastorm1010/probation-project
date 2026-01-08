package com.vncdc.probation.service;


import com.sun.jdi.request.DuplicateRequestException;
import com.vncdc.probation.common.MessageUtils;
import com.vncdc.probation.dto.request.TopUpRequest;
import com.vncdc.probation.dto.response.TopUpResponse;
import com.vncdc.probation.error.BussinessException;
import com.vncdc.probation.error.ResourceNotFoundException;
import com.vncdc.probation.model.PaymentEntry;
import com.vncdc.probation.model.Wallet;
import com.vncdc.probation.repository.PaymentEntryRepository;
import com.vncdc.probation.repository.WalletRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WalletService {
    private final WalletRepository walletRepository;
    private final PaymentEntryRepository paymentEntryRepository;

    @Transactional
    public TopUpResponse topup(TopUpRequest req) {

        if (req.getAmount() == null || req.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BussinessException(MessageUtils.getMessage("TOPUP_001"));
        }

        if (req.getRequestId() == null) {
            throw new BussinessException(MessageUtils.getMessage("REQUEST_001"));
        }

        Optional<PaymentEntry> existed = paymentEntryRepository.findByRequestId(req.getRequestId());
        if (existed.isPresent()) {
            throw new BussinessException(MessageUtils.getMessage("TOPUP_002"));
        }

        Wallet wallet = walletRepository.findByUserId(req.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(MessageUtils.getMessage("WALLET_001")));

        BigDecimal newBalance = wallet.getBalance().add(req.getAmount());
        wallet.setBalance(newBalance);
        wallet.setUpdatedAt(LocalDateTime.now());
        Wallet savedWallet = walletRepository.save(wallet);

        PaymentEntry entry = PaymentEntry.builder()
                .userId(req.getUserId())
                .amount(req.getAmount())
                .drCrInd("C")
                .balanceAfter(newBalance)
                .createdAt(LocalDateTime.now())
                .requestId(req.getRequestId())
                .build();

        PaymentEntry savedEntry = paymentEntryRepository.save(entry);

        return TopUpResponse.builder()
                .wallet(savedWallet.toDomain())
                .paymentEntry(savedEntry.toDomain())
                .build();
    }

}
