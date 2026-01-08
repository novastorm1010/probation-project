package com.vncdc.probation.dto.response;

import com.vncdc.probation.dto.UserDTO;
import com.vncdc.probation.dto.WalletDTO;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {
    private String accessToken;
    private UserDTO user;
    private WalletDTO wallet;
}
