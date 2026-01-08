package com.vncdc.probation.repository;

import com.vncdc.probation.model.ReservationLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationLogRepository extends JpaRepository<ReservationLog, Long> {
}
