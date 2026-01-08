package com.vncdc.probation.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WalletDTO {

    private Long userId;
    private BigDecimal balance;
    private LocalDateTime updatedAt;
}