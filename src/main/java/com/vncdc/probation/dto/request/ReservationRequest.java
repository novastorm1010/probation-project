package com.vncdc.probation.dto.request;

import lombok.Data;

@Data
public class ReservationRequest {
    private Long userId;
    private Integer parkingSpaceId;
    private String requestId;
}
