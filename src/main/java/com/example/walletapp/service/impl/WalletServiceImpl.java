package com.example.walletapp.service.impl;

import com.example.walletapp.dto.operation.response.CalculatedAmountSinceSnapshotResponseDto;
import com.example.walletapp.dto.wallet.response.WalletResponseDto;
import com.example.walletapp.dto.wallet.response.WalletShortResponseDto;
import com.example.walletapp.mapper.WalletMapper;
import com.example.walletapp.model.Wallet;
import com.example.walletapp.model.WalletSnapshot;
import com.example.walletapp.repository.OperationRepository;
import com.example.walletapp.repository.WalletRepository;
import com.example.walletapp.repository.WalletSnapshotRepository;
import com.example.walletapp.security.model.User;
import com.example.walletapp.security.service.AuthenticationService;
import com.example.walletapp.service.WalletService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {
    private static final byte SNAPSHOT_THRESHOLD = 100;

    private final WalletRepository walletRepository;
    private final WalletSnapshotRepository walletSnapshotRepository;
    private final WalletMapper walletMapper;
    private final AuthenticationService authenticationService;
    private final OperationRepository operationRepository;

    @Override
    public Wallet getById(UUID walletId) {
        return walletRepository.findById(walletId)
                .orElseThrow(() -> new EntityNotFoundException("Wallet not found!"));
    }

    @Override
    public Long getBalance(Wallet wallet) {
        WalletSnapshot walletSnapshot = walletSnapshotRepository.findById(wallet.getId())
                .orElseThrow(() -> new EntityNotFoundException("WalletSnapshot not found!"));

        Long delta = operationRepository.sumAmountByWalletIdAfterSnapshot(
                wallet.getId(), walletSnapshot.getLastOperationNumber());
        return walletSnapshot.getBalance() + delta;
    }

    @Override
    public List<WalletShortResponseDto> getByUser() {
        return walletRepository.findByUserAndDeletedAtNull(authenticationService.getCurrentAuthenticatedUser()).stream()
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
        walletSnapshot.setLastOperationNumber(0L);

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

    @Override
    public WalletResponseDto getWalletWithBalance(UUID walletId) {
        Wallet wallet = getById(walletId);
        return walletMapper.toResponseDto(wallet, getBalance(wallet));
    }

    @Override
    public WalletResponseDto getWalletWithBalanceAtDate(UUID walletId, OffsetDateTime date) {
        Wallet wallet = walletRepository.findByIdWithSnapshot(walletId)
                .orElseThrow(() -> new EntityNotFoundException("Wallet not found!"));

        Long lastOperationNumber = operationRepository.findLastCompletedOperationNumberBefore(walletId, date);

        if (lastOperationNumber == null) {
            return walletMapper.toResponseDto(wallet, 0L);
        }

        Long snapshotOperationNumber = wallet.getSnapshot().getLastOperationNumber();
        if (snapshotOperationNumber < lastOperationNumber) {
            long amount = wallet.getSnapshot().getBalance() +
                    operationRepository.sumAmountByWalletIdBetweenNumbers(
                            walletId, snapshotOperationNumber, lastOperationNumber);
            return walletMapper.toResponseDto(wallet, amount);
        }

        Long totalAmount = operationRepository.sumAmountByWalletIdUpToOperationNumber(walletId, lastOperationNumber);

        return walletMapper.toResponseDto(wallet, totalAmount);
    }

    @Override
    @Transactional
    public void maybeCreateSnapshot(Wallet wallet) {
        WalletSnapshot walletSnapshot = walletSnapshotRepository.findByIdForUpdate(wallet.getSnapshot().getId())
                .orElseThrow(() -> new EntityNotFoundException("WalletSnapshot not found"));

        CalculatedAmountSinceSnapshotResponseDto responseDto =
                operationRepository.calculateAmountSinceSnapshot(wallet.getId(), walletSnapshot.getLastOperationNumber());

        if (responseDto.getCount() >= SNAPSHOT_THRESHOLD) {
            walletSnapshot.setBalance(walletSnapshot.getBalance() + responseDto.getAmount());
            walletSnapshot.setLastOperationNumber(responseDto.getLastOperationNumber());
        }
    }
}
