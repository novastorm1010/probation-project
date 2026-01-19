package com.vncdc.probation.dto;


import com.vncdc.probation.enumeration.RequestStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationRequestDTO {

    private Long requestId;
    private Long userId;
    private Integer parkingSpaceId;
    private LocalDate reservationDate;
    private BigDecimal price;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String licensePlate;
    private RequestStatus status;
    private String errorDescription;
}
