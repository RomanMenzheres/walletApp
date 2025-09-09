package com.example.walletapp.mapper;

import com.example.walletapp.dto.wallet.response.WalletResponseDto;
import com.example.walletapp.dto.wallet.response.WalletShortResponseDto;
import com.example.walletapp.dto.wallet.response.WalletWithUserResponseDto;
import com.example.walletapp.model.Wallet;
import org.springframework.stereotype.Component;

@Component
public class WalletMapper {
    public WalletResponseDto toResponseDto(Wallet wallet, long balance) {
        return WalletResponseDto.builder()
                .walletId(wallet.getId())
                .balance(balance)
                .build();
    }

    public WalletShortResponseDto toShortResponseDto(Wallet wallet) {
        return new WalletShortResponseDto(wallet.getId());
    }

    public WalletWithUserResponseDto toWithUserResponseDto(Wallet wallet) {
        if (wallet == null) {
            return null;
        }

        return WalletWithUserResponseDto.builder()
                .walletId(wallet.getId())
                .fullUserName(wallet.getUser().getFullName())
                .build();
    }
}
