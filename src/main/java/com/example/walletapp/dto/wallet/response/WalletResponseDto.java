package com.example.walletapp.dto.wallet.response;

import lombok.Builder;
import lombok.Getter;
import java.util.UUID;

@Builder
@Getter
public class WalletResponseDto {
    private UUID walletId;
    private Long balance;
}
