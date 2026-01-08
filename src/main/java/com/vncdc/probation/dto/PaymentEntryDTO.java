package com.vncdc.probation.dto;


import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentEntryDTO {

    private Long id;
    private Long userId;
    private BigDecimal amount;
    private String drCrInd;
    private Long referenceId;
    private BigDecimal balanceAfter;
    private LocalDateTime createdAt;
    private String requestId;
}