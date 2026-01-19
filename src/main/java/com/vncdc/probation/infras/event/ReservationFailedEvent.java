package com.vncdc.probation.infras.event;

public record ReservationFailedEvent(String requestId, String status) {
}
