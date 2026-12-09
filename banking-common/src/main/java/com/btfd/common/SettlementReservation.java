package com.btfd.common;
import java.math.BigDecimal;
import jakarta.validation.constraints.*;
public record SettlementReservation(@NotBlank @Pattern(regexp="[A-Za-z0-9_-]{1,80}") String reference,@NotNull @DecimalMin("0.01") @Digits(integer=12,fraction=2) BigDecimal amount,@NotNull PaymentChannel channel) {}
