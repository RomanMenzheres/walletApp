package com.example.walletapp.dto.wallet.response;

import lombok.Builder;
import lombok.Getter;
import java.util.UUID;

@Builder
@Getter
public class WalletWithUserResponseDto {
    private UUID walletId;
    private String fullUserName;
}
