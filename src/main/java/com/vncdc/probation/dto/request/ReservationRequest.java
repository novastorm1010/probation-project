package com.vncdc.probation.dto.request;

import lombok.Data;
import lombok.Setter;

@Data
public class ReservationRequest {
    private Long userId;
    private Integer parkingSpaceId;
    private String requestId;
}
