package com.example.walletapp.controller;

import com.example.walletapp.dto.wallet.response.WalletResponseDto;
import com.example.walletapp.dto.wallet.response.WalletShortResponseDto;
import com.example.walletapp.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/wallets")
@RequiredArgsConstructor
public class WalletController {
    private final WalletService walletService;

    @GetMapping("/{walletId}")
    @PreAuthorize("@walletServiceImpl.hasAccessToWallet(#walletId)")
    public WalletResponseDto getWallet(@PathVariable UUID walletId) {
        return walletService.getWalletWithBalance(walletId);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('USER', 'ADMIN')")
    public List<WalletShortResponseDto> getWallets() {
        return walletService.getByUser();
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('USER', 'ADMIN')")
    public WalletResponseDto createWallet() {
        return walletService.create();
    }

    @DeleteMapping("/{walletId}")
    @PreAuthorize("@walletServiceImpl.hasAccessToWallet(#walletId)")
    public void deleteWallet(@PathVariable UUID walletId) {
        walletService.deleteById(walletId);
    }

    @GetMapping("/{walletId}/balance")
    @PreAuthorize("@walletServiceImpl.hasAccessToWallet(#walletId)")
    public WalletResponseDto getBalance(@PathVariable UUID walletId,
                           @RequestParam
                           @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime date) {
        return walletService.getWalletWithBalanceAtDate(walletId, date);
    }

}
