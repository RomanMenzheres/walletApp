package com.example.walletapp.service.impl;

import com.example.walletapp.dto.wallet.response.WalletResponseDto;
import com.example.walletapp.dto.wallet.response.WalletShortResponseDto;
import com.example.walletapp.mapper.WalletMapper;
import com.example.walletapp.model.Wallet;
import com.example.walletapp.model.WalletSnapshot;
import com.example.walletapp.repository.WalletRepository;
import com.example.walletapp.security.model.User;
import com.example.walletapp.security.service.AuthenticationService;
import com.example.walletapp.service.WalletService;
import com.example.walletapp.service.WalletSnapshotService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {
    private final WalletRepository walletRepository;
    private final WalletSnapshotService walletSnapshotService;
    private final WalletMapper walletMapper;
    private final AuthenticationService authenticationService;

    @Override
    public Wallet getById(UUID walletId) {
        return walletRepository.findById(walletId)
                .orElseThrow(() -> new EntityNotFoundException("Wallet not found!"));
    }

    @Override
    public WalletResponseDto getWalletWithBalance(UUID walletId) {
        Wallet wallet = getById(walletId);
        long balance = walletSnapshotService.getBalance(wallet.getSnapshot().getId());
        return walletMapper.toResponseDto(wallet, balance);
    }

    @Override
    public List<WalletShortResponseDto> getByUser() {
        return walletRepository.findByUser(authenticationService.getCurrentAuthenticatedUser()).stream()
                .map(walletMapper::toShortResponseDto)
                .toList();
    }

    @Override
    @Transactional
    public WalletResponseDto create() {
        Wallet wallet = new Wallet();
        wallet.setUser(authenticationService.getCurrentAuthenticatedUser());

        WalletSnapshot walletSnapshot = new WalletSnapshot();
        walletSnapshot.setWallet(wallet);
        walletSnapshot.setLastOperationTimestamp(OffsetDateTime.now());

        wallet.setSnapshot(walletSnapshot);
        return walletMapper.toResponseDto(walletRepository.save(wallet), 0);
    }

    @Override
    @Transactional
    public void deleteById(UUID walletId) {
        walletRepository.deleteByIdAndUser(walletId, OffsetDateTime.now()); // h2 be like
    }

    @Override
    public Optional<Wallet> findById(UUID walletId) {
        return walletRepository.findById(walletId);
    }

    @Override
    public boolean hasAccessToWallet(UUID walletId) {
        User user = authenticationService.getCurrentAuthenticatedUser();
        return walletRepository.existsByIdAndUser(walletId, user);
    }
}
