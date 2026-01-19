package com.vncdc.probation.infras.pubsub;

import com.google.cloud.spring.pubsub.core.PubSubTemplate;
import com.vncdc.probation.infras.event.ReservationFailedEvent;
import com.vncdc.probation.infras.event.ReservationRequestedEvent;
import com.vncdc.probation.infras.event.ReservationSuccessEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.concurrent.CompletableFuture;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReservationPublisher {

    private final PubSubTemplate pubSubTemplate;

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void onReservationRequested(ReservationRequestedEvent event) {

        CompletableFuture<String> future = pubSubTemplate.publish("reservation-request", event);

        future.whenComplete((messageId, ex) -> {
            if (ex == null) {
                log.info("Publish success! Message ID: {}", messageId);
            } else {
                log.error("Publish failed cho request {}. Lỗi: {}",
                        event.requestId(), ex.getMessage());
            }
        });
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onSuccess(ReservationSuccessEvent event) {
        CompletableFuture<String> future = pubSubTemplate.publish("reserve-success", event);

        future.whenComplete((messageId, ex) -> {
            if (ex == null) {
                log.info("[PUBSUB] Published SUCCESS event, Message ID: {}", messageId);
            } else {
                log.error("[PUBSUB] Publish SUCCESS FAILED, request: {}. Error: {}",
                        event.requestId(), ex.getMessage());
            }
        });
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onFailed(ReservationFailedEvent event) {
        CompletableFuture<String> future = pubSubTemplate.publish("reserve-failed", event);

        future.whenComplete((messageId, ex) -> {
            if (ex == null) {
                log.info("[PUBSUB] Published FAILED event, Message ID: {}", messageId);
            } else {
                log.error("[PUBSUB] Publish FAILED FAILED, request: {}. Error: {}",
                        event.requestId(), ex.getMessage());
            }
        });
    }
}
