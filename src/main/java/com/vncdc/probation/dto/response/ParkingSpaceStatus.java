package com.vncdc.probation.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ParkingSpaceStatus {
    private Integer parkingSpaceId;
    private String description;
    private String status;
    private String last3Digits;
}
