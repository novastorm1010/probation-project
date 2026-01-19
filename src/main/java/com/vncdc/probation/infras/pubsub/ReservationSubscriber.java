package com.vncdc.probation.infras.pubsub;

import com.google.cloud.spring.pubsub.support.BasicAcknowledgeablePubsubMessage;
import com.google.cloud.spring.pubsub.support.GcpPubSubHeaders;
import com.vncdc.probation.enumeration.ReservationProcessResult;
import com.vncdc.probation.error.SystemRetryableException;
import com.vncdc.probation.infras.event.ReservationRequestedEvent;
import com.vncdc.probation.repository.ReservationRequestRepository;
import com.vncdc.probation.service.RedisService;
import com.vncdc.probation.service.ReservationService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReservationSubscriber {
    private final ReservationService reservationService;

    @ServiceActivator(inputChannel = "reservationRequestedChannel")
    public void consumeRequest(
            ReservationRequestedEvent event,
            @Header(GcpPubSubHeaders.ORIGINAL_MESSAGE)
            BasicAcknowledgeablePubsubMessage message
    ) {
        try {
            ReservationProcessResult result =
                    reservationService.reserve(event.requestId());

            switch (result) {
                case SUCCESS, BUSINESS_FAILED, IGNORED -> message.ack();
                case SYSTEM_RETRY -> message.nack();
            }

            log.info("Consume message done...");

        }catch (Exception ex) {
                log.error("Consume message occur Fatal error", ex);
                message.ack();
        }
    }

    @ServiceActivator(inputChannel = "reserveDLQChannel")
    public void consumeDLQ(
            ReservationRequestedEvent event,
            @Header(GcpPubSubHeaders.ORIGINAL_MESSAGE)
            BasicAcknowledgeablePubsubMessage message
    ) {
        try {
            log.warn("Processing Dead Letter Queue for request: {}", event.requestId());
            reservationService.handleDlq(event.requestId());
        }catch (Exception e) {
            log.error("Fatal error in DLQ processing: {}", e.getMessage());
        }finally {
            message.ack();
        }
    }
}
