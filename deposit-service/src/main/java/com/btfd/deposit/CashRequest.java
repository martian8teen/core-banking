package com.btfd.deposit;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record CashRequest(@NotBlank @Pattern(regexp="[A-Za-z0-9_-]{1,80}") String reference,
    @NotBlank @Pattern(regexp="[A-Za-z0-9_-]{1,40}") String accountNumber,
    @NotNull @DecimalMin("0.01") @Digits(integer=12,fraction=2) BigDecimal amount) {}
