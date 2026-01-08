package com.vncdc.probation.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {

    private Long id;
    private String userName;
    private String licensePlate;
    private LocalDateTime createdAt;
    private LocalDateTime lastLoginAt;
}