package com.vncdc.probation.model;

import com.vncdc.probation.dto.ReservationDTO;
import lombok.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "reservations",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"parking_space_id", "reservation_date"}),
                @UniqueConstraint(columnNames = {"user_id", "reservation_date"})
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "parking_space_id", nullable = false)
    private Integer parkingSpaceId;

    @Column(name = "reservation_date", nullable = false)
    private LocalDate reservationDate;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "license_plate", nullable = false, length = 20)
    private String licensePlate;

    @Column(name = "request_id", nullable = false, length = 100)
    private String requestId;

    public ReservationDTO toDomain(){
        return ReservationDTO.builder()
                .id(id)
                .userId(userId)
                .parkingSpaceId(parkingSpaceId)
                .reservationDate(reservationDate)
                .price(price)
                .licensePlate(licensePlate)
                .createdAt(createdAt)
                .build();
    }

}
