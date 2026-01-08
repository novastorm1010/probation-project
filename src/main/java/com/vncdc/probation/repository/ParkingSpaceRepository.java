package com.vncdc.probation.repository;

import com.vncdc.probation.dto.response.ParkingSpaceStatus;
import com.vncdc.probation.model.ParkingSpace;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface ParkingSpaceRepository extends JpaRepository<ParkingSpace, Integer> {

    @Query(
            value = """
            SELECT ps.id AS parkingSpaceId,
                   ps.description AS description,
                   CASE WHEN r.id IS NULL THEN 'AVAILABLE' ELSE 'RESERVED' END AS status,
                   CASE 
                       WHEN r.license_plate IS NOT NULL THEN SUBSTRING(r.license_plate, LENGTH(r.license_plate)-2, 3)
                       ELSE NULL
                   END AS last3Digits
            FROM parking_spaces ps
            LEFT JOIN reservations r
              ON r.parking_space_id = ps.id
             AND r.reservation_date = :date
            ORDER BY ps.id
            """,
            countQuery = "SELECT COUNT(*) FROM parking_spaces",
            nativeQuery = true
    )
    Page<ParkingSpaceStatus> findAllStatusByDate(@Param("date") LocalDate date, Pageable pageable);
}
