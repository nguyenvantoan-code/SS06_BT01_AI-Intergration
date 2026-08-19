# RikkeiPay – Bài 1: DTO & Validation

## Công nghệ
- **Java**: 25 (OpenJDK / Oracle Java 25)
- **Framework**: Spring Boot (Spring Boot 3.4.x / 4.1.0 Compatible)
- **Build Tool**: Gradle 9.x Wrapper
- **Validation**: Jakarta Validation (`jakarta.validation.constraints.*`)
- **Data Model**: Java Record (Immutable DTO)
- **Monetary Representation**: `BigDecimal` (Tuyệt đối không dùng `double` / `float`)

---

## 1. TransferRequest (Java Record DTO)

Record `TransferRequest` đại diện cho dữ liệu yêu cầu chuyển tiền từ phía client gửi lên hệ thống:

```java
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
```

### Giải thích các Field và Validation:
- `senderAccountId`: Mã tài khoản người gửi (`@NotBlank` - không được null, rỗng hoặc chỉ chứa khoảng trắng).
- `receiverAccountNumber`: Số tài khoản người nhận (`@NotBlank`, độ dài 6-30 ký tự).
- `bankCode`: Mã ngân hàng (`@NotBlank`, chuẩn hóa `@Pattern(regexp = "^(VCB|TCB|MB)$")` chỉ chấp nhận `VCB`, `TCB`, `MB`).
- `amount`: Số tiền chuyển (`@NotNull`, kiểu `BigDecimal`, `@DecimalMin(value = "10000", inclusive = false)` đảm bảo giá trị phải nghiêm ngặt `> 10,000 VND`).
- `description`: Nội dung chuyển tiền (`@Size(max = 255)`, không bắt buộc).

---

## 2. TransferResponse & TransferStatus

Record `TransferResponse` đại diện cho phản hồi từ hệ thống sau khi tiếp nhận và xử lý request:

```java
public record TransferResponse(
        String transactionId,
        TransferStatus status,
        String message
) {
}
```

### Enum Type-Safe `TransferStatus`:
```java
public enum TransferStatus {
    SUCCESS,
    FAILED
}
```

### Giải thích các Field:
- `transactionId`: Mã giao dịch duy nhất (UUID hoặc Transaction Sequence).
- `status`: Trạng thái xử lý theo Enum type-safe (`SUCCESS` hoặc `FAILED`), tránh dùng String tự do.
- `message`: Thông điệp chi tiết phản hồi (kết quả thành công hoặc danh sách lỗi validation).

---

## 3. Validation Rules
1. **amount > 10,000 VND**: `@DecimalMin(value = "10000", inclusive = false)` (10,000 VND sẽ bị FAILED; 10,001 VND trở lên mới hợp lệ).
2. **bankCode ∈ {VCB, TCB, MB}**: `@Pattern(regexp = "^(VCB|TCB|MB)$")` (các mã khác như `ABC`, `vcb`, `BIDV` sẽ bị FAILED).
3. **receiverAccountNumber**: `@NotBlank` không được rỗng, độ dài hợp lệ.
4. **senderAccountId**: `@NotBlank` không được rỗng.
5. **description**: Tùy chọn, tối đa 255 ký tự.

---

## 4. Cách Chạy Ứng Dụng & Test

### Chạy Unit Test Validation:
```bash
# Trên Windows
.\gradlew test

# Trên Linux/macOS
./gradlew test
```

### Chạy ứng dụng Demo Console:
```bash
# Trên Windows
.\gradlew bootRun

# Trên Linux/macOS
./gradlew bootRun
```

---

## 5. Minh Chứng Console (Test Cases)

Hệ thống đã triển khai đầy đủ các test case trong [TransferValidationTest.java](file:///c:/Users/Toan/Downloads/SS06-BT01/src/test/java/com/example/rikkeipay/dto/TransferValidationTest.java) với log console trực quan:

- **TEST 1 – Amount không hợp lệ**: `amount = 10000` $\rightarrow$ `Validation FAILED` (amount must be greater than 10000).
- **TEST 2 – Receiver account trống**: `receiverAccountNumber = ""` $\rightarrow$ `Validation FAILED` (receiverAccountNumber must not be blank).
- **TEST 3 – Bank code không hợp lệ**: `bankCode = "ABC"` $\rightarrow$ `Validation FAILED` (bankCode must be one of VCB, TCB, MB).
- **TEST 4 – Request hợp lệ**: `senderAccountId = "ACC001"`, `receiverAccountNumber = "0123456789"`, `bankCode = "VCB"`, `amount = 15000` $\rightarrow$ `Validation PASSED`.
- **TEST 5 – Request hợp lệ với các ngân hàng TCB, MB**: $\rightarrow$ `Validation PASSED`.
- **TEST 6 – Sender account ID rỗng và amount null**: $\rightarrow$ `Validation FAILED` (2 violations).
- **TEST 7 – Description vượt quá 255 ký tự**: $\rightarrow$ `Validation FAILED`.
