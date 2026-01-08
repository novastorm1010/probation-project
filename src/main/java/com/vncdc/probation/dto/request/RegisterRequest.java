package com.vncdc.probation.dto.request;

import lombok.Data;

@Data
public class RegisterRequest {
    private String userName;
    private String password;
    private String licensePlate;
}
