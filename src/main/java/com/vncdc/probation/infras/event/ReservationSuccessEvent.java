package com.vncdc.probation.infras.event;

public record ReservationSuccessEvent(String requestId, String status) {
}
