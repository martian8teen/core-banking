package com.btfd.common;


import java.math.BigDecimal;
import jakarta.validation.constraints.*;
public record PaymentRequest(
    @NotBlank @Pattern(regexp="[A-Za-z0-9_-]{1,80}") String reference,
    @NotBlank @Pattern(regexp="[A-Za-z0-9_-]{1,40}") String accountNumber,
    @Pattern(regexp="[A-Za-z0-9_-]{1,40}") String targetAccount,
    @Pattern(regexp="[A-Za-z0-9_-]{1,40}") String cardId,
    @NotNull @DecimalMin("0.01") @Digits(integer=12,fraction=2) BigDecimal amount,
    @NotNull PaymentChannel channel,
    @NotNull Operation operation,
    boolean newBeneficiary, boolean unusualLocation, boolean recognizedDevice) {}
