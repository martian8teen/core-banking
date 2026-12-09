package com.btfd.common;
import jakarta.validation.constraints.NotNull;
public record DecisionRequest(@NotNull Boolean approve) {}
