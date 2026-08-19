package com.example.rikkeipay.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record TransferRequest(
        @NotBlank(message = "senderAccountId must not be blank")
        String senderAccountId,

        @NotBlank(message = "receiverAccountNumber must not be blank")
        @Size(min = 6, max = 30, message = "receiverAccountNumber length must be between 6 and 30 characters")
        String receiverAccountNumber,

        @NotBlank(message = "bankCode must not be blank")
        @Pattern(regexp = "^(VCB|TCB|MB)$", message = "bankCode must be one of VCB, TCB, MB")
        String bankCode,

        @NotNull(message = "amount must not be null")
        @DecimalMin(value = "10000", inclusive = false, message = "amount must be greater than 10000")
        BigDecimal amount,

        @Size(max = 255, message = "description must not exceed 255 characters")
        String description
) {
}
