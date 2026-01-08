package com.vncdc.probation.dto.request;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TopUpRequest {
    private Long userId;
    private BigDecimal amount;
    private String requestId;
}
