package com.vncdc.probation.controller;


import com.vncdc.probation.dto.response.ParkingSpaceStatus;
import com.vncdc.probation.service.ParkingSpaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/parking-spaces")
public class ParkingSpaceController {
    private final ParkingSpaceService parkingSpaceService;

    @GetMapping("/status")
    public Page<ParkingSpaceStatus> getStatus(
            @RequestParam(value = "date")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size
    ) {
        return parkingSpaceService.getParkingStatus(date, page, size);
    }
}
