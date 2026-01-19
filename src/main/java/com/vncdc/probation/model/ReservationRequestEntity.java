package com.vncdc.probation.model;

import com.vncdc.probation.dto.ReservationRequestDTO;
import com.vncdc.probation.dto.request.ReservationRequest;
import com.vncdc.probation.enumeration.RequestStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "reservation_request"
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationRequestEntity {

    @Id
    @Column(name = "request_id")
    private String requestId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "parking_space_id", nullable = false)
    private Integer parkingSpaceId;

    @Column(name = "reservation_date", nullable = false)
    private LocalDate reservationDate;

    @Column
    private BigDecimal price;

    @Column(name = "create_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "update_at")
    private LocalDateTime updatedAt;

    @Column(name = "license_plate", length = 20)
    private String licensePlate;

    @Column(nullable = false, length = 10)
    private RequestStatus status;


    @Column(name = "error_description", length = 1000)
    private String errorDescription;

    @Column(name = "retry_count")
    private int retryCount;

    @Column(name = "last_error_at")
    private LocalDateTime lastErrorAt;


    public boolean isFinal() {
        return status == RequestStatus.SUCCESS || status == RequestStatus.FAILED;
    }

    public void markProcessing() {
        this.status = RequestStatus.PROCESSING;
        this.updatedAt = LocalDateTime.now();
    }

    public void markSuccess() {
        this.status = RequestStatus.SUCCESS;
        this.updatedAt = LocalDateTime.now();
    }

    public void markFailed(String error) {
        this.status = RequestStatus.FAILED;
        this.errorDescription = error;
        this.lastErrorAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public void increaseRetry(String error) {
        this.retryCount++;
        this.errorDescription = error;
        this.lastErrorAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }


    public static ReservationRequestEntity receivedFromRequest(ReservationRequest req) {
        ReservationRequestEntity e = new ReservationRequestEntity();
        e.requestId = req.getRequestId();
        e.userId = req.getUserId();
        e.parkingSpaceId = req.getParkingSpaceId();
        e.reservationDate = LocalDate.now().plusDays(1);
        e.status = RequestStatus.PENDING;
        e.createdAt = LocalDateTime.now();
        return e;
    }


    public ReservationRequestDTO toDomain(){
        return ReservationRequestDTO.builder()
                .userId(userId)
                .parkingSpaceId(parkingSpaceId)
                .reservationDate(reservationDate)
                .price(price)
                .licensePlate(licensePlate)
                .createdAt(createdAt)
                .status(status)
                .build();
    }

}
