package com.vncdc.probation.dto;


import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationLogDTO {

    private Long id;
    private Long userId;
    private Integer parkingSpaceId;
    private LocalDate reservationDate;
    private BigDecimal price;
    private String status;
    private LocalDateTime createdAt;
    private String licensePlate;
}
