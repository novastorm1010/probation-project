package com.vncdc.probation.repository;

import com.vncdc.probation.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsByUserIdAndReservationDate(Long userId, LocalDate date);

    boolean existsByParkingSpaceIdAndReservationDate(Integer spaceId, LocalDate date);

}
