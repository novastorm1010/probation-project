package com.vncdc.probation.dto.response;

import com.vncdc.probation.dto.PaymentEntryDTO;
import com.vncdc.probation.dto.WalletDTO;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TopUpResponse {
    private WalletDTO wallet;
    private PaymentEntryDTO paymentEntry;
}