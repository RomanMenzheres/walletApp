package com.example.walletapp.controller;

import com.example.walletapp.dto.operation.request.CreateOperationRequestDto;
import com.example.walletapp.dto.operation.response.OperationResponseDto;
import com.example.walletapp.dto.operation.response.OperationShortDto;
import com.example.walletapp.service.OperationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/operations")
@RequiredArgsConstructor
public class OperationController {
    private final OperationService operationService;

    @GetMapping("/{operationId}")
    @PreAuthorize("hasAnyAuthority('USER', 'ADMIN')")
    public OperationResponseDto getOperation(@PathVariable UUID operationId) {
        return operationService.getByIdWithWalletAndUser(operationId);
    }

    @PostMapping
    @PreAuthorize("@walletServiceImpl.hasAccessToWallet(#requestDto.walletId())")
    public OperationResponseDto createOperation(@RequestBody @Valid CreateOperationRequestDto requestDto) {
        return operationService.createOperation(requestDto);
    }

    @GetMapping("/by-wallet/{walletId}")
    @PreAuthorize("@walletServiceImpl.hasAccessToWallet(#walletId)")
    public List<OperationShortDto> getOperationsByWalletId(
            @PathVariable UUID walletId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime from,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime to
    ) {
        return operationService.findAllOperationsByWalletIdStartingFromAndEndingTo(walletId, from, to);
    }
}
