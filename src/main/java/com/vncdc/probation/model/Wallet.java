package com.vncdc.probation.model;

import com.vncdc.probation.dto.WalletDTO;
import lombok.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "wallets")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Wallet {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(nullable = false)
    private BigDecimal balance;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public WalletDTO toDomain(){
        return WalletDTO.builder()
                .userId(userId)
                .balance(balance)
                .updatedAt(updatedAt)
                .build();
    }
}
