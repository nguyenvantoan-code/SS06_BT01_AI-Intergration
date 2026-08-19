package com.example.rikkeipay.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransferValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    private void printValidationResult(String testName, TransferRequest request, Set<ConstraintViolation<TransferRequest>> violations) {
        System.out.println("==================================================");
        System.out.println("TEST CASE: " + testName);
        System.out.println("Input Request: " + request);
        if (violations.isEmpty()) {
            System.out.println("Result: Validation PASSED");
        } else {
            System.out.println("Result: Validation FAILED");
            System.out.println("Validation errors (" + violations.size() + "):");
            for (ConstraintViolation<TransferRequest> violation : violations) {
                System.out.println(" - " + violation.getPropertyPath() + ": " + violation.getMessage() + " (Invalid value: " + violation.getInvalidValue() + ")");
            }
        }
        System.out.println("==================================================\n");
    }

    @Test
    @DisplayName("TEST 1 - Amount không hợp lệ (amount = 10000, yêu cầu > 10000)")
    void test1_InvalidAmount_EqualMinThreshold() {
        TransferRequest request = new TransferRequest(
                "ACC001",
                "0123456789",
                "VCB",
                new BigDecimal("10000"),
                "Chuyen khoan thu nghiem 10000"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        printValidationResult("TEST 1 - Amount = 10000 (Expected: FAILED)", request, violations);

        assertFalse(violations.isEmpty(), "Validation must fail when amount is 10000");
        boolean hasAmountViolation = violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("amount"));
        assertTrue(hasAmountViolation, "Must have validation error for amount field");
    }

    @Test
    @DisplayName("TEST 2 - Receiver account trống (receiverAccountNumber = '')")
    void test2_BlankReceiverAccountNumber() {
        TransferRequest request = new TransferRequest(
                "ACC001",
                "",
                "VCB",
                new BigDecimal("15000"),
                "Chuyen khoan thieu nguoi nhan"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        printValidationResult("TEST 2 - Receiver Account Blank (Expected: FAILED)", request, violations);

        assertFalse(violations.isEmpty(), "Validation must fail when receiverAccountNumber is blank");
        boolean hasReceiverViolation = violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("receiverAccountNumber"));
        assertTrue(hasReceiverViolation, "Must have validation error for receiverAccountNumber");
    }

    @Test
    @DisplayName("TEST 3 - Bank code không hợp lệ (bankCode = 'ABC')")
    void test3_InvalidBankCode() {
        TransferRequest request = new TransferRequest(
                "ACC001",
                "0123456789",
                "ABC",
                new BigDecimal("15000"),
                "Chuyen khoan sai ma ngan hang"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        printValidationResult("TEST 3 - Bank Code 'ABC' (Expected: FAILED)", request, violations);

        assertFalse(violations.isEmpty(), "Validation must fail when bankCode is not in [VCB, TCB, MB]");
        boolean hasBankCodeViolation = violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("bankCode"));
        assertTrue(hasBankCodeViolation, "Must have validation error for bankCode");
    }

    @Test
    @DisplayName("TEST 4 - Request hợp lệ (VCB, 15000, day du thong tin)")
    void test4_ValidRequest() {
        TransferRequest request = new TransferRequest(
                "ACC001",
                "0123456789",
                "VCB",
                new BigDecimal("15000"),
                "Thanh toan"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        printValidationResult("TEST 4 - Valid Request (Expected: PASSED)", request, violations);

        assertTrue(violations.isEmpty(), "Validation must pass for valid request");
    }

    @Test
    @DisplayName("TEST 5 - Request hợp lệ với các ngân hàng TCB và MB")
    void test5_ValidBanks_TCB_MB() {
        TransferRequest requestTCB = new TransferRequest(
                "ACC001",
                "9876543210",
                "TCB",
                new BigDecimal("500000"),
                "Thanh toan TCB"
        );
        Set<ConstraintViolation<TransferRequest>> violationsTCB = validator.validate(requestTCB);
        printValidationResult("TEST 5.1 - Valid Request TCB (Expected: PASSED)", requestTCB, violationsTCB);
        assertTrue(violationsTCB.isEmpty());

        TransferRequest requestMB = new TransferRequest(
                "ACC002",
                "1122334455",
                "MB",
                new BigDecimal("20000"),
                null
        );
        Set<ConstraintViolation<TransferRequest>> violationsMB = validator.validate(requestMB);
        printValidationResult("TEST 5.2 - Valid Request MB, No Description (Expected: PASSED)", requestMB, violationsMB);
        assertTrue(violationsMB.isEmpty());
    }

    @Test
    @DisplayName("TEST 6 - Sender account ID rỗng và amount bị null")
    void test6_BlankSender_And_NullAmount() {
        TransferRequest request = new TransferRequest(
                "",
                "0123456789",
                "MB",
                null,
                "Test null amount"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        printValidationResult("TEST 6 - Blank Sender & Null Amount (Expected: FAILED)", request, violations);

        assertEquals(2, violations.size(), "Should have 2 violations for senderAccountId and amount");
    }

    @Test
    @DisplayName("TEST 7 - Description vượt quá 255 ký tự")
    void test7_DescriptionExceedsMaxLength() {
        String longDescription = "A".repeat(256);
        TransferRequest request = new TransferRequest(
                "ACC001",
                "0123456789",
                "VCB",
                new BigDecimal("20000"),
                longDescription
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        printValidationResult("TEST 7 - Description > 255 chars (Expected: FAILED)", request, violations);

        assertFalse(violations.isEmpty());
        boolean hasDescViolation = violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("description"));
        assertTrue(hasDescViolation);
    }
}
