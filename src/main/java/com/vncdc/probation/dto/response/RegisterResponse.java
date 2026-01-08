package com.vncdc.probation.dto.response;

import com.vncdc.probation.dto.UserDTO;
import com.vncdc.probation.dto.WalletDTO;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RegisterResponse {
    private UserDTO user;
    private WalletDTO wallet;
}
