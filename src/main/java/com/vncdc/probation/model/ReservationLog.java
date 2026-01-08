package com.vncdc.probation.model;

import lombok.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservation_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "parking_space_id")
    private Integer parkingSpaceId;

    @Column(name = "reservation_date", nullable = false)
    private LocalDate reservationDate;

    private BigDecimal price;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "license_plate", length = 20)
    private String licensePlate;
}