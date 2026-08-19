package com.example.rikkeipay;

import com.example.rikkeipay.dto.TransferRequest;
import com.example.rikkeipay.dto.TransferResponse;
import com.example.rikkeipay.dto.TransferStatus;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

@SpringBootApplication
public class RikkeiPayApplication {

    public static void main(String[] args) {
        SpringApplication.run(RikkeiPayApplication.class, args);
    }

    @Bean
    public CommandLineRunner demoRunner(Validator validator) {
        return args -> {
            System.out.println("\n========================================================");
            System.out.println("   RIKKEIPAY - DEMO VALIDATION DTO (BAI 1)");
            System.out.println("========================================================");

            // Demo 1: Invalid Amount (10000)
            TransferRequest req1 = new TransferRequest(
                    "ACC001", "0123456789", "VCB", new BigDecimal("10000"), "Chuyen khoan loi amount"
            );
            validateAndDisplay(validator, "DEMO 1: Amount = 10000 (Yeu cau > 10000)", req1);

            // Demo 2: Blank Receiver Account
            TransferRequest req2 = new TransferRequest(
                    "ACC001", "", "VCB", new BigDecimal("15000"), "Thieu nguoi nhan"
            );
            validateAndDisplay(validator, "DEMO 2: Receiver account trong", req2);

            // Demo 3: Invalid Bank Code
            TransferRequest req3 = new TransferRequest(
                    "ACC001", "0123456789", "ABC", new BigDecimal("15000"), "Ngan hang khong hop le"
            );
            validateAndDisplay(validator, "DEMO 3: Bank code = 'ABC' (Chi cho phep VCB, TCB, MB)", req3);

            // Demo 4: Valid Request
            TransferRequest req4 = new TransferRequest(
                    "ACC001", "0123456789", "VCB", new BigDecimal("15000"), "Thanh toan"
            );
            validateAndDisplay(validator, "DEMO 4: Request hop le (VCB, 15000)", req4);

            System.out.println("========================================================\n");
        };
    }

    private void validateAndDisplay(Validator validator, String scenario, TransferRequest request) {
        System.out.println(">> Kich ban: " + scenario);
        System.out.println("   Request: " + request);
        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        if (violations.isEmpty()) {
            TransferResponse response = new TransferResponse(
                    UUID.randomUUID().toString(),
                    TransferStatus.SUCCESS,
                    "Validation PASSED"
            );
            System.out.println("   Result: " + response.message());
            System.out.println("   Response DTO: " + response);
        } else {
            System.out.println("   Result: Validation FAILED");
            System.out.println("   Validation errors:");
            for (ConstraintViolation<TransferRequest> v : violations) {
                System.out.println("    - " + v.getPropertyPath() + ": " + v.getMessage());
            }
            TransferResponse response = new TransferResponse(
                    UUID.randomUUID().toString(),
                    TransferStatus.FAILED,
                    "Validation FAILED: " + violations.size() + " loi."
            );
            System.out.println("   Response DTO: " + response);
        }
        System.out.println("--------------------------------------------------------");
    }
}

