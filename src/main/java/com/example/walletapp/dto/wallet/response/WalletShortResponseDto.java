package com.example.walletapp.dto.wallet.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class WalletShortResponseDto {
    private UUID walletId;
}
