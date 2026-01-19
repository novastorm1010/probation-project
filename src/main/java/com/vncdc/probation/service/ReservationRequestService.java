package com.vncdc.probation.service;

import com.vncdc.probation.dto.ReservationRequestDTO;
import com.vncdc.probation.dto.request.ReservationRequest;
import com.vncdc.probation.infras.event.ReservationRequestedEvent;
import com.vncdc.probation.infras.pubsub.ReservationPublisher;
import com.vncdc.probation.model.ReservationRequestEntity;
import com.vncdc.probation.repository.ReservationRequestRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReservationRequestService {
    private final ReservationRequestRepository reservationRequestRepository;
    private final ApplicationEventPublisher eventPublisher;


    @Transactional
    public ReservationRequestDTO create(ReservationRequest reservationRequest) {

        ReservationRequestEntity reservationRequestEntity = reservationRequestRepository.save(ReservationRequestEntity.receivedFromRequest(reservationRequest));

        eventPublisher.publishEvent( new ReservationRequestedEvent(reservationRequestEntity.getRequestId()));


        return reservationRequestEntity.toDomain();
    }

}
