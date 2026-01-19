package com.vncdc.probation.service;

import com.vncdc.probation.common.MessageUtils;
import com.vncdc.probation.dto.ReservationDTO;
import com.vncdc.probation.dto.request.ReservationRequest;
import com.vncdc.probation.enumeration.ReservationProcessResult;
import com.vncdc.probation.error.BussinessException;
import com.vncdc.probation.error.ResourceNotFoundException;
import com.vncdc.probation.error.SystemRetryableException;
import com.vncdc.probation.infras.event.ReservationFailedEvent;
import com.vncdc.probation.infras.event.ReservationSuccessEvent;
import com.vncdc.probation.infras.pubsub.ReservationPublisher;
import com.vncdc.probation.model.*;
import com.vncdc.probation.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationService {
    private final WalletRepository walletRepository;
    private final ReservationRepository reservationRepository;
    private final PaymentEntryRepository paymentEntryRepository;
    private final UserRepository userRepository;
    private final ReservationRequestRepository requestRepository;
    private final RedisService  redisService;
    private final ApplicationEventPublisher eventPublisher;


    private static final BigDecimal PRICE = BigDecimal.valueOf(10);

    private final LocalDate RESERVATION_DATE = LocalDate.now().plusDays(1);


    @Transactional
    public ReservationProcessResult reserve(String  requestId) {
//        LocalTime now = LocalTime.now();
//
//        LocalTime openTime = LocalTime.of(8, 0);
//
//        if (now.isBefore(openTime)) {
//            throw new BussinessException(
//                    MessageUtils.getMessage("RESERVATION_005")
//            );
//        }



        ReservationRequestEntity req =
                requestRepository.findById(requestId)
                        .orElseThrow(() ->
                                new BussinessException(MessageUtils.getMessage("RESERVATION_006"))
                        );

        if (req.isFinal()) {
            return ReservationProcessResult.IGNORED;
        }

        req.markProcessing();

        if (!redisService.tryLockParking(req.getParkingSpaceId(), RESERVATION_DATE)) {
            return ReservationProcessResult.SYSTEM_RETRY;
        }

        try{

            if (paymentEntryRepository.existsByRequestId(req.getRequestId())) {
                log.error(MessageUtils.getMessage("RESERVATION_001"));
                redisService.releaseUser(req.getUserId(), RESERVATION_DATE);

                throw new BussinessException(MessageUtils.getMessage("RESERVATION_001"));
            }

            if (redisService.isParkingReserved(req.getParkingSpaceId(), RESERVATION_DATE)) {
                req.markFailed(MessageUtils.getMessage("RESERVATION_004"));
                throw new BussinessException(MessageUtils.getMessage("RESERVATION_004"));

            }

            if (reservationRepository.existsByParkingSpaceIdAndReservationDate(
                    req.getParkingSpaceId(), RESERVATION_DATE)) {
                log.error(MessageUtils.getMessage("RESERVATION_004"));
                redisService.releaseUser(req.getUserId(), RESERVATION_DATE);
                throw new BussinessException(MessageUtils.getMessage("RESERVATION_004"));
            }

            User user = userRepository.findById(req.getUserId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(MessageUtils.getMessage("USER_001"))
                    );

            Wallet wallet = walletRepository.findByUserId(req.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException(MessageUtils.getMessage("WALLET_001")));

            if (wallet.getBalance().compareTo(PRICE) < 0) {
                log.error(MessageUtils.getMessage("RESERVATION_002"));
                redisService.releaseUser(req.getUserId(), RESERVATION_DATE);
                throw new BussinessException(MessageUtils.getMessage("RESERVATION_002"));
            }

            if (reservationRepository.existsByUserIdAndReservationDate(
                    req.getUserId(), RESERVATION_DATE)) {
                log.error(MessageUtils.getMessage("RESERVATION_003"));

                throw new BussinessException(MessageUtils.getMessage("RESERVATION_003"));
            }

            Reservation  reservation = Reservation.builder()
                                        .userId(req.getUserId())
                                        .parkingSpaceId(req.getParkingSpaceId())
                                        .reservationDate(RESERVATION_DATE)
                                        .price(PRICE)
                                        .licensePlate(user.getLicensePlate())
                                        .createdAt(LocalDateTime.now())
                                        .requestId(req.getRequestId())
                                        .build();

            Reservation reservationSaved;

            try {
                reservationSaved = reservationRepository.save(reservation);

            } catch (DataIntegrityViolationException ex) {
                log.error(MessageUtils.getMessage("RESERVATION_003_OR_004"));

                throw new BussinessException(MessageUtils.getMessage("RESERVATION_003_OR_004"));
            }

            log.info("Reserve success....");

            wallet.setBalance(wallet.getBalance().subtract(PRICE));
            wallet.setUpdatedAt(LocalDateTime.now());
            walletRepository.save(wallet);

            log.info("Deduct success....");


            PaymentEntry entry = PaymentEntry.builder()
                    .userId(req.getUserId())
                    .amount(PRICE.negate())
                    .drCrInd("D")
                    .referenceId(reservationSaved.getId())
                    .balanceAfter(wallet.getBalance())
                    .createdAt(LocalDateTime.now())
                    .requestId(req.getRequestId())
                    .build();

            paymentEntryRepository.save(entry);

            log.info("Booking payment success....");

            req.markSuccess();

            redisService.markParkingReserved(
                    req.getParkingSpaceId(), RESERVATION_DATE
            );

            eventPublisher.publishEvent(
                    new ReservationSuccessEvent(req.getRequestId(), "SUCCESS")
            );

            log.info("Publish topic success....");

            return ReservationProcessResult.SUCCESS;

        }catch (BussinessException ex) {

            req.markFailed(ex.getMessage());
            redisService.releaseUser(req.getUserId(), RESERVATION_DATE);
            eventPublisher.publishEvent(
                    new ReservationFailedEvent(req.getRequestId(), "FAILED")
            );
            log.error("Occur BusinessException....");

            return ReservationProcessResult.BUSINESS_FAILED;

        }catch (Exception ex) {

            req.increaseRetry(ex.getMessage());

            if (req.getRetryCount() >= 5) {
                req.markFailed("Retry exceeded: " + ex.getMessage());
                return ReservationProcessResult.BUSINESS_FAILED;
            }

            return ReservationProcessResult.SYSTEM_RETRY;
        } finally {

            redisService.releaseParkingLock(
                    req.getParkingSpaceId(), RESERVATION_DATE
            );
        }
    }

    @Transactional
    public void handleDlq(String requestId) {
        requestRepository.findById(requestId)
                .ifPresent(req -> {
                    if (!req.isFinal()) {
                        req.markFailed("Moved to DLQ after system failure");
                        redisService.releaseUser(req.getUserId(), RESERVATION_DATE);
                    }
                });
    }
}
