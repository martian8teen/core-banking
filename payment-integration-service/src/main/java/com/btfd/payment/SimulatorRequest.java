package com.btfd.payment;


import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record SimulatorRequest(@NotBlank @Pattern(regexp="[A-Za-z0-9_-]{1,80}") String reference,
    @NotBlank @Pattern(regexp="[A-Za-z0-9_-]{1,40}") String accountNumber,
    @Pattern(regexp="[A-Za-z0-9_-]{1,40}") String cardId,
    @NotNull @DecimalMin("0.01") @Digits(integer=12,fraction=2) BigDecimal amount,
    boolean newBeneficiary,boolean unusualLocation,boolean recognizedDevice){}
