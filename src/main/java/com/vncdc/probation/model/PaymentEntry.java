package com.vncdc.probation.model;

import com.vncdc.probation.dto.PaymentEntryDTO;
import lombok.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_entries")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(name = "dr_cr_ind", nullable = false, length = 1)
    private String drCrInd;

    @Column(name = "reference_id")
    private Long referenceId;

    @Column(name = "balance_after", nullable = false)
    private BigDecimal balanceAfter;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "request_id", length = 100)
    private String requestId;

    public PaymentEntryDTO toDomain(){
        return PaymentEntryDTO.builder()
                .id(id)
                .userId(userId)
                .amount(amount)
                .drCrInd(drCrInd)
                .referenceId(referenceId)
                .balanceAfter(balanceAfter)
                .createdAt(createdAt)
                .requestId(requestId)
                .build();
    }
}