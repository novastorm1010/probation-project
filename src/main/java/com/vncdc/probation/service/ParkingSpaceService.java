package com.vncdc.probation.service;


import com.vncdc.probation.dto.response.ParkingSpaceStatus;
import com.vncdc.probation.repository.ParkingSpaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ParkingSpaceService {
    private final ParkingSpaceRepository parkingSpaceRepository;

    public Page<ParkingSpaceStatus> getParkingStatus(LocalDate date, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return parkingSpaceRepository.findAllStatusByDate(date, pageable);
    }
}
