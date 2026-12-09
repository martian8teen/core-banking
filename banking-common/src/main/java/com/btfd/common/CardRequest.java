package com.btfd.common;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record CardRequest(@NotBlank @Pattern(regexp="[A-Za-z0-9_-]{1,40}") String id,
    @NotBlank String accountNumber, @NotBlank @Pattern(regexp="DEBIT|CREDIT") String type,
    @NotNull @DecimalMin("0.00") @Digits(integer=12,fraction=2) BigDecimal creditLimit) {}
