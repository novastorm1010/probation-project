package com.vncdc.probation.service;

import com.vncdc.probation.common.MessageUtils;
import com.vncdc.probation.dto.ReservationDTO;
import com.vncdc.probation.dto.request.ReservationRequest;
import com.vncdc.probation.error.BussinessException;
import com.vncdc.probation.error.ResourceNotFoundException;
import com.vncdc.probation.model.PaymentEntry;
import com.vncdc.probation.model.Reservation;
import com.vncdc.probation.model.User;
import com.vncdc.probation.model.Wallet;
import com.vncdc.probation.repository.PaymentEntryRepository;
import com.vncdc.probation.repository.ReservationRepository;
import com.vncdc.probation.repository.UserRepository;
import com.vncdc.probation.repository.WalletRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
public class ReservationService {
    private final WalletRepository walletRepository;
    private final ReservationRepository reservationRepository;
    private final PaymentEntryRepository paymentEntryRepository;
    private final UserRepository userRepository;

    private static final BigDecimal PRICE = BigDecimal.valueOf(10);

    @Transactional
    public ReservationDTO reserve(ReservationRequest req) {
//        LocalTime now = LocalTime.now();
//
//        LocalTime openTime = LocalTime.of(12, 0);
//
//        if (now.isBefore(openTime)) {
//            throw new BussinessException(
//                    MessageUtils.getMessage("RESERVATION_005")
//            );
//        }

        if (paymentEntryRepository.existsByRequestId(req.getRequestId())) {
            throw new BussinessException(MessageUtils.getMessage("RESERVATION_001"));
        }

        User user = userRepository.findById(req.getUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(MessageUtils.getMessage("USER_001"))
                );

        Wallet wallet = walletRepository.findByUserId(req.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(MessageUtils.getMessage("WALLET_001")));

        if (wallet.getBalance().compareTo(PRICE) < 0) {
            throw new BussinessException(MessageUtils.getMessage("RESERVATION_002"));
        }

        LocalDate reservationDate = LocalDate.now().plusDays(1);

        if (reservationRepository.existsByUserIdAndReservationDate(
                req.getUserId(), reservationDate)) {
            throw new BussinessException(MessageUtils.getMessage("RESERVATION_003"));
        }

        if (reservationRepository.existsByParkingSpaceIdAndReservationDate(
                req.getParkingSpaceId(), reservationDate)) {
            throw new BussinessException(MessageUtils.getMessage("RESERVATION_004"));
        }



        Reservation reservation;

        try {
            reservation = reservationRepository.save(
                    Reservation.builder()
                            .userId(req.getUserId())
                            .parkingSpaceId(req.getParkingSpaceId())
                            .reservationDate(reservationDate)
                            .price(PRICE)
                            .licensePlate(user.getLicensePlate())
                            .createdAt(LocalDateTime.now())
                            .build()
            );

        } catch (DataIntegrityViolationException ex) {

            throw new BussinessException(MessageUtils.getMessage("RESERVATION_003_OR_004"));
        }

        wallet.setBalance(wallet.getBalance().subtract(PRICE));
        wallet.setUpdatedAt(LocalDateTime.now());
        walletRepository.save(wallet);

        PaymentEntry entry = PaymentEntry.builder()
                .userId(req.getUserId())
                .amount(PRICE.negate())
                .drCrInd("D")
                .referenceId(reservation.getId())
                .balanceAfter(wallet.getBalance())
                .createdAt(LocalDateTime.now())
                .requestId(req.getRequestId())
                .build();

        paymentEntryRepository.save(entry);

        return reservation.toDomain();
    }

}
