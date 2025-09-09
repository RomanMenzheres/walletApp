package com.example.walletapp.service;

import com.example.walletapp.dto.wallet.response.WalletResponseDto;
import com.example.walletapp.dto.wallet.response.WalletShortResponseDto;
import com.example.walletapp.model.Wallet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WalletService {
    Wallet getById(UUID walletId);

    WalletResponseDto getWalletWithBalance(UUID walletId);

    List<WalletShortResponseDto> getByUser();

    WalletResponseDto create();

    void deleteById(UUID walletId);

    Optional<Wallet> findById(UUID walletId);

    boolean hasAccessToWallet(UUID walletId);
}
