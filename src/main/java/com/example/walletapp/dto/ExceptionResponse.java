package com.example.walletapp.dto;

import lombok.Builder;
import lombok.Getter;
import java.time.OffsetDateTime;

@Getter
@Builder
public class ExceptionResponse {
    private int status;
    private String error;
    private String message;
    private OffsetDateTime timestamp;
}
