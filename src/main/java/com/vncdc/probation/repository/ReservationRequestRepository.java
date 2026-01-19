package com.vncdc.probation.repository;

import com.vncdc.probation.model.ReservationRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRequestRepository  extends JpaRepository<ReservationRequestEntity, String> {
}
