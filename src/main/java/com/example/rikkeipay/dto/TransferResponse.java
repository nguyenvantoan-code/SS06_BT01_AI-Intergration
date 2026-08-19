package com.example.rikkeipay.dto;

public record TransferResponse(
        String transactionId,
        TransferStatus status,
        String message
) {
}
