package com.vncdc.probation.repository;

import com.vncdc.probation.model.PaymentEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentEntryRepository extends JpaRepository<PaymentEntry, Long> {
    Optional<PaymentEntry> findByRequestId(String requestId);

    boolean existsByRequestId(String requestId);
}
