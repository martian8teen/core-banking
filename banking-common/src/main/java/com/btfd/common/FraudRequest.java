package com.btfd.common;


import java.math.BigDecimal;
import jakarta.validation.constraints.*;
public record FraudRequest(@NotNull @DecimalMin("0.01") BigDecimal amount,
    @NotNull PaymentChannel channel, boolean newBeneficiary, boolean unusualLocation,
    boolean recognizedDevice, @Min(0) int recentCount) {}
